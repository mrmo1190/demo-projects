package com.filesystem.everything.core;

import com.filesystem.everything.model.FileEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FileIndexer {

    private static final Logger log = LoggerFactory.getLogger(FileIndexer.class);

    @Autowired
    private FileIndex fileIndex;

    @Value("${index.root-paths:C:/,D:/}")
    private String[] rootPaths;

    @Value("${index.max-depth:50}")
    private int maxDepth;

    private final AtomicBoolean isIndexing = new AtomicBoolean(false);
    private final AtomicLong indexedCount = new AtomicLong(0);
    private final AtomicLong totalFiles = new AtomicLong(0);
    private final AtomicLong totalDirs = new AtomicLong(0);
    private volatile String currentPath = "";

    private WatchService watchService;

    @PostConstruct
    public void init() {
        startFileWatcher();
    }

    @Async("indexingExecutor")
    public void startFullIndex() {
        if (!isIndexing.compareAndSet(false, true)) {
            log.warn("Indexing already in progress");
            return;
        }

        try {
            log.info("Starting full index of paths: {}", (Object) rootPaths);
            fileIndex.clear();
            indexedCount.set(0);
            totalFiles.set(0);
            totalDirs.set(0);

            for (String rootPath : rootPaths) {
                Path path = Paths.get(rootPath);
                if (Files.exists(path) && Files.isDirectory(path)) {
                    indexDirectory(path);
                }
            }

            log.info("Indexing completed. Total files: {}, directories: {}",
                    totalFiles.get(), totalDirs.get());
        } catch (Exception e) {
            log.error("Error during indexing", e);
        } finally {
            isIndexing.set(false);
        }
    }

    private void indexDirectory(Path dir) throws IOException {
        Files.walkFileTree(dir, EnumSet.noneOf(FileVisitOption.class), maxDepth,
                new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes attrs) {
                        currentPath = path.toString();
                        totalDirs.incrementAndGet();
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                        try {
                            File file = path.toFile();
                            FileEntry entry = FileEntry.builder()
                                    .path(path.toString())
                                    .name(file.getName())
                                    .extension(getExtension(file.getName()))
                                    .size(attrs.size())
                                    .lastModified(file.lastModified())
                                    .isDirectory(false)
                                    .depth(countDepth(path))
                                    .build();

                            fileIndex.addFile(entry);
                            indexedCount.incrementAndGet();
                            totalFiles.incrementAndGet();

                            if (indexedCount.get() % 10000 == 0) {
                                log.info("Indexed {} files", indexedCount.get());
                            }
                        } catch (Exception e) {
                            log.debug("Error indexing file {}: {}", path, e.getMessage());
                        }
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFileFailed(Path path, IOException exc) {
                        log.debug("Failed to visit file {}: {}", path, exc.getMessage());
                        return FileVisitResult.CONTINUE;
                    }
                });
    }

    private String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            return fileName.substring(lastDot + 1);
        }
        return "";
    }

    private int countDepth(Path path) {
        int depth = 0;
        for (Path name : path) {
            depth++;
        }
        return depth;
    }

    private void startFileWatcher() {
        try {
            watchService = FileSystems.getDefault().newWatchService();

            for (String rootPath : rootPaths) {
                Path path = Paths.get(rootPath);
                if (Files.exists(path) && Files.isDirectory(path)) {
                    registerDirectory(path);
                }
            }

            new Thread(this::watchForChanges).start();
            log.info("File watcher started");
        } catch (Exception e) {
            log.error("Failed to start file watcher", e);
        }
    }

    private void registerDirectory(Path dir) {
        try {
            Files.walk(dir, 2)
                    .filter(Files::isDirectory)
                    .forEach(path -> {
                        try {
                            path.register(watchService,
                                    StandardWatchEventKinds.ENTRY_CREATE,
                                    StandardWatchEventKinds.ENTRY_DELETE,
                                    StandardWatchEventKinds.ENTRY_MODIFY);
                        } catch (IOException e) {
                            log.debug("Failed to register directory {}: {}", path, e.getMessage());
                        }
                    });
        } catch (IOException e) {
            log.error("Error registering directories", e);
        }
    }

    private void watchForChanges() {
        while (true) {
            try {
                WatchKey key = watchService.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();

                    if (kind == StandardWatchEventKinds.OVERFLOW) {
                        continue;
                    }

                    WatchEvent<Path> ev = (WatchEvent<Path>) event;
                    Path path = ev.context();

                    if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path fullPath = ((WatchKey) key).watchable() instanceof Path
                                ? ((Path) ((WatchKey) key).watchable()).resolve(path)
                                : path;

                        if (Files.isDirectory(fullPath)) {
                            try {
                                fullPath.register(watchService,
                                        StandardWatchEventKinds.ENTRY_CREATE,
                                        StandardWatchEventKinds.ENTRY_DELETE,
                                        StandardWatchEventKinds.ENTRY_MODIFY);
                            } catch (IOException e) {
                                log.debug("Failed to register new directory: {}", e.getMessage());
                            }
                        }

                        indexFile(fullPath);
                    } else if (kind == StandardWatchEventKinds.ENTRY_DELETE) {
                        Path fullPath = ((WatchKey) key).watchable() instanceof Path
                                ? ((Path) ((WatchKey) key).watchable()).resolve(path)
                                : path;
                        fileIndex.removeFile(fullPath.toString());
                    } else if (kind == StandardWatchEventKinds.ENTRY_MODIFY) {
                        Path fullPath = ((WatchKey) key).watchable() instanceof Path
                                ? ((Path) ((WatchKey) key).watchable()).resolve(path)
                                : path;
                        if (Files.isRegularFile(fullPath)) {
                            indexFile(fullPath);
                        }
                    }
                }
                key.reset();
            } catch (InterruptedException e) {
                log.error("File watcher interrupted", e);
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void indexFile(Path path) {
        if (!Files.isRegularFile(path)) {
            return;
        }

        try {
            File file = path.toFile();
            FileEntry entry = FileEntry.builder()
                    .path(path.toString())
                    .name(file.getName())
                    .extension(getExtension(file.getName()))
                    .size(Files.size(path))
                    .lastModified(file.lastModified())
                    .isDirectory(false)
                    .depth(countDepth(path))
                    .build();

            fileIndex.addFile(entry);
        } catch (IOException e) {
            log.debug("Error indexing file {}: {}", path, e.getMessage());
        }
    }

    public boolean isIndexing() {
        return isIndexing.get();
    }

    public long getIndexedCount() {
        return indexedCount.get();
    }

    public String getCurrentPath() {
        return currentPath;
    }

    public String[] getRootPaths() {
        return rootPaths;
    }

    public void setRootPaths(String[] rootPaths) {
        this.rootPaths = rootPaths;
    }
}

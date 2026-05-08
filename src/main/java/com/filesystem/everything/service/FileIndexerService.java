package com.filesystem.everything.service;

import com.filesystem.everything.core.FileIndexer;
import com.filesystem.everything.model.IndexStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FileIndexerService {

    @Autowired
    private FileIndexer fileIndexer;

    private final Map<String, PathWatcher> pathWatchers = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        String[] rootPaths = fileIndexer.getRootPaths();
        if (rootPaths != null) {
            for (String path : rootPaths) {
                pathWatchers.put(path, new PathWatcher(path, true));
            }
        }
    }

    @Async("indexingExecutor")
    public void rebuildIndex() {
        fileIndexer.startFullIndex();
    }

    public void addWatchPath(String path) {
        if (!pathWatchers.containsKey(path)) {
            pathWatchers.put(path, new PathWatcher(path, true));
            fileIndexer.setRootPaths(pathWatchers.keySet().toArray(new String[0]));
        }
    }

    public void removeWatchPath(String path) {
        pathWatchers.remove(path);
        fileIndexer.setRootPaths(pathWatchers.keySet().toArray(new String[0]));
    }

    public boolean isIndexing() {
        return fileIndexer.isIndexing();
    }

    public long getIndexedCount() {
        return fileIndexer.getIndexedCount();
    }

    public String getCurrentPath() {
        return fileIndexer.getCurrentPath();
    }

    public Set<String> getWatchPaths() {
        return new HashSet<>(pathWatchers.keySet());
    }

    public IndexStatus getStatus() {
        return IndexStatus.builder()
                .totalFiles(0)
                .totalDirectories(0)
                .totalSize(0)
                .indexSizeBytes(0)
                .isIndexing(isIndexing())
                .progress(0)
                .currentPath(getCurrentPath())
                .build();
    }

    private static class PathWatcher {
        private final String path;
        private final boolean active;

        public PathWatcher(String path, boolean active) {
            this.path = path;
            this.active = active;
        }

        public String getPath() {
            return path;
        }

        public boolean isActive() {
            return active;
        }
    }
}

package com.filesystem.everything.core;

import com.filesystem.everything.model.FileEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

@Component
public class FileIndex {

    private final Map<String, FileEntry> pathIndex = new ConcurrentHashMap<>();
    private final Map<String, Set<FileEntry>> nameIndex = new ConcurrentHashMap<>();
    private final Map<String, Set<FileEntry>> extensionIndex = new ConcurrentHashMap<>();
    private final Map<Long, Set<FileEntry>> sizeIndex = new ConcurrentHashMap<>();

    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    @PostConstruct
    public void init() {
    }

    @PreDestroy
    public void destroy() {
        clear();
    }

    public void addFile(FileEntry entry) {
        lock.writeLock().lock();
        try {
            pathIndex.put(entry.getPath(), entry);

            nameIndex.computeIfAbsent(entry.getName().toLowerCase(), k -> ConcurrentHashMap.newKeySet())
                    .add(entry);

            if (entry.getExtension() != null && !entry.getExtension().isEmpty()) {
                extensionIndex.computeIfAbsent(entry.getExtension().toLowerCase(), k -> ConcurrentHashMap.newKeySet())
                        .add(entry);
            }

            long sizeBucket = entry.getSize() / (1024 * 1024);
            sizeIndex.computeIfAbsent(sizeBucket, k -> ConcurrentHashMap.newKeySet())
                    .add(entry);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void removeFile(String path) {
        lock.writeLock().lock();
        try {
            FileEntry entry = pathIndex.remove(path);
            if (entry != null) {
                removeFromIndex(entry);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void removeFromIndex(FileEntry entry) {
        Set<FileEntry> nameSet = nameIndex.get(entry.getName().toLowerCase());
        if (nameSet != null) {
            nameSet.remove(entry);
            if (nameSet.isEmpty()) {
                nameIndex.remove(entry.getName().toLowerCase());
            }
        }

        if (entry.getExtension() != null && !entry.getExtension().isEmpty()) {
            Set<FileEntry> extSet = extensionIndex.get(entry.getExtension().toLowerCase());
            if (extSet != null) {
                extSet.remove(entry);
                if (extSet.isEmpty()) {
                    extensionIndex.remove(entry.getExtension().toLowerCase());
                }
            }
        }

        long sizeBucket = entry.getSize() / (1024 * 1024);
        Set<FileEntry> sizeSet = sizeIndex.get(sizeBucket);
        if (sizeSet != null) {
            sizeSet.remove(entry);
            if (sizeSet.isEmpty()) {
                sizeIndex.remove(sizeBucket);
            }
        }
    }

    public List<FileEntry> searchByName(String name, boolean caseSensitive) {
        lock.readLock().lock();
        try {
            String key = caseSensitive ? name : name.toLowerCase();
            Set<FileEntry> entries = nameIndex.get(key);
            if (entries == null) {
                return Collections.emptyList();
            }
            return new ArrayList<>(entries);
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<FileEntry> searchByExtension(String extension) {
        lock.readLock().lock();
        try {
            Set<FileEntry> entries = extensionIndex.get(extension.toLowerCase());
            if (entries == null) {
                return Collections.emptyList();
            }
            return new ArrayList<>(entries);
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<FileEntry> searchByPath(String pathPattern) {
        lock.readLock().lock();
        try {
            return pathIndex.values().stream()
                    .filter(entry -> entry.getPath().contains(pathPattern))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<FileEntry> searchBySizeRange(long minSize, long maxSize) {
        lock.readLock().lock();
        try {
            List<FileEntry> results = new ArrayList<>();
            long minBucket = minSize / (1024 * 1024);
            long maxBucket = maxSize / (1024 * 1024);

            for (long bucket = minBucket; bucket <= maxBucket; bucket++) {
                Set<FileEntry> bucketEntries = sizeIndex.get(bucket);
                if (bucketEntries != null) {
                    for (FileEntry entry : bucketEntries) {
                        if (entry.getSize() >= minSize && entry.getSize() <= maxSize) {
                            results.add(entry);
                        }
                    }
                }
            }
            return results;
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<FileEntry> advancedSearch(String name, String extension, String path,
                                          Long minSize, Long maxSize, Boolean isDirectory) {
        lock.readLock().lock();
        try {
            Set<FileEntry> result = null;

            if (name != null && !name.isEmpty()) {
                result = new HashSet<>(nameIndex.getOrDefault(name.toLowerCase(), Collections.emptySet()));
            }

            if (extension != null && !extension.isEmpty()) {
                Set<FileEntry> extSet = extensionIndex.get(extension.toLowerCase());
                if (result == null) {
                    result = new HashSet<>(extSet != null ? extSet : Collections.emptySet());
                } else {
                    result.retainAll(extSet != null ? extSet : Collections.emptySet());
                }
            }

            if (result == null) {
                result = new HashSet<>(pathIndex.values());
            }

            if (path != null && !path.isEmpty()) {
                result = result.stream()
                        .filter(e -> e.getPath().contains(path))
                        .collect(Collectors.toSet());
            }

            if (minSize != null) {
                result = result.stream()
                        .filter(e -> e.getSize() >= minSize)
                        .collect(Collectors.toSet());
            }

            if (maxSize != null) {
                result = result.stream()
                        .filter(e -> e.getSize() <= maxSize)
                        .collect(Collectors.toSet());
            }

            if (isDirectory != null) {
                result = result.stream()
                        .filter(e -> e.isDirectory() == isDirectory)
                        .collect(Collectors.toSet());
            }

            return new ArrayList<>(result);
        } finally {
            lock.readLock().unlock();
        }
    }

    public FileEntry getByPath(String path) {
        lock.readLock().lock();
        try {
            return pathIndex.get(path);
        } finally {
            lock.readLock().unlock();
        }
    }

    public int getTotalCount() {
        lock.readLock().lock();
        try {
            return pathIndex.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    public long getTotalSize() {
        lock.readLock().lock();
        try {
            return pathIndex.values().stream()
                    .mapToLong(FileEntry::getSize)
                    .sum();
        } finally {
            lock.readLock().unlock();
        }
    }

    public void clear() {
        lock.writeLock().lock();
        try {
            pathIndex.clear();
            nameIndex.clear();
            extensionIndex.clear();
            sizeIndex.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Set<String> getAllNames() {
        lock.readLock().lock();
        try {
            return new HashSet<>(nameIndex.keySet());
        } finally {
            lock.readLock().unlock();
        }
    }

    public Set<String> getAllExtensions() {
        lock.readLock().lock();
        try {
            return new HashSet<>(extensionIndex.keySet());
        } finally {
            lock.readLock().unlock();
        }
    }
}

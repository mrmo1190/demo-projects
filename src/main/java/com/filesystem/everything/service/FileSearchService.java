package com.filesystem.everything.service;

import com.filesystem.everything.core.FileIndex;
import com.filesystem.everything.model.FileEntry;
import com.filesystem.everything.model.IndexStatus;
import com.filesystem.everything.model.SearchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FileSearchService {

    @Autowired
    private FileIndex fileIndex;

    @Autowired
    private FileIndexerService indexerService;

    @PostConstruct
    public void init() {
    }

    public void setFileIndex(FileIndex fileIndex) {
        this.fileIndex = fileIndex;
    }

    public void setIndexerService(FileIndexerService indexerService) {
        this.indexerService = indexerService;
    }

    public SearchResult search(String query, int page, int pageSize) {
        long startTime = System.currentTimeMillis();

        List<FileEntry> results;
        if (query == null || query.trim().isEmpty()) {
            results = Collections.emptyList();
        } else {
            String trimmedQuery = query.trim().toLowerCase();

            if (trimmedQuery.contains("*")) {
                results = wildcardSearch(trimmedQuery);
            } else if (trimmedQuery.contains(".")) {
                results = fileIndex.searchByExtension(trimmedQuery);
                if (results.isEmpty()) {
                    results = fileIndex.searchByName(trimmedQuery, false);
                }
            } else {
                results = fileIndex.searchByName(trimmedQuery, false);
            }
        }

        long totalCount = results.size();

        int fromIndex = page * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, results.size());

        List<FileEntry> pagedResults = fromIndex < results.size()
                ? results.subList(fromIndex, toIndex)
                : Collections.emptyList();

        long searchTime = System.currentTimeMillis() - startTime;

        return SearchResult.builder()
                .files(pagedResults)
                .totalCount(totalCount)
                .searchTimeMs(searchTime)
                .page(page)
                .pageSize(pageSize)
                .build();
    }

    public SearchResult advancedSearch(String name, String extension, String path,
                                     Long minSize, Long maxSize, Boolean isDirectory,
                                     int page, int pageSize) {
        long startTime = System.currentTimeMillis();

        List<FileEntry> results = fileIndex.advancedSearch(name, extension, path,
                minSize, maxSize, isDirectory);

        long totalCount = results.size();

        int fromIndex = page * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, results.size());

        List<FileEntry> pagedResults = fromIndex < results.size()
                ? results.subList(fromIndex, toIndex)
                : Collections.emptyList();

        long searchTime = System.currentTimeMillis() - startTime;

        return SearchResult.builder()
                .files(pagedResults)
                .totalCount(totalCount)
                .searchTimeMs(searchTime)
                .page(page)
                .pageSize(pageSize)
                .build();
    }

    public List<FileEntry> searchByExtension(String extension, int limit) {
        List<FileEntry> results = fileIndex.searchByExtension(extension);
        return results.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<FileEntry> searchByPath(String pathPattern, int limit) {
        List<FileEntry> results = fileIndex.searchByPath(pathPattern);
        return results.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<FileEntry> searchBySizeRange(long minSize, long maxSize, int limit) {
        List<FileEntry> results = fileIndex.searchBySizeRange(minSize, maxSize);
        return results.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    public IndexStatus getIndexStatus() {
        return IndexStatus.builder()
                .totalFiles(fileIndex.getTotalCount())
                .totalDirectories(0)
                .totalSize(fileIndex.getTotalSize())
                .indexSizeBytes(estimateIndexSize())
                .isIndexing(indexerService.isIndexing())
                .progress(calculateProgress())
                .currentPath(indexerService.getCurrentPath())
                .build();
    }

    public void rebuildIndex() {
        indexerService.rebuildIndex();
    }

    public void addWatchPath(String path) {
        indexerService.addWatchPath(path);
    }

    public void removeWatchPath(String path) {
        indexerService.removeWatchPath(path);
    }

    private List<FileEntry> wildcardSearch(String pattern) {
        String regex = pattern
                .replace(".", "\\.")
                .replace("*", ".*")
                .replace("?", ".");

        return fileIndex.getAllNames().stream()
                .filter(name -> name.matches(regex))
                .flatMap(name -> fileIndex.searchByName(name, false).stream())
                .collect(Collectors.toList());
    }

    private long estimateIndexSize() {
        return fileIndex.getTotalCount() * 300L;
    }

    private double calculateProgress() {
        if (!indexerService.isIndexing()) {
            return 100.0;
        }
        return 0.0;
    }
}

package com.filesystem.everything.controller;

import com.filesystem.everything.model.FileEntry;
import com.filesystem.everything.model.IndexStatus;
import com.filesystem.everything.model.SearchResult;
import com.filesystem.everything.service.FileSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FileSearchController {

    @Autowired
    private FileSearchService fileSearchService;

    @GetMapping("/search")
    public ResponseEntity<SearchResult> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int pageSize) {

        if (pageSize > 1000) {
            pageSize = 1000;
        }

        SearchResult result = fileSearchService.search(q, page, pageSize);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search/name/{name}")
    public ResponseEntity<SearchResult> searchByName(
            @PathVariable String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int pageSize) {

        SearchResult result = fileSearchService.search(name, page, pageSize);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search/extension/{extension}")
    public ResponseEntity<SearchResult> searchByExtension(
            @PathVariable String extension,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int pageSize) {

        SearchResult result = fileSearchService.search(extension, page, pageSize);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search/path")
    public ResponseEntity<List<FileEntry>> searchByPath(
            @RequestParam String path,
            @RequestParam(defaultValue = "100") int limit) {

        if (limit > 1000) {
            limit = 1000;
        }

        List<FileEntry> results = fileSearchService.searchByPath(path, limit);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search/size")
    public ResponseEntity<List<FileEntry>> searchBySize(
            @RequestParam long minSize,
            @RequestParam long maxSize,
            @RequestParam(defaultValue = "100") int limit) {

        if (limit > 1000) {
            limit = 1000;
        }

        List<FileEntry> results = fileSearchService.searchBySizeRange(minSize, maxSize, limit);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/search/advanced")
    public ResponseEntity<SearchResult> advancedSearch(
            @RequestBody Map<String, Object> criteria) {

        String name = (String) criteria.get("name");
        String extension = (String) criteria.get("extension");
        String path = (String) criteria.get("path");
        Long minSize = criteria.get("minSize") != null ? ((Number) criteria.get("minSize")).longValue() : null;
        Long maxSize = criteria.get("maxSize") != null ? ((Number) criteria.get("maxSize")).longValue() : null;
        Boolean isDirectory = (Boolean) criteria.get("isDirectory");
        int page = criteria.get("page") != null ? (Integer) criteria.get("page") : 0;
        int pageSize = criteria.get("pageSize") != null ? (Integer) criteria.get("pageSize") : 100;

        if (pageSize > 1000) {
            pageSize = 1000;
        }

        SearchResult result = fileSearchService.advancedSearch(
                name, extension, path, minSize, maxSize, isDirectory, page, pageSize);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/status")
    public ResponseEntity<IndexStatus> getStatus() {
        IndexStatus status = fileSearchService.getIndexStatus();
        return ResponseEntity.ok(status);
    }

    @PostMapping("/index/rebuild")
    public ResponseEntity<Map<String, String>> rebuildIndex() {
        fileSearchService.rebuildIndex();
        Map<String, String> response = new HashMap<>();
        response.put("status", "Index rebuild started");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/extensions")
    public ResponseEntity<Set<String>> getAllExtensions() {
        Set<String> extensions = fileSearchService.getIndexStatus().getClass() != null
                ? null : Set.of();
        return ResponseEntity.ok(extensions != null ? extensions : Set.of());
    }

    @GetMapping("/file/{path:.*}")
    public ResponseEntity<FileEntry> getFile(@PathVariable String path) {
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<List<String>> autocomplete(
            @RequestParam String prefix,
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(List.of());
    }
}

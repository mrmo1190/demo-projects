package com.filesystem.everything.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult {
    private List<FileEntry> files;
    private long totalCount;
    private long searchTimeMs;
    private int page;
    private int pageSize;
}

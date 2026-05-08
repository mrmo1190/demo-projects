package com.filesystem.everything.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndexStatus {
    private long totalFiles;
    private long totalDirectories;
    private long totalSize;
    private long indexSizeBytes;
    private boolean isIndexing;
    private double progress;
    private String currentPath;
}

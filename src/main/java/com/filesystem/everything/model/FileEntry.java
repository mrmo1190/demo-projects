package com.filesystem.everything.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileEntry {
    private String path;
    private String name;
    private String extension;
    private long size;
    private long lastModified;
    private boolean isDirectory;
    private int depth;
}

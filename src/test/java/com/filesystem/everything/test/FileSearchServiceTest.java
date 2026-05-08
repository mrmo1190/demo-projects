package com.filesystem.everything.test;

import com.filesystem.everything.core.FileIndex;
import com.filesystem.everything.model.FileEntry;
import com.filesystem.everything.model.SearchResult;
import com.filesystem.everything.service.FileSearchService;
import com.filesystem.everything.service.FileIndexerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FileSearchServiceTest {

    @Mock
    private FileIndex fileIndex;

    @Mock
    private FileIndexerService indexerService;

    private FileSearchService fileSearchService;

    @BeforeEach
    public void setUp() {
        fileSearchService = new FileSearchService();
        fileSearchService.setFileIndex(fileIndex);
        fileSearchService.setIndexerService(indexerService);
    }

    @Test
    public void testSearchByName() {
        FileEntry entry = FileEntry.builder()
                .path("C:/test/document.txt")
                .name("document.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        when(fileIndex.searchByName("document.txt", false))
                .thenReturn(Arrays.asList(entry));

        SearchResult result = fileSearchService.search("document.txt", 0, 100);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals(1, result.getFiles().size());
        assertEquals("document.txt", result.getFiles().get(0).getName());
    }

    @Test
    public void testSearchWithPagination() {
        List<FileEntry> entries = Arrays.asList(
                FileEntry.builder().path("C:/test/file1.txt").name("file1.txt").extension("txt").size(1024).lastModified(System.currentTimeMillis()).isDirectory(false).depth(3).build(),
                FileEntry.builder().path("C:/test/file2.txt").name("file2.txt").extension("txt").size(1024).lastModified(System.currentTimeMillis()).isDirectory(false).depth(3).build(),
                FileEntry.builder().path("C:/test/file3.txt").name("file3.txt").extension("txt").size(1024).lastModified(System.currentTimeMillis()).isDirectory(false).depth(3).build()
        );

        when(fileIndex.searchByName("file", false)).thenReturn(entries);

        SearchResult result = fileSearchService.search("file", 0, 2);

        assertNotNull(result);
        assertEquals(3, result.getTotalCount());
        assertEquals(2, result.getFiles().size());
        assertEquals(0, result.getPage());
        assertEquals(2, result.getPageSize());
    }

    @Test
    public void testSearchByExtension() {
        FileEntry entry = FileEntry.builder()
                .path("C:/test/document.java")
                .name("document.java")
                .extension("java")
                .size(2048)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        when(fileIndex.searchByExtension("java"))
                .thenReturn(Arrays.asList(entry));

        SearchResult result = fileSearchService.search("java", 0, 100);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
    }

    @Test
    public void testAdvancedSearch() {
        FileEntry entry = FileEntry.builder()
                .path("C:/test/document.txt")
                .name("document.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        when(fileIndex.advancedSearch("document", "txt", null, null, null, false))
                .thenReturn(Arrays.asList(entry));

        SearchResult result = fileSearchService.advancedSearch(
                "document", "txt", null, null, null, false, 0, 100);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
    }

    @Test
    public void testEmptySearch() {
        when(fileIndex.searchByName("nonexistent", false))
                .thenReturn(Arrays.asList());

        SearchResult result = fileSearchService.search("nonexistent", 0, 100);

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getFiles().size());
    }
}

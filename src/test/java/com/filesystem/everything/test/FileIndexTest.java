package com.filesystem.everything.test;

import com.filesystem.everything.core.FileIndex;
import com.filesystem.everything.model.FileEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileIndexTest {

    private FileIndex fileIndex;

    @BeforeEach
    public void setUp() {
        fileIndex = new FileIndex();
    }

    @Test
    public void testAddAndSearchByName() {
        FileEntry entry1 = FileEntry.builder()
                .path("C:/test/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        FileEntry entry2 = FileEntry.builder()
                .path("C:/test/file2.java")
                .name("file2.java")
                .extension("java")
                .size(2048)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        fileIndex.addFile(entry1);
        fileIndex.addFile(entry2);

        List<FileEntry> results = fileIndex.searchByName("file1.txt", false);
        assertEquals(1, results.size());
        assertEquals("file1.txt", results.get(0).getName());

        results = fileIndex.searchByName("file1", false);
        assertEquals(0, results.size());
    }

    @Test
    public void testSearchByExtension() {
        FileEntry entry1 = FileEntry.builder()
                .path("C:/test/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        FileEntry entry2 = FileEntry.builder()
                .path("C:/test/file2.java")
                .name("file2.java")
                .extension("java")
                .size(2048)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        fileIndex.addFile(entry1);
        fileIndex.addFile(entry2);

        List<FileEntry> results = fileIndex.searchByExtension("txt");
        assertEquals(1, results.size());
        assertEquals("txt", results.get(0).getExtension());

        results = fileIndex.searchByExtension("java");
        assertEquals(1, results.size());
        assertEquals("java", results.get(0).getExtension());
    }

    @Test
    public void testRemoveFile() {
        FileEntry entry = FileEntry.builder()
                .path("C:/test/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        fileIndex.addFile(entry);
        assertEquals(1, fileIndex.getTotalCount());

        fileIndex.removeFile("C:/test/file1.txt");
        assertEquals(0, fileIndex.getTotalCount());
    }

    @Test
    public void testClear() {
        FileEntry entry = FileEntry.builder()
                .path("C:/test/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        fileIndex.addFile(entry);
        assertEquals(1, fileIndex.getTotalCount());

        fileIndex.clear();
        assertEquals(0, fileIndex.getTotalCount());
    }

    @Test
    public void testAdvancedSearch() {
        FileEntry entry1 = FileEntry.builder()
                .path("C:/test/doc/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(4)
                .build();

        FileEntry entry2 = FileEntry.builder()
                .path("C:/test/code/file2.java")
                .name("file2.java")
                .extension("java")
                .size(2048)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(4)
                .build();

        fileIndex.addFile(entry1);
        fileIndex.addFile(entry2);

        List<FileEntry> results = fileIndex.advancedSearch("file1", "txt", "doc", null, null, false);
        assertEquals(1, results.size());
        assertEquals("file1.txt", results.get(0).getName());
    }

    @Test
    public void testGetByPath() {
        FileEntry entry = FileEntry.builder()
                .path("C:/test/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        fileIndex.addFile(entry);

        FileEntry found = fileIndex.getByPath("C:/test/file1.txt");
        assertNotNull(found);
        assertEquals("file1.txt", found.getName());

        FileEntry notFound = fileIndex.getByPath("C:/test/nonexistent.txt");
        assertNull(notFound);
    }

    @Test
    public void testGetAllExtensions() {
        FileEntry entry1 = FileEntry.builder()
                .path("C:/test/file1.txt")
                .name("file1.txt")
                .extension("txt")
                .size(1024)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        FileEntry entry2 = FileEntry.builder()
                .path("C:/test/file2.java")
                .name("file2.java")
                .extension("java")
                .size(2048)
                .lastModified(System.currentTimeMillis())
                .isDirectory(false)
                .depth(3)
                .build();

        fileIndex.addFile(entry1);
        fileIndex.addFile(entry2);

        assertEquals(2, fileIndex.getAllExtensions().size());
    }

    @Test
    public void testConcurrentAccess() throws InterruptedException {
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            final int threadNum = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    FileEntry entry = FileEntry.builder()
                            .path("C:/test/file" + threadNum + "_" + j + ".txt")
                            .name("file" + threadNum + "_" + j + ".txt")
                            .extension("txt")
                            .size(1024)
                            .lastModified(System.currentTimeMillis())
                            .isDirectory(false)
                            .depth(3)
                            .build();
                    fileIndex.addFile(entry);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        assertEquals(1000, fileIndex.getTotalCount());
    }
}

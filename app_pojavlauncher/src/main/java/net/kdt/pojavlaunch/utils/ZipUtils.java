package net.kdt.pojavlaunch.utils;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipUtils {
    /**
     * Callback for progress reporting during extraction.
     */
    public interface ProgressCallback {
        void onProgress(int percent);
    }

    /**
     * Gets an InputStream for a given ZIP entry, throwing an IOException if the ZIP entry does not
     * exist.
     * @param zipFile The ZipFile to get the entry from
     * @param entryPath The full path inside of the ZipFile
     * @return The InputStream provided by the ZipFile
     * @throws IOException if the entry was not found
     */
    public static InputStream getEntryStream(ZipFile zipFile, String entryPath) throws IOException{
        ZipEntry entry = zipFile.getEntry(entryPath);
        if(entry == null) throw new IOException("No entry in ZIP file: "+entryPath);
        return zipFile.getInputStream(entry);
    }

    /**
     * Extracts all files in a ZipFile inside of a given directory to a given destination directory
     * How to specify dirName:
     * If you want to extract all files in the ZipFile, specify ""
     * If you want to extract a single directory, specify its full path followed by a trailing /
     * @param zipFile The ZipFile to extract files from
     * @param dirName The directory to extract the files from
     * @param destination The destination directory to extract the files into
     * @throws IOException if it was not possible to create a directory or file extraction failed
     */
    public static void zipExtract(ZipFile zipFile, String dirName, File destination) throws IOException {
        zipExtract(zipFile, new String[]{dirName}, destination, null);
    }

    /**
     * Extracts all files under a single directory, reporting progress (0-100) through the callback.
     */
    public static void zipExtract(ZipFile zipFile, String dirName, File destination, ProgressCallback callback) throws IOException {
        zipExtract(zipFile, new String[]{dirName}, destination, callback);
    }

    /**
     * Extracts all files under one or more directories, reporting combined progress (0-100) through
     * the callback based on bytes written over the total bytes of the matching entries. Uses a
     * 256 KB buffer.
     */
    public static void zipExtract(ZipFile zipFile, String[] dirNames, File destination, ProgressCallback callback) throws IOException {
        if (dirNames == null) dirNames = new String[]{""};

        // Collect the matching entries and compute the total size up front.
        List<ZipEntry> toExtract = new ArrayList<>();
        long totalBytes = 0;
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        while (entries.hasMoreElements()) {
            ZipEntry zipEntry = entries.nextElement();
            if (zipEntry.isDirectory()) continue;
            String entryName = zipEntry.getName();
            boolean matches = false;
            for (String d : dirNames) {
                String prefix = (d == null) ? "" : d;
                if (entryName.startsWith(prefix)) { matches = true; break; }
            }
            if (!matches) continue;
            toExtract.add(zipEntry);
            long size = zipEntry.getSize();
            if (size > 0) totalBytes += size;
        }
        if (totalBytes <= 0) totalBytes = 1;

        byte[] buffer = new byte[256 * 1024];
        long written = 0;
        for (ZipEntry zipEntry : toExtract) {
            String matchedPrefix = "";
            for (String d : dirNames) {
                String prefix = (d == null) ? "" : d;
                if (zipEntry.getName().startsWith(prefix)) { matchedPrefix = prefix; break; }
            }
            File zipDestination = new File(destination, zipEntry.getName().substring(matchedPrefix.length()));
            FileUtils.ensureParentDirectory(zipDestination);
            try (InputStream inputStream = zipFile.getInputStream(zipEntry);
                 OutputStream outputStream = new FileOutputStream(zipDestination)) {
                int n;
                while ((n = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, n);
                    written += n;
                    if (callback != null) {
                        int pct = (int) ((written * 100L) / totalBytes);
                        if (pct > 100) pct = 100;
                        callback.onProgress(pct);
                    }
                }
            }
        }
        if (callback != null) callback.onProgress(100);
    }
}
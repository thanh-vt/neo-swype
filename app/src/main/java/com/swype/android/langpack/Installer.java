package com.swype.android.langpack;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Writer;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/* JADX INFO: loaded from: classes.dex */
public class Installer {
    private static final int BUFFER_SIZE = 20480;
    private static final String COMPRESSION_FILE_EXTENSION = ".mp3";
    private static final String HTML_HELP_EXTENSION = ".htm";
    static final String LANGUAGE_METADATA_FILE_EXT = ".mdf";
    private static final String PNG_SEARCH_PATTERN_STRING = "\"(.+?\\.png)\"";
    private static final String REQUIRES_TAG = "[REQ]";
    private static final String STAGING_FOLDER = "langugageDownload/";
    private AssetManager assetManager;
    private SwypeCore core;
    private String languageName;
    private String languagePackFileName;
    String metadataFileName;
    private String stagingFolderName;
    private SwypeApplication swypeApplication;
    private final String[] languageListFiles = {"helplanguages.lst", "languages.lst"};
    private final List<String> extractedFileList = new LinkedList();
    private List<String> deployedFileList = new LinkedList();

    public Installer(String languageName, Context context) {
        this.languageName = languageName;
        this.stagingFolderName = CanonicalizeFileName(STAGING_FOLDER + languageName) + "/";
        this.metadataFileName = CanonicalizeFileName(languageName + LANGUAGE_METADATA_FILE_EXT);
        this.assetManager = context.getAssets();
        this.swypeApplication = (SwypeApplication) context.getApplicationContext();
        this.core = this.swypeApplication.getSwypeCore();
    }

    protected void copyLanguageConfigFiles() throws IOException {
        String[] arr$ = this.languageListFiles;
        for (String s : arr$) {
            File f = new File(s);
            String source = "files/" + s;
            String destination = SwypeApplication.NATIVE_DATA_FILE_DIR + "/" + f.getName();
            if (!fileExists(destination)) {
                copyAssetTo(source, destination);
            }
        }
    }

    public synchronized void uninstall() throws Exception {
        List<String> filesToDelete = new LinkedList<>();
        try {
            filesToDelete = readMetadataFile();
        } catch (Exception e) {
        }
        filterConflictingFiles(filesToDelete);
        for (String file : filesToDelete) {
            deleteFile(file);
        }
        deleteFile(this.metadataFileName);
        removeLanguageFromConfigFile();
    }

    private boolean deleteFile(String fileName) {
        File file = new File(fileName);
        return file.delete();
    }

    private void filterConflictingFiles(List<String> filesToDelete) throws IOException {
        List<String> allZKBs = getAllZkbs();
        for (String zkb : allZKBs) {
            filesToDelete.remove(zkb);
        }
    }

    protected List<String> getAllZkbs() throws IOException {
        File rootDir = new File(SwypeApplication.NATIVE_DATA_FILE_DIR);
        FilenameFilter filter = new FilenameFilter() { // from class: com.swype.android.langpack.Installer.1
            @Override // java.io.FilenameFilter
            public boolean accept(File dir, String name) {
                return name.endsWith(Installer.LANGUAGE_METADATA_FILE_EXT);
            }
        };
        String[] metadataFiles = rootDir.list(filter);
        List<String> allZKBs = new LinkedList<>();
        if (metadataFiles != null) {
            for (String mdfFile : metadataFiles) {
                String metafile = CanonicalizeFileName(mdfFile);
                if (!this.metadataFileName.equals(metafile)) {
                    List<String> fileList = readMetadataFile(metafile);
                    for (String file : fileList) {
                        if (file.toLowerCase().endsWith(".zkb.le")) {
                            if (file.startsWith(REQUIRES_TAG)) {
                                allZKBs.add(file.substring(REQUIRES_TAG.length()));
                            } else {
                                allZKBs.add(file);
                            }
                        }
                    }
                }
            }
        }
        return allZKBs;
    }

    protected List<String> readMetadataFile(String fileName) throws IOException {
        List<String> fileList = new LinkedList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(fileName), 8192);
            while (true) {
                String file = reader.readLine();
                if (file == null) {
                    break;
                }
                fileList.add(file);
            }
            return fileList;
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
    }

    protected List<String> readMetadataFile() throws IOException {
        return readMetadataFile(this.metadataFileName);
    }

    public void install(String languagePackFileName) throws Exception {
        boolean stagingFolderReady;
        this.languagePackFileName = languagePackFileName;
        if (fileExists(this.stagingFolderName)) {
            stagingFolderReady = deleteAllFiles(this.stagingFolderName);
        } else {
            stagingFolderReady = makeStagingFolder();
        }
        copyLanguageConfigFiles();
        if (stagingFolderReady) {
            boolean isExtracted = extractFiles();
            if (isExtracted && moveExtractedFiles()) {
                copyHelpFileResources();
                createMetadataFile();
                addLanguageToConfigFile();
                deleteDownloadedFile();
            }
            deleteStagingFolder();
        }
    }

    private void copyHelpFileResources() throws IOException {
        for (String fileName : this.deployedFileList) {
            if (fileName.endsWith(HTML_HELP_EXTENSION)) {
                List<String> pngFiles = getHelpResourcesFromFile(fileName);
                if (pngFiles.size() > 0) {
                    for (String file : pngFiles) {
                        String filePath = SwypeApplication.NATIVE_DATA_FILE_DIR + "/" + file;
                        if (!fileExists(filePath) && assetExists(file)) {
                            String assetPath = "files/" + file;
                            copyAssetTo(assetPath, filePath);
                        }
                    }
                }
            }
        }
    }

    public List<String> getHelpResourcesFromFile(String fileName) {
        String resource;
        List<String> resources = new LinkedList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(fileName));
            Pattern pattern = Pattern.compile(PNG_SEARCH_PATTERN_STRING);
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                Matcher match = pattern.matcher(line);
                if (match.find() && (resource = match.group(1)) != null && !resources.contains(resource)) {
                    resources.add(resource);
                }
            }
        } catch (Exception e) {
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e2) {
                }
            }
        }
        return resources;
    }

    private boolean addLanguageToConfigFile() {
        return this.core.addLanguageToConfigFile(this.languageName);
    }

    private boolean removeLanguageFromConfigFile() {
        return this.core.removeLanguageFromConfigFile(this.languageName);
    }

    private void deleteStagingFolder() throws IOException {
        deleteAllFiles(this.stagingFolderName);
        File folder = new File(this.stagingFolderName);
        folder.delete();
    }

    private boolean makeStagingFolder() {
        File folder = new File(this.stagingFolderName);
        boolean success = folder.mkdirs();
        return success;
    }

    private boolean moveExtractedFiles() {
        boolean success = false;
        for (String fileName : this.extractedFileList) {
            if (fileName.startsWith(REQUIRES_TAG)) {
                String actualFileName = fileName.substring(REQUIRES_TAG.length());
                this.deployedFileList.add(REQUIRES_TAG + CanonicalizeFileName(actualFileName));
            } else {
                File file = new File(fileName);
                String moveTo = CanonicalizeFileName(file.getName());
                File newPath = new File(moveTo);
                success |= file.renameTo(newPath);
                if (!success) {
                    break;
                }
                this.deployedFileList.add(moveTo);
            }
        }
        return success;
    }

    private boolean deleteAllFiles(String folderName) throws IOException {
        boolean success = false;
        File folder = new File(folderName);
        String[] fileList = folder.list();
        if (fileList != null && fileList.length > 0) {
            for (String fileName : fileList) {
                File file = new File(folder, fileName);
                success |= file.delete();
                if (!success) {
                    return success;
                }
            }
            return success;
        }
        return true;
    }

    protected boolean createMetadataFile() throws IOException {
        Log.d(ConfigSetting.LOGTAG, "Creating metadata file");
        Writer writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(this.metadataFileName));
            for (String fileName : this.deployedFileList) {
                Log.d(ConfigSetting.LOGTAG, "Metadata file name: " + fileName);
                writer.write(fileName);
                writer.write("\n");
            }
            return true;
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    protected boolean extractFiles() throws IOException {
        ZipInputStream languagePackZipInputStream = null;
        try {
            InputStream languagePackInputStream = new FileInputStream(this.languagePackFileName);
            languagePackZipInputStream = new ZipInputStream(new BufferedInputStream(languagePackInputStream, BUFFER_SIZE));
            byte[] fileDataBuffer = new byte[BUFFER_SIZE];
            while (true) {
                ZipEntry languageResourceZipEntry = languagePackZipInputStream.getNextEntry();
                if (languageResourceZipEntry == null) {
                    break;
                }
                String languageResourceFileName = languageResourceZipEntry.getName();
                String outputFileName = getStagingFolder() + languageResourceFileName;
                String deployPath = CanonicalizeFileName(languageResourceFileName);
                if (assetExists(languageResourceFileName) || fileExists(deployPath)) {
                    this.extractedFileList.add(REQUIRES_TAG + languageResourceFileName);
                } else {
                    FileOutputStream languageResourceOutputStream = new FileOutputStream(outputFileName);
                    OutputStream out = new BufferedOutputStream(languageResourceOutputStream, BUFFER_SIZE);
                    while (true) {
                        int bytesRead = languagePackZipInputStream.read(fileDataBuffer);
                        if (bytesRead == -1) {
                            break;
                        }
                        out.write(fileDataBuffer, 0, bytesRead);
                    }
                    out.close();
                    if (outputFileName.endsWith(COMPRESSION_FILE_EXTENSION)) {
                        String unzipFileName = outputFileName.substring(0, outputFileName.length() - COMPRESSION_FILE_EXTENSION.length());
                        InputStream ins = new FileInputStream(outputFileName);
                        ZipInputStream in = new ZipInputStream(ins);
                        ZipEntry entry = in.getNextEntry();
                        if (entry != null) {
                            BufferedInputStream bis = new BufferedInputStream(in, BUFFER_SIZE);
                            FileOutputStream unzipFileStream = new FileOutputStream(unzipFileName);
                            OutputStream bos = new BufferedOutputStream(unzipFileStream, BUFFER_SIZE);
                            boolean success = copy(bis, bos);
                            bos.close();
                            bis.close();
                            Log.d(ConfigSetting.LOGTAG, "Uncompressed file: " + outputFileName + " Success: " + success);
                        } else {
                            in.close();
                            File file = new File(outputFileName);
                            File newFile = new File(unzipFileName);
                            file.renameTo(newFile);
                            Log.d(ConfigSetting.LOGTAG, "Renaming file: " + outputFileName);
                        }
                        outputFileName = unzipFileName;
                    }
                    this.extractedFileList.add(outputFileName);
                }
            }
            return true;
        } finally {
            if (languagePackZipInputStream != null) {
                languagePackZipInputStream.close();
            }
        }
    }

    private boolean assetExists(String assetName) {
        return this.swypeApplication.isInAssets("files/" + assetName);
    }

    protected boolean deleteDownloadedFile() {
        File downloadedFile = new File(this.languagePackFileName);
        return downloadedFile.delete();
    }

    protected boolean fileExists(String name) {
        try {
            File file = new File(name);
            boolean isThere = file.exists();
            return isThere;
        } catch (SecurityException ex) {
            Log.e(ConfigSetting.LOGTAG, "Security exception in file.exists(): " + ex);
            return false;
        }
    }

    public String getStagingFolder() {
        return this.stagingFolderName;
    }

    protected boolean copy(InputStream in, OutputStream out) throws IOException {
        byte[] fileDataBuffer = new byte[BUFFER_SIZE];
        while (true) {
            int bytesRead = in.read(fileDataBuffer);
            if (bytesRead != -1) {
                out.write(fileDataBuffer, 0, bytesRead);
            } else {
                return true;
            }
        }
    }

    private boolean copyAssetTo(String asset, String destinationPath) throws IOException {
        InputStream in = this.assetManager.open(asset);
        BufferedInputStream bis = new BufferedInputStream(in, BUFFER_SIZE);
        OutputStream out = new FileOutputStream(destinationPath);
        BufferedOutputStream bos = new BufferedOutputStream(out);
        boolean success = copy(bis, bos);
        bos.close();
        bis.close();
        return success;
    }

    private String CanonicalizeFileName(String name) {
        return SwypeApplication.NATIVE_DATA_FILE_DIR + "/" + name;
    }
}

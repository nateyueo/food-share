package com.foodshare.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;
import jakarta.annotation.PostConstruct;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUtil {

    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    @Value("${file.access-path:/files/}")
    private String accessPath;

    @PostConstruct
    public void ensureUploadBaseDir() {
        File baseDir = new File(uploadPath);
        if (!baseDir.exists() && !baseDir.mkdirs()) {
            throw new IllegalStateException("上传目录不存在且无法创建: " + baseDir.getAbsolutePath());
        }
    }

    public String save(MultipartFile file, String folder) {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        try {
            return saveBytes(file.getBytes(), folder, extension);
        } catch (IOException exception) {
            throw new IllegalStateException("文件保存失败", exception);
        }
    }

    public String saveBytes(byte[] bytes, String folder, String extension) {
        File dir = ensureFolder(folder);
        File target = new File(dir, buildFileName(extension));
        try {
            Files.write(target.toPath(), bytes);
        } catch (IOException exception) {
            throw new IllegalStateException("文件保存失败", exception);
        }
        return buildAccessPath(folder, target.getName());
    }

    private File ensureFolder(String folder) {
        File dir = new File(uploadPath, folder);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("创建上传目录失败");
        }
        return dir;
    }

    private String buildFileName(String extension) {
        String fileName = UUID.randomUUID().toString().replace("-", "");
        if (extension != null && !extension.isBlank()) {
            return fileName + "." + extension;
        }
        return fileName;
    }

    private String buildAccessPath(String folder, String fileName) {
        return accessPath + folder + "/" + fileName;
    }
}
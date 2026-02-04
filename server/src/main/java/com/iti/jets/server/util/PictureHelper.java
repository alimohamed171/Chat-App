package com.iti.jets.server.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class PictureHelper {
    private PictureHelper() {}

    private static final String APP_DATA_DIR = System.getProperty("user.home") + File.separator + "JETS_Chat_App";
    private static final String UPLOAD_DIR = APP_DATA_DIR + File.separator + "profile_pics";

    public static String uploadProfilePicture(File file) {
        if (file == null) return null;

        if (!file.exists() || !file.isFile()) {
            return "Error: File not found";
        }

        String fileName = file.getName();
        String extension = "";
        int i = fileName.lastIndexOf('.');
        if (i > 0) {
            extension = fileName.substring(i + 1).toLowerCase();
        }

        if (!extension.matches("png|jpg|jpeg")) {
            return "Error: Invalid file extension. Only PNG, JPG, and JPEG allowed.";
        }

        if (file.length() > 2 * 1024 * 1024) {
            return "Error: Profile picture too large (max 2 MB)";
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String newFileName = UUID.randomUUID().toString() + "." + extension;
            Path destPath = uploadPath.resolve(newFileName);

            Files.copy(file.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);

            return destPath.toAbsolutePath().toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Upload failed";
        }
    }
}
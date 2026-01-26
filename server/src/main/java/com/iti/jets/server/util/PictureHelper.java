package com.iti.jets.server.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public class PictureHelper {
    private PictureHelper(){}
    private static final String UPLOAD_DIR = "server/src/main/resources/uploads/profile_pics";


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

        if (!extension.equals("png") && !extension.equals("jpg") && !extension.equals("jpeg")) {
            return "Error: Invalid file extension. Only PNG, JPG, and JPEG allowed.";
        }

        if (file.length() > 2 * 1024 * 1024) {
            return "Error: Profile picture too large (max 2 MB)";
        }

        try {
            String newFileName = UUID.randomUUID() + "." + extension;
            File destFile = new File(UPLOAD_DIR, newFileName);

            try (InputStream fileInputStream = new FileInputStream(file);
                 FileOutputStream fos = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }

            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Upload failed";
        }
    }



}

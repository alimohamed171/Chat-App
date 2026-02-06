package com.iti.jets.client.util.ui;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.common.dto.model.MessageDTO;
import javafx.application.Platform;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.RandomAccessFile;

public class FileDownloadUtil {

    public static void handleFileDownload(MessageDTO message) {
        //where to save the file
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Download File");
        fileChooser.setInitialFileName(message.getContent());
        File saveFile = fileChooser.showSaveDialog(null);

        if (saveFile != null) {
            new Thread(() -> {
                try (RandomAccessFile raf = new RandomAccessFile(saveFile, "rw")) {
                    long offset = 0;
                    int chunkSize = 1024 * 1024;
                    byte[] chunk;

                    do {
                        chunk = RmiManager.getInstance()
                                .getChatService()
                                .downloadFileChunk(message.getFilePath(), offset, chunkSize);

                        if (chunk != null) {
                            raf.write(chunk);
                            offset += chunk.length;
                        }
                    } while (chunk != null && chunk.length == chunkSize);

                    Platform.runLater(() -> AlertFactory.showSuccess("Download finished: " + saveFile.getName()));

                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> AlertFactory.showError("Download failed: " + e.getMessage()));
                }
            }).start();
        }
    }
}

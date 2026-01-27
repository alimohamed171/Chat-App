package com.iti.jets.client.util.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

import java.io.File;

public class ProfilePicUtil {
    private static final double SIZE = 40;

    //try to get the pic and if it doesn't exist ro fail to load for any reason we put the First letter
    public static Node createAvatar(String name, String picPath) {
        return createAvatar(name, picPath, SIZE);
    }

    public static Node createAvatar(String name, String picPath, double size) {
        double radius = size / 2;
        if (picPath != null && !picPath.isBlank()) {
            File file = new File(picPath);
            if (file.exists()) {
                try {
                    Image img = new Image(file.toURI().toString(), size, size, false, true);
                    ImageView imageView = new ImageView(img);
                    imageView.setFitWidth(size);
                    imageView.setFitHeight(size);
                    Circle clip = new Circle(radius, radius, radius);
                    imageView.setClip(clip);

                    return imageView;
                } catch (Exception e) {
                    System.err.println("Failed to load image: " + e.getMessage());
                }
            }
        }
        Label label = new Label(name.substring(0, 1).toUpperCase());
        label.setMinSize(size, size);
        label.setMaxSize(size, size);
        label.setAlignment(Pos.CENTER);
        label.getStyleClass().add("avatar");

        return label;
    }

    public static void createSmallAvatar(String userName, String profilePicturePath, double size) {
//        if (profilePicturePath != null && !profilePicturePath.isEmpty()) {
//            File file = new File(profilePicturePath);
//            if (file.exists()) {
//                return createSmallImageAvatar(profilePicturePath, size);
//            }
//        }
//        return createSmallTextAvatar(userName, size);
    }
}

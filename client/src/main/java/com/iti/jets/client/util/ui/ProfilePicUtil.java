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
        double radius = SIZE / 2;
        if (picPath != null && !picPath.isBlank()) {
            File file = new File(picPath);
            if (file.exists()) {
                try {
                    Image img = new Image(file.toURI().toString(), SIZE, SIZE, false, true);
                    ImageView imageView = new ImageView(img);
                    imageView.setFitWidth(SIZE);
                    imageView.setFitHeight(SIZE);
                    Circle clip = new Circle(radius, radius, radius);
                    imageView.setClip(clip);

                    return imageView;
                } catch (Exception e) {
                    System.err.println("Failed to load image: " + e.getMessage());
                }
            }
        }
        Label label = new Label(name.substring(0, 1).toUpperCase());
        label.setMinSize(SIZE, SIZE);
        label.setMaxSize(SIZE, SIZE);
        label.setAlignment(Pos.CENTER);
        label.getStyleClass().add("avatar");

        return label;
    }
}

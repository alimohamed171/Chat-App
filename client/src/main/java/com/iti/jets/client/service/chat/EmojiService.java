package com.iti.jets.client.service.chat;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.stage.Popup;

public class EmojiService {
    private Popup emojiPopup;
    private final TextArea messageInput;

    public EmojiService(TextArea messageInput) {
        this.messageInput = messageInput;
    }

    public void handleShowEmoji(ActionEvent event) {

        if (emojiPopup != null && emojiPopup.isShowing()) {
            emojiPopup.hide();
            return;
        }

        emojiPopup = new Popup();
        emojiPopup.setAutoHide(true);

        GridPane emojiGrid = new GridPane();
        emojiGrid.setPadding(new Insets(10));
        emojiGrid.setHgap(8);
        emojiGrid.setVgap(8);
        emojiGrid.getStyleClass().add("emoji-grid");

        String[] emojis = {
                "😀","😁","😂","🤣","😊",
                "😍","😘","😎","😭","😡",
                "👍","👎","👏","🙏","❤",
                "🔥","🎉","😢","😴","🤔"
        };

        int col = 0, row = 0;

        for (String emoji : emojis) {
            Button emojiBtn = new Button(emoji);
            emojiBtn.getStyleClass().add("emoji-btn");

            emojiBtn.setOnAction(e -> {
                insertEmoji(emoji);
                emojiPopup.hide();
            });

            emojiGrid.add(emojiBtn, col++, row);

            if (col == 5) {
                col = 0;
                row++;
            }
        }

        emojiPopup.getContent().add(emojiGrid);

        // Location calculation
        Button sourceButton = (Button) event.getSource();
        double x = sourceButton.localToScreen(0, 0).getX();
        double y = sourceButton.localToScreen(0, sourceButton.getHeight()).getY();

        emojiPopup.show(sourceButton.getScene().getWindow(), x, y - 200);
    }

    private void insertEmoji(String emoji) {
        int caretPos = messageInput.getCaretPosition();
        messageInput.insertText(caretPos, emoji);
        messageInput.requestFocus();
    }
}

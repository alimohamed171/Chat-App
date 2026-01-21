package com.iti.jets.common.dto.model;

import java.io.Serial;
import java.io.Serializable;

public class MessageFormatDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String fontFamily;
    private int fontSize;
    private String fontColor;
    private String backgroundColor;
    private boolean bold;
    private boolean italic;
    private boolean underline;
    private String emoji;

    public MessageFormatDTO() {
        this.fontFamily = "Arial";
        this.fontSize = 12;
        this.fontColor = "#000000";
        this.backgroundColor = "#FFFFFF";
        this.bold = false;
        this.italic = false;
        this.underline = false;
    }

    public MessageFormatDTO(String fontFamily,
                            int fontSize,
                            String fontColor,
                            String backgroundColor,
                            boolean bold,
                            boolean italic,
                            boolean underline,
                            String emoji) {

        this.fontFamily = fontFamily;
        this.fontSize = fontSize;
        this.fontColor = fontColor;
        this.backgroundColor = backgroundColor;
        this.bold = bold;
        this.italic = italic;
        this.underline = underline;
        this.emoji = emoji;
    }

    // Getters and Setters
    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public String getFontColor() {
        return fontColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public boolean isBold() {
        return bold;
    }

    public void setBold(boolean bold) {
        this.bold = bold;
    }

    public boolean isItalic() {
        return italic;
    }

    public void setItalic(boolean italic) {
        this.italic = italic;
    }

    public boolean isUnderline() {
        return underline;
    }

    public void setUnderline(boolean underline) {
        this.underline = underline;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    @Override
    public String toString() {
        return "MessageFormatDTO{" +
                "fontFamily='" + fontFamily + '\'' +
                ", fontSize=" + fontSize +
                ", fontColor='" + fontColor + '\'' +
                ", backgroundColor='" + backgroundColor + '\'' +
                ", bold=" + bold +
                ", italic=" + italic +
                ", underline=" + underline +
                ", emoji='" + emoji + '\'' +
                '}';
    }
}

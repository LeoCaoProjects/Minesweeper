
package minesweeper.utils;

import java.awt.Font;
import java.io.InputStream;

public class FontLoader {
    public static Font loadFont(String path, float size) {
        try (InputStream is = FontLoader.class.getResourceAsStream(path)) {
            return Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(size);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load font: " + path, e);
        }
    }
}

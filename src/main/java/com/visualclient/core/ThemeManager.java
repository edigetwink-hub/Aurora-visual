package com.visualclient.core;

public class ThemeManager {
    public enum Theme { BLUR, GLASS, DARK }
    
    private static Theme currentTheme = Theme.DARK;
    
    // Цвета (ARGB)
    public static int getBackgroundColor() {
        return switch (currentTheme) {
            case BLUR -> 0x99000000; // Темная полупрозрачность
            case GLASS -> 0x66FFFFFF; // Белая полупрозрачность (стекло)
            case DARK -> 0xEE101010;  // Сплошной темный
        };
    }

    public static int getAccentColor() {
        return switch (currentTheme) {
            case BLUR -> 0xFF8A2BE2; // Фиолетовый (BlueViolet)
            case GLASS -> 0xFF00BFFF; // Голубой
            case DARK -> 0xFF4A90D9; // Синий
        };
    }

    public static int getTextColor() {
        return currentTheme == Theme.GLASS ? 0xFF000000 : 0xFFFFFFFF;
    }

    public static void setTheme(Theme theme) {
        currentTheme = theme;
    }

    public static Theme getTheme() {
        return currentTheme;
    }
}

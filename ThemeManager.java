package com.visualclient.core;

public class ThemeManager {
    public enum Theme { DARK, GLASS, BLUR }

    private static Theme currentTheme = Theme.DARK;

    public static void setTheme(Theme theme) { currentTheme = theme; }
    public static Theme getTheme() { return currentTheme; }

    /** Затемнение экрана под меню. */
    public static int dim() {
        return switch (currentTheme) {
            case DARK -> 0x88000000;
            case GLASS -> 0x55000000;
            case BLUR -> 0x99050510;
        };
    }

    /** Фон главных панелей. */
    public static int panel() {
        return switch (currentTheme) {
            case DARK -> 0xF20F0F14;
            case GLASS -> 0xB0181826;
            case BLUR -> 0xCC0B0B12;
        };
    }

    /** Фон карточек внутри панелей. */
    public static int card() {
        return switch (currentTheme) {
            case DARK -> 0xFF15151B;
            case GLASS -> 0x30FFFFFF;
            case BLUR -> 0x80181822;
        };
    }

    public static int cardHover() {
        return switch (currentTheme) {
            case DARK -> 0xFF1B1B23;
            case GLASS -> 0x45FFFFFF;
            case BLUR -> 0xA0202030;
        };
    }

    public static int border() {
        return switch (currentTheme) {
            case DARK -> 0xFF23232C;
            case GLASS -> 0x40FFFFFF;
            case BLUR -> 0x50FFFFFF;
        };
    }

    public static int accent() {
        return switch (currentTheme) {
            case DARK -> 0xFF6A4DE0;
            case GLASS -> 0xFF4DB8FF;
            case BLUR -> 0xFF9B6BFF;
        };
    }

    public static int switchOff() { return 0xFF33333F; }
    public static int text() { return 0xFFFFFFFF; }
    public static int textDim() { return 0xFF6E6E7E; }
    public static int textMid() { return 0xFFA6A6B4; }
    public static int good() { return 0xFF57D987; }
    public static int bad() { return 0xFFFF5A6A; }

    // Старые методы (для совместимости)
    public static int getBackgroundColor() { return panel(); }
    public static int getAccentColor() { return accent(); }
    public static int getTextColor() { return text(); }
}

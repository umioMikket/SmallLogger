package com.umiomikket.logger;

public enum AnsiCode {
    RESET(0),
    BOLD(1), BOLD_RESET(22),
    UNDERLINE(4), UNDERLINE_RESET(24),
    STRIKE(9), STRIKE_RESET(29),

    BLACK(30),
    RED(31),
    GREEN(32),
    YELLOW(33),
    BLUE(34),
    PURPLE(35),
    CYAN(36),
    WHITE(37),

    BRIGHT_BLACK(90),
    BRIGHT_RED(91),
    BRIGHT_GREEN(92),
    BRIGHT_YELLOW(93),
    BRIGHT_BLUE(94),
    BRIGHT_PURPLE(95),
    BRIGHT_CYAN(96),
    BRIGHT_WHITE(97),

    BACKGROUND_BLACK(40),
    BACKGROUND_RED(41),
    BACKGROUND_GREEN(42),
    BACKGROUND_YELLOW(43),
    BACKGROUND_BLUE(44),
    BACKGROUND_PURPLE(45),
    BACKGROUND_CYAN(46),
    BACKGROUND_WHITE(47);

    private final int code;

    AnsiCode(int code) {
        this.code = code;
    }

    public int getCodeNumber() {
        return code;
    }

    public String getCode() {
        return "\u001B[" + code + "m";
    }

    @Override
    public String toString() {
        return getCode();
    }

    public static String color(int r, int g, int b) {
        return String.format("\u001B[38;2;%d;%d;%dm", r, g, b);
    }

    public static String background(int r, int g, int b) {
        return String.format("\u001B[48;2;%d;%d;%dm", r, g, b);
    }
}

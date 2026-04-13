package com.umiomikket.logger;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final StackWalker WALKER = StackWalker.getInstance();

    public static void info(String message, Object... args) {
        log(message, "info", "green", args);
    }

    public static void warning(String message, Object... args) {
        log(message, "warning", "yellow", args);
    }

    public static void error(String message, Object... args) {
        log(message, "error", "red", args);
    }

    public static void debug(String message, Object... args) {
        log(message, "debug", "cyan", args);
    }

    private static void log(String message, String type, String color, Object... args) {
        System.out.println(new AnsiString(
            "[" + TIME_FORMATTER.format(LocalTime.now()) + "] " +
            "[" + getCallerInfo() + "] " +
            "{" + color + ":[" + type + "]} " +
            "{" + color + ":" + message + "}", args
        ));
    }

    private static String getCallerInfo() {
        return WALKER.walk(frames -> frames
            .skip(3)
            .findFirst()
            .map(f -> f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + ":" + f.getLineNumber())
            .orElse("Unknown Source")
        );
    }
}

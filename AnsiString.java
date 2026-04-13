import java.awt.*;
import java.util.regex.Matcher;

public class AnsiString {
    private final String formatted;

    public AnsiString(String text, Object... args) {
        text = parseArguments(text, args);
        text = parseTags(text, Logger.AnsiCode.RESET.toString());
        text = parseMarkdown(text);
        formatted = text;
    }

    private String parseArguments(String text, Object... args) {
        if (args == null || args.length == 0) return text;

        for (int i = 0; i < args.length; i++) {
            String value = args[i] == null ? "null" : args[i].toString();
            String regex = "(?<!\\\\)\\{" + i + "}";
            text = text.replaceAll(regex, Matcher.quoteReplacement(value));
        }

        return text.replace("\\{", "{");
    }

    private String parseMarkdown(String text) {
        text = text.replaceAll("(?<!\\\\)\\*(.+?)(?<!\\\\)\\*", Logger.AnsiCode.BOLD + "$1" + Logger.AnsiCode.BOLD_RESET);
        text = text.replaceAll("(?<!\\\\)_(.+?)(?<!\\\\)_", Logger.AnsiCode.UNDERLINE + "$1" + Logger.AnsiCode.UNDERLINE_RESET);
        text = text.replaceAll("(?<!\\\\)~(.+?)(?<!\\\\)~", Logger.AnsiCode.STRIKE + "$1" + Logger.AnsiCode.STRIKE_RESET);
        return text.replace("\\*", "*").replace("\\_", "_").replace("\\~", "~");
    }

    private String parseTags(String text, String code) {
        StringBuilder builder = new StringBuilder(code);
        char oldestChar = ' ';

        for (int i = 0; i < text.length(); i++) {
            char currentChar = text.charAt(i);

            if (currentChar == '{' && oldestChar != '\\') {
                String content = text.substring(i);
                int tagLength = findTagLength(content);
                int tagTextStart = findTagTextStart(content);
                String tagType = parseTagType(getTagType(content));

                if (tagLength == -1 || tagType == null || tagTextStart == -1) {
                    builder.append(currentChar);
                    oldestChar = currentChar;
                    continue;
                }

                builder.append(parseTags(
                        content.substring(tagTextStart, tagLength),
                        tagType
                )).append(code);

                i += tagLength;
                continue;
            }

            builder.append(currentChar);
            oldestChar = currentChar;
        }

        return builder.toString();
    }

    private int findTagLength(String text) {
        int level = 0;

        for (int i = 0; i < text.length(); i++) {
            char currentChar = text.charAt(i);
            if (currentChar == '{') level++;
            if (currentChar == '}') level--;
            if (level == 0) return i;
        }

        return -1;
    }

    private int findTagTextStart(String text) {
        for (int i = 1; i < text.length(); i++) {
            char currentChar = text.charAt(i);
            if (currentChar == ':') return i + 1;
        }
        return -1;
    }

    private String getTagType(String text) {
        StringBuilder builder = new StringBuilder();

        for (int i = 1; i < text.length(); i++) {
            char currentChar = text.charAt(i);
            if (currentChar == ':') return builder.toString().toUpperCase();
            builder.append(currentChar);
        }

        return null;
    }

    public String parseTagType(String text) {
        if (text == null) return null;
        text = text.replaceAll(" ", "").toUpperCase();

        // background color tag
        if (text.startsWith("B") && text.contains(",")) {
            String[] parts = text.substring(1).split(",");
            try {
                return Logger.AnsiCode.background(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2])
                );
            } catch (Exception e) { return null; }
        }

        // color tag
        if (text.contains(",")) {
            String[] parts = text.split(",");
            try {
                return Logger.AnsiCode.color(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2])
                );
            } catch (Exception e) { return null; }
        }

        // hex color tag
        if (text.startsWith("#")) {
            try {
                Color color = Color.decode(text);
                return Logger.AnsiCode.color(color.getRed(), color.getGreen(), color.getBlue());
            } catch (Exception e) { return null; }
        }

        // hex background color tag
        if (text.startsWith("B#")) {
            try {
                Color color = Color.decode(text.substring(1));
                return Logger.AnsiCode.background(color.getRed(), color.getGreen(), color.getBlue());
            } catch (Exception e) { return null; }
        }

        if (text.startsWith("B_")) {
            try { return Logger.AnsiCode.valueOf(text.replace("B_", "BACKGROUND_")).toString(); }
            catch (Exception e) { return null; }
        }

        // default
        try { return Logger.AnsiCode.valueOf(text).toString(); }
        catch (Exception e) { return null; }
    }

    public String getFormatted() {
        return formatted;
    }

    @Override
    public String toString() {
        return formatted;
    }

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
}
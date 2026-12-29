package com.rocs.rc.ohs.view.util;

/**
 * Provides ANSI-formatted messages for command-line display.
 */
public final class MessageFormatter {

    private static final String RESET = "\u001B[0m";

    private static final String RED = "\u001B[31m";

    private static final String GREEN = "\u001B[32m";

    /**
     * Prevents instantiation of this utility class.
     */
    private MessageFormatter() { }

    /**
     * Formats a success or informational message in green.
     *
     * @param message the message to format
     * @return the message enclosed by green and reset ANSI codes
     */
    public static String formatMessage(String message) {
        return GREEN + message + RESET;
    }

    /**
     * Formats an error message in red.
     *
     * @param message the message to format
     * @return the message enclosed by red and reset ANSI codes
     */
    public static String formatErrorMessage(String message) {
        return RED + message + RESET;
    }
}

package org.bisag.JKRevenue.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Author: Rajat Gaur
 * Date: 2025-07-23
 * version: 1.0
 * Description: Console Utility
 * Console utility for logging messages based on the active profile.
 */
@Component
public class Console {

    @Value("${spring.profiles.active}")
    private String activeProfile;

    // This method prints the message to the console.
    public void log(String message) {
        if ("dev".equalsIgnoreCase(activeProfile)) {
            System.out.println(message);
        }
    }

    // This method formats the message and prints it to the console.
    public void log(String format, Object... args) {
        if ("dev".equalsIgnoreCase(activeProfile)) {
            System.out.printf(format + "%n", args);
        }
    }

    public void log(int size) {
        if ("dev".equalsIgnoreCase(activeProfile)) {
            System.out.println(size);
        }
    }
}

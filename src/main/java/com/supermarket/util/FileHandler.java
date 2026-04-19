package com.supermarket.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FILE HANDLING: This class handles ALL file reading and writing.
 * Every other class that needs to read or write a file calls this class.
 * This keeps file logic in ONE place - easy to find and fix.
 */
public class FileHandler {

    /**
     * Reads all lines from a file and returns them as a list of Strings.
     * Skips blank lines automatically.
     */
    public static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + filePath + " -> " + e.getMessage());
        }
        return lines;
    }

    /**
     * Writes a list of lines to a file, completely replacing old content.
     * Used when saving the full inventory after a change.
     */
    public static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing file: " + filePath + " -> " + e.getMessage());
        }
    }

    /**
     * Appends a single line to a file without erasing existing content.
     * Used for adding receipts and transaction records.
     */
    public static void appendLine(String filePath, String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error appending to file: " + filePath + " -> " + e.getMessage());
        }
    }
}

package com.supermarket.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

//handles ALL file reading and writing.

public class FileHandler {
    public static String[] splitLine(String line) {
        String[] parts = line.trim().split(",");
        return parts;
    }

    //reading from the file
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
            System.out.println("Error reading file: " + filePath
                    + " → " + e.getMessage());
        }
        return lines;
    }


     //Writes a list of lines to a file, replacing all old content.

    public static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing file: " + filePath
                    + " → " + e.getMessage());
        }
    }


     // Appends a single line to a file without erasing existing content.

    public static void appendLine(String filePath, String line) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error appending to file: " + filePath
                    + " → " + e.getMessage());
        }
    }
}

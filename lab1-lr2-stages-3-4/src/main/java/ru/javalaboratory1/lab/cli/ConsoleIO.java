package ru.javalaboratory1.lab.cli;

import java.util.Scanner;

public class ConsoleIO {

    private final Scanner scanner;

    public ConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            println("Поле не может быть пустым. Попробуйте снова.");
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                double value = Double.parseDouble(line);
                if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
                    println("Введите положительное число (больше нуля).");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                println("Введите корректное число.");
            }
        }
    }

    public double readNonNegativeDouble(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                double value = Double.parseDouble(line);
                if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
                    println("Введите неотрицательное число (0 и выше).");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                println("Введите корректное число.");
            }
        }
    }

    public void println(String message) {
        System.out.println(message);
    }

    public void print(String message) {
        System.out.print(message);
    }
}

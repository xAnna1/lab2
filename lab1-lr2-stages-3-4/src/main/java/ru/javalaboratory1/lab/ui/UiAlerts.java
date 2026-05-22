package ru.javalaboratory1.lab.ui;

import javafx.scene.control.Alert;

/**
 * Простые диалоги-сообщения для пользователя.
 * Stacktrace никогда не показывается — только понятный текст.
 */
public class UiAlerts {

    private UiAlerts() {}

    public static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Сообщение");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

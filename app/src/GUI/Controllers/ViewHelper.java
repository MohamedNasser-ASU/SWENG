package GUI.Controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/**
 * Small display helpers shared by the controllers: filling table columns, formatting
 * numbers and dates, reading numbers typed into text fields, and showing messages.
 * No hotel rules live here; those are all in the backend.
 */
public class ViewHelper {
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEE d MMM yyyy");
    private static final DateTimeFormatter TODAY = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy");

    /** Fills a table column with the text returned for each row. */
    public static <S> void bind(TableColumn<S, String> column, Function<S, String> value) {
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
    }

    public static String money(double amount) {
        return String.format("%,.2f", amount);
    }

    public static String date(LocalDate date) {
        return date == null ? "" : date.format(SHORT_DATE);
    }

    public static String longDate(LocalDate date) {
        return date == null ? "" : date.format(LONG_DATE);
    }

    public static String today() {
        return LocalDate.now().format(TODAY);
    }

    /** Reads a whole number typed by the user. Range checks are left to the backend. */
    public static int readInt(String text, String fieldName) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(fieldName + " is required.");
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    /** Reads an amount typed by the user. Range checks are left to the backend. */
    public static double readAmount(String text, String fieldName) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(fieldName + " is required.");
        try {
            return Double.parseDouble(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    public static void showError(Label label, String message) {
        label.getStyleClass().removeAll("success-label", "error-label");
        label.getStyleClass().add("error-label");
        label.setText(message);
    }

    public static void showSuccess(Label label, String message) {
        label.getStyleClass().removeAll("success-label", "error-label");
        label.getStyleClass().add("success-label");
        label.setText(message);
    }

    public static void clear(Label label) {
        label.setText("");
    }

    /** Shows or hides a node and lets the layout close the gap when hidden. */
    public static void show(javafx.scene.Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}

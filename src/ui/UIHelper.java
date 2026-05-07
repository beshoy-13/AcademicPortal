package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.*;

/**
 * Reusable UI building-block helpers for a clean, consistent look.
 */
public class UIHelper {

    // ── Page title bar ───────────────────────────────────────────────────────
    public static HBox pageHeader(String title, String subtitle) {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(24, 28, 12, 28));

        VBox texts = new VBox(2);
        Label h = new Label(title);
        h.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + MainApp.C_TEXT + ";");
        Label s = new Label(subtitle);
        s.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MainApp.C_MUTED + ";");
        texts.getChildren().addAll(h, s);

        bar.getChildren().add(texts);
        return bar;
    }

    // ── Card container ───────────────────────────────────────────────────────
    public static VBox card(String title) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10; " +
            "-fx-border-color: " + MainApp.C_BORDER + "; -fx-border-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);"
        );
        if (title != null && !title.isEmpty()) {
            Label lbl = new Label(title);
            lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + MainApp.C_TEXT + ";");
            Separator sep = new Separator();
            sep.setStyle("-fx-background-color: " + MainApp.C_BORDER + ";");
            card.getChildren().addAll(lbl, sep);
        }
        return card;
    }

    // ── Primary action button ────────────────────────────────────────────────
    public static Button primaryBtn(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + MainApp.C_ACCENT + "; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 7; " +
            "-fx-padding: 8 18; -fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: #1D4ED8; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 7; " +
            "-fx-padding: 8 18; -fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: " + MainApp.C_ACCENT + "; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 7; " +
            "-fx-padding: 8 18; -fx-cursor: hand;"
        ));
        return btn;
    }

    // ── Danger button ────────────────────────────────────────────────────────
    public static Button dangerBtn(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + MainApp.C_DANGER + "; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 7; " +
            "-fx-padding: 8 18; -fx-cursor: hand;"
        );
        return btn;
    }

    // ── Secondary / ghost button ─────────────────────────────────────────────
    public static Button secondaryBtn(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + MainApp.C_ACCENT + "; " +
            "-fx-font-size: 13px; -fx-border-color: " + MainApp.C_ACCENT + "; " +
            "-fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 8 18; -fx-cursor: hand;"
        );
        return btn;
    }

    // ── Success label ────────────────────────────────────────────────────────
    public static Label successLabel(String msg) {
        Label lbl = new Label(" " + msg);
        lbl.setStyle("-fx-text-fill: " + MainApp.C_ACCENT2 + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        return lbl;
    }

    // ── Error label ──────────────────────────────────────────────────────────
    public static Label errorLabel(String msg) {
        Label lbl = new Label(" " + msg);
        lbl.setStyle("-fx-text-fill: " + MainApp.C_DANGER + "; -fx-font-size: 12px;");
        return lbl;
    }

    // ── Section divider label ────────────────────────────────────────────────
    public static Label sectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + MainApp.C_MUTED + ";");
        return lbl;
    }

    // ── Stat card for dashboard ──────────────────────────────────────────────
    public static VBox statCard(String letter, String number, String label, String accent) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(18, 22, 18, 22));
        box.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10; " +
            "-fx-border-color: " + MainApp.C_BORDER + "; -fx-border-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 6, 0, 0, 2);"
        );
        Label badge = new Label(letter);
        badge.setStyle(
            "-fx-background-color: " + accent + "22; -fx-text-fill: " + accent + "; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 6; " +
            "-fx-padding: 4 8;"
        );
        Label num = new Label(number);
        num.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MainApp.C_MUTED + ";");
        box.getChildren().addAll(badge, num, lbl);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    // ── Form row: label + field ──────────────────────────────────────────────
    public static HBox formRow(String labelText, Control field) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(labelText);
        lbl.setMinWidth(130);
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + MainApp.C_TEXT + ";");
        HBox.setHgrow(field, Priority.ALWAYS);
        row.getChildren().addAll(lbl, field);
        return row;
    }

    // ── Generic TableView builder ────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public static <T> TableView<T> buildTable(String... cols) {
        TableView<T> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("No data found."));
        for (String col : cols) {
            TableColumn<T, String> tc = new TableColumn<>(col);
            tc.setCellValueFactory(new PropertyValueFactory<>(col.toLowerCase().replace(" ", "_")));
            tv.getColumns().add(tc);
        }
        VBox.setVgrow(tv, Priority.ALWAYS);
        return tv;
    }

    // ── Refresh table from ResultSet ─────────────────────────────────────────
    public static TableView<javafx.collections.ObservableList<String>> buildDynamicTable(
            java.sql.ResultSet rs) throws java.sql.SQLException {

        TableView<javafx.collections.ObservableList<String>> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("No data found."));
        VBox.setVgrow(tv, Priority.ALWAYS);

        java.sql.ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();

        for (int i = 1; i <= cols; i++) {
            final int idx = i - 1;
            TableColumn<javafx.collections.ObservableList<String>, String> col =
                new TableColumn<>(meta.getColumnLabel(i));
            col.setCellValueFactory(param ->
                new javafx.beans.property.SimpleStringProperty(param.getValue().get(idx)));
            tv.getColumns().add(col);
        }

        javafx.collections.ObservableList<javafx.collections.ObservableList<String>> data =
            javafx.collections.FXCollections.observableArrayList();

        while (rs.next()) {
            javafx.collections.ObservableList<String> row =
                javafx.collections.FXCollections.observableArrayList();
            for (int i = 1; i <= cols; i++)
                row.add(rs.getString(i) == null ? "" : rs.getString(i));
            data.add(row);
        }
        tv.setItems(data);
        return tv;
    }

    // ── Alert helpers ────────────────────────────────────────────────────────
    public static void showAlert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public static boolean confirmDialog(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        return a.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }
}

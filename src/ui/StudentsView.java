package ui;

import db.DAO;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentsView extends VBox {

    private TableView<?> table;
    private TextField tfName, tfEmail, tfUpdId, tfUpdName, tfUpdEmail;
    private Label statusLbl;

    public StudentsView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Students", "Manage student accounts"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(18);
        body.setPadding(new Insets(0, 28, 28, 28));

        // ── Table ─────────────────────────────────────────────────────────
        VBox tableCard = UIHelper.card("All Students");
        refreshTable(tableCard);
        body.getChildren().add(tableCard);

        // ── INSERT ────────────────────────────────────────────────────────
        VBox insertCard = UIHelper.card("Add New Student");
        tfName  = new TextField(); tfName.setPromptText("Full Name");
        tfEmail = new TextField(); tfEmail.setPromptText("Email Address");
        Button btnInsert = UIHelper.primaryBtn("Add Student");
        statusLbl = new Label();
        btnInsert.setOnAction(e -> doInsert(tableCard));
        insertCard.getChildren().addAll(
            UIHelper.formRow("Full Name:", tfName),
            UIHelper.formRow("Email:", tfEmail),
            btnInsert, statusLbl
        );

        // ── UPDATE ────────────────────────────────────────────────────────
        VBox updateCard = UIHelper.card("Update Student");
        tfUpdId    = new TextField(); tfUpdId.setPromptText("Student ID");
        tfUpdName  = new TextField(); tfUpdName.setPromptText("New Full Name");
        tfUpdEmail = new TextField(); tfUpdEmail.setPromptText("New Email");
        Button btnUpdate = UIHelper.secondaryBtn("Update");
        Label updStatus = new Label();
        btnUpdate.setOnAction(e -> {
            try {
                int id = Integer.parseInt(tfUpdId.getText().trim());
                boolean ok = DAO.updateStudent(id, tfUpdName.getText().trim(), tfUpdEmail.getText().trim());
                updStatus.setText(ok ? " Updated successfully." : " Update failed.");
                updStatus.setStyle("-fx-text-fill: " + (ok ? MainApp.C_ACCENT2 : MainApp.C_DANGER) + ";");
                if (ok) refreshTable(tableCard);
            } catch (NumberFormatException ex) {
                updStatus.setText(" Enter a valid numeric ID.");
                updStatus.setStyle("-fx-text-fill: " + MainApp.C_DANGER + ";");
            }
        });
        updateCard.getChildren().addAll(
            UIHelper.formRow("Student ID:", tfUpdId),
            UIHelper.formRow("New Name:", tfUpdName),
            UIHelper.formRow("New Email:", tfUpdEmail),
            btnUpdate, updStatus
        );

        HBox ops = new HBox(18);
        HBox.setHgrow(insertCard, Priority.ALWAYS);
        HBox.setHgrow(updateCard, Priority.ALWAYS);
        ops.getChildren().addAll(insertCard, updateCard);

        body.getChildren().add(ops);
        scroll.setContent(body);
        getChildren().add(scroll);
    }

    private void doInsert(VBox tableCard) {
        String name = tfName.getText().trim();
        String email = tfEmail.getText().trim();
        if (name.isEmpty() || email.isEmpty()) {
            statusLbl.setText(" Name and email are required.");
            statusLbl.setStyle("-fx-text-fill: " + MainApp.C_DANGER + ";");
            return;
        }
        int nextId = DAO.getNextId("STUDENT", "STUDENT_ID");
        boolean ok = DAO.insertStudent(nextId, name, email);
        statusLbl.setText(ok ? " Student added (ID: " + nextId + ")." : " Insert failed. Email may already exist.");
        statusLbl.setStyle("-fx-text-fill: " + (ok ? MainApp.C_ACCENT2 : MainApp.C_DANGER) + ";");
        if (ok) { tfName.clear(); tfEmail.clear(); refreshTable(tableCard); }
    }

    private void refreshTable(VBox card) {
        card.getChildren().removeIf(n -> n instanceof TableView);
        try {
            ResultSet rs = DAO.getAllStudents();
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(280);
            card.getChildren().add(tv);
            this.table = tv;
        } catch (SQLException e) {
            card.getChildren().add(UIHelper.errorLabel(e.getMessage()));
        }
    }
}

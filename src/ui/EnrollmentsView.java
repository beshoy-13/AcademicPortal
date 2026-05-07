package ui;

import db.DAO;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EnrollmentsView extends VBox {

    public EnrollmentsView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Enrollments", "Track student program sign-ups and progress"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(18);
        body.setPadding(new Insets(0, 28, 28, 28));

        VBox tableCard = UIHelper.card("All Enrollments");
        refreshTable(tableCard);
        body.getChildren().add(tableCard);

        // INSERT enrollment
        VBox insertCard = UIHelper.card("Enroll a Student");
        ComboBox<String> cbStudent = buildCombo(DAO.getStudentList());
        cbStudent.setPromptText("Select Student"); cbStudent.setMaxWidth(Double.MAX_VALUE);
        ComboBox<String> cbProgram = buildCombo(DAO.getProgramList());
        cbProgram.setPromptText("Select Program"); cbProgram.setMaxWidth(Double.MAX_VALUE);
        Label insStatus = new Label();
        Button btnEnroll = UIHelper.primaryBtn("Enroll");
        btnEnroll.setOnAction(e -> {
            if (cbStudent.getValue()==null || cbProgram.getValue()==null) {
                insStatus.setText(" Select both student and program."); insStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return;
            }
            int sId = Integer.parseInt(cbStudent.getValue().split(" – ")[0]);
            int pId = Integer.parseInt(cbProgram.getValue().split(" – ")[0]);
            int eId = DAO.getNextId("ENROLLMENT","ENROLLMENT_ID");
            boolean ok = DAO.insertEnrollment(eId, sId, pId);
            insStatus.setText(ok ? " Enrolled (ID: "+eId+")." : " Insert failed. Already enrolled?");
            insStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
            if (ok) refreshTable(tableCard);
        });
        insertCard.getChildren().addAll(
            UIHelper.formRow("Student:", cbStudent),
            UIHelper.formRow("Program:", cbProgram),
            btnEnroll, insStatus
        );

        // UPDATE progress
        VBox updateCard = UIHelper.card("Update Progress");
        ComboBox<String> cbEnroll = buildCombo(DAO.getEnrollmentList());
        cbEnroll.setPromptText("Select Enrollment"); cbEnroll.setMaxWidth(Double.MAX_VALUE);
        TextField tfUnits = new TextField(); tfUnits.setPromptText("Units Completed");
        TextField tfPct   = new TextField(); tfPct.setPromptText("Progress % (0–100)");
        Label updStatus = new Label();
        Button btnUpd = UIHelper.secondaryBtn("Update Progress");
        btnUpd.setOnAction(e -> {
            try {
                if (cbEnroll.getValue()==null || tfUnits.getText().isBlank() || tfPct.getText().isBlank()) {
                    updStatus.setText(" All fields required."); updStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return;
                }
                int eId   = Integer.parseInt(cbEnroll.getValue().split(" – ")[0]);
                int units = Integer.parseInt(tfUnits.getText().trim());
                int pct   = Integer.parseInt(tfPct.getText().trim());
                boolean ok = DAO.updateEnrollmentProgress(eId, units, pct);
                updStatus.setText(ok ? " Progress updated." : " Update failed.");
                updStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
                if (ok) refreshTable(tableCard);
            } catch (NumberFormatException ex) {
                updStatus.setText(" Enter valid integers."); updStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";");
            }
        });
        updateCard.getChildren().addAll(
            UIHelper.formRow("Enrollment:", cbEnroll),
            UIHelper.formRow("Units Completed:", tfUnits),
            UIHelper.formRow("Progress %:", tfPct),
            btnUpd, updStatus
        );

        // DELETE enrollment
        VBox deleteCard = UIHelper.card("Remove Enrollment");
        ComboBox<String> cbDel = buildCombo(DAO.getEnrollmentList());
        cbDel.setPromptText("Select Enrollment to Remove"); cbDel.setMaxWidth(Double.MAX_VALUE);
        Label delStatus = new Label();
        Button btnDel = UIHelper.dangerBtn("Delete Enrollment");
        btnDel.setOnAction(e -> {
            if (cbDel.getValue()==null) { delStatus.setText(" Select an enrollment."); delStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return; }
            if (!UIHelper.confirmDialog("Confirm Delete", "Delete this enrollment? This cannot be undone.")) return;
            int eId = Integer.parseInt(cbDel.getValue().split(" – ")[0]);
            boolean ok = DAO.deleteEnrollment(eId);
            delStatus.setText(ok ? " Enrollment deleted." : " Delete failed.");
            delStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
            if (ok) refreshTable(tableCard);
        });
        deleteCard.getChildren().addAll(UIHelper.formRow("Enrollment:", cbDel), btnDel, delStatus);

        HBox ops = new HBox(18);
        HBox.setHgrow(insertCard, Priority.ALWAYS);
        HBox.setHgrow(updateCard, Priority.ALWAYS);
        HBox.setHgrow(deleteCard, Priority.ALWAYS);
        ops.getChildren().addAll(insertCard, updateCard, deleteCard);
        body.getChildren().add(ops);

        scroll.setContent(body);
        getChildren().add(scroll);
    }

    private void refreshTable(VBox card) {
        card.getChildren().removeIf(n -> n instanceof TableView);
        try {
            ResultSet rs = DAO.getAllEnrollments();
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(280);
            card.getChildren().add(tv);
        } catch (SQLException e) { card.getChildren().add(UIHelper.errorLabel(e.getMessage())); }
    }

    private ComboBox<String> buildCombo(List<String[]> list) {
        ComboBox<String> cb = new ComboBox<>();
        for (String[] item : list) cb.getItems().add(item[0] + " – " + item[1]);
        return cb;
    }
}

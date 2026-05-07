package ui;

import db.DAO;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class CredentialsView extends VBox {

    public CredentialsView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Credentials", "Issue and manage digital credentials"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(18);
        body.setPadding(new Insets(0, 28, 28, 28));

        VBox tableCard = UIHelper.card("All Credentials");
        refreshTable(tableCard);
        body.getChildren().add(tableCard);

        // INSERT credential
        VBox insertCard = UIHelper.card("Issue a Credential");
        ComboBox<String> cbStudent = buildCombo(DAO.getStudentList());
        cbStudent.setPromptText("Select Student"); cbStudent.setMaxWidth(Double.MAX_VALUE);
        ComboBox<String> cbProgram = buildCombo(DAO.getProgramList());
        cbProgram.setPromptText("Select Program"); cbProgram.setMaxWidth(Double.MAX_VALUE);
        TextField tfCode = new TextField();
        tfCode.setPromptText("Verification code (auto-filled)");
        tfCode.setText("CRED-" + UUID.randomUUID().toString().substring(0,8).toUpperCase());
        Label insStatus = new Label();
        Button btnIssue = UIHelper.primaryBtn("Issue Credential");
        btnIssue.setOnAction(e -> {
            if (cbStudent.getValue()==null || cbProgram.getValue()==null || tfCode.getText().isBlank()) {
                insStatus.setText(" All fields required."); insStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return;
            }
            int sId  = Integer.parseInt(cbStudent.getValue().split(" – ")[0]);
            int pId  = Integer.parseInt(cbProgram.getValue().split(" – ")[0]);
            int cId  = DAO.getNextId("CREDENTIAL","CREDENTIAL_ID");
            boolean ok = DAO.insertCredential(cId, sId, pId, tfCode.getText().trim());
            insStatus.setText(ok ? " Credential issued (ID: "+cId+")." : " Insert failed. Code may already exist.");
            insStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
            if (ok) {
                tfCode.setText("CRED-"+UUID.randomUUID().toString().substring(0,8).toUpperCase());
                refreshTable(tableCard);
            }
        });
        insertCard.getChildren().addAll(
            UIHelper.formRow("Student:", cbStudent),
            UIHelper.formRow("Program:", cbProgram),
            UIHelper.formRow("Verification Code:", tfCode),
            btnIssue, insStatus
        );

        // DELETE credential
        VBox deleteCard = UIHelper.card("Revoke Credential");
        ComboBox<String> cbDel = buildCombo(DAO.getCredentialList());
        cbDel.setPromptText("Select Credential to Revoke"); cbDel.setMaxWidth(Double.MAX_VALUE);
        Label delStatus = new Label();
        Button btnDel = UIHelper.dangerBtn("Revoke Credential");
        btnDel.setOnAction(e -> {
            if (cbDel.getValue()==null) { delStatus.setText(" Select a credential."); delStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return; }
            if (!UIHelper.confirmDialog("Confirm Revoke", "Permanently delete this credential?")) return;
            int cId = Integer.parseInt(cbDel.getValue().split(" – ")[0]);
            boolean ok = DAO.deleteCredential(cId);
            delStatus.setText(ok ? " Credential revoked." : " Delete failed.");
            delStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
            if (ok) refreshTable(tableCard);
        });
        deleteCard.getChildren().addAll(UIHelper.formRow("Credential:", cbDel), btnDel, delStatus);

        HBox ops = new HBox(18);
        HBox.setHgrow(insertCard, Priority.ALWAYS);
        HBox.setHgrow(deleteCard, Priority.ALWAYS);
        ops.getChildren().addAll(insertCard, deleteCard);
        body.getChildren().add(ops);

        scroll.setContent(body);
        getChildren().add(scroll);
    }

    private void refreshTable(VBox card) {
        card.getChildren().removeIf(n -> n instanceof TableView);
        try {
            ResultSet rs = DAO.getAllCredentials();
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(260);
            card.getChildren().add(tv);
        } catch (SQLException e) { card.getChildren().add(UIHelper.errorLabel(e.getMessage())); }
    }

    private ComboBox<String> buildCombo(List<String[]> list) {
        ComboBox<String> cb = new ComboBox<>();
        for (String[] item : list) cb.getItems().add(item[0] + " – " + item[1]);
        return cb;
    }
}

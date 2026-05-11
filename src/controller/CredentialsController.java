package controller;

import db.DAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.*;
import java.util.*;

public class CredentialsController implements Initializable {

    @FXML private TableView<Map<String,String>> tblCredentials;
    @FXML private TableColumn<Map<String,String>,String> colId, colStudent, colProgram, colCode, colDate;
    @FXML private ComboBox<String> cbStudent, cbProgram, cbDelete;
    @FXML private TextField tfCode;
    @FXML private Label lblIssueStatus, lblRevokeStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId     .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("id")));
        colStudent.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("student")));
        colProgram.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("program")));
        colCode   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("code")));
        colDate   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("date")));
        populateCombos();
        loadCredentials();
        tfCode.setText("CRED-" + UUID.randomUUID().toString().substring(0,8).toUpperCase());
    }

    private void populateCombos() {
        cbStudent.setItems(FXCollections.observableArrayList(
                DAO.getStudentList().stream().map(a -> a[0]+" – "+a[1]).toList()));
        cbProgram.setItems(FXCollections.observableArrayList(
                DAO.getProgramList().stream().map(a -> a[0]+" – "+a[1]).toList()));
        cbDelete.setItems(FXCollections.observableArrayList(
                DAO.getCredentialList().stream().map(a -> a[0]+" – "+a[1]).toList()));
    }

    private void loadCredentials() {
        ObservableList<Map<String,String>> list = FXCollections.observableArrayList();
        try (ResultSet rs = DAO.getAllCredentials()) {
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                row.put("id",      rs.getString("CREDENTIAL_ID"));
                row.put("student", rs.getString("STUDENT"));
                row.put("program", rs.getString("PROGRAM"));
                row.put("code",    rs.getString("VERIFICATION_CODE"));
                row.put("date",    rs.getString("ISSUED_DATE"));
                list.add(row);
            }
        } catch (SQLException e) { System.err.println("[Credentials] " + e.getMessage()); }
        tblCredentials.setItems(list);
    }

    @FXML
    private void issue() {
        if (cbStudent.getValue()==null || cbProgram.getValue()==null || tfCode.getText().isBlank()) {
            setStatus(lblIssueStatus, "All fields required.", false); return;
        }
        int sId = Integer.parseInt(cbStudent.getValue().split(" – ")[0]);
        int pId = Integer.parseInt(cbProgram.getValue().split(" – ")[0]);
        int cId = DAO.getNextId("CREDENTIAL","CREDENTIAL_ID");
        boolean ok = DAO.insertCredential(cId, sId, pId, tfCode.getText().trim());
        setStatus(lblIssueStatus, ok ? "Credential issued (ID: "+cId+")." : "Failed. Code may exist.", ok);
        if (ok) {
            tfCode.setText("CRED-"+UUID.randomUUID().toString().substring(0,8).toUpperCase());
            populateCombos(); loadCredentials();
        }
    }

    @FXML
    private void revoke() {
        if (cbDelete.getValue()==null) { setStatus(lblRevokeStatus, "Select a credential.", false); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Permanently delete this credential?", ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                int cId = Integer.parseInt(cbDelete.getValue().split(" – ")[0]);
                boolean ok = DAO.deleteCredential(cId);
                setStatus(lblRevokeStatus, ok ? "Credential revoked." : "Delete failed.", ok);
                if (ok) { populateCombos(); loadCredentials(); }
            }
        });
    }

    private void setStatus(Label lbl, String msg, boolean success) {
        lbl.setText((success ? "✔  " : "✖  ") + msg);
        lbl.setStyle("-fx-text-fill:"+(success?"#10B981":"#EF4444")+";-fx-font-size:12px;");
    }
}

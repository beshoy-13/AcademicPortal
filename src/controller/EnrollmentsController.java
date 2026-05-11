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

public class EnrollmentsController implements Initializable {

    @FXML private TableView<Map<String,String>> tblEnrollments;
    @FXML private TableColumn<Map<String,String>,String> colId, colStudent, colProgram,
                                                          colDate, colUnits, colProgress;
    @FXML private ComboBox<String> cbStudent, cbProgram, cbEnrollment, cbDelete;
    @FXML private TextField tfUnits, tfPct;
    @FXML private Label lblEnrollStatus, lblUpdateStatus, lblDeleteStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId      .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("id")));
        colStudent .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("student")));
        colProgram .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("program")));
        colDate    .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("date")));
        colUnits   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("units")));
        colProgress.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("progress")));
        populateCombos();
        loadEnrollments();
    }

    private void populateCombos() {
        cbStudent.setItems(FXCollections.observableArrayList(
                DAO.getStudentList().stream().map(a -> a[0]+" – "+a[1]).toList()));
        cbProgram.setItems(FXCollections.observableArrayList(
                DAO.getProgramList().stream().map(a -> a[0]+" – "+a[1]).toList()));
        ObservableList<String> el = FXCollections.observableArrayList(
                DAO.getEnrollmentList().stream().map(a -> a[0]+" – "+a[1]).toList());
        cbEnrollment.setItems(el);
        cbDelete.setItems(FXCollections.observableArrayList(el));
    }

    private void loadEnrollments() {
        ObservableList<Map<String,String>> list = FXCollections.observableArrayList();
        try (ResultSet rs = DAO.getAllEnrollments()) {
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                row.put("id",       rs.getString("ENROLLMENT_ID"));
                row.put("student",  rs.getString("STUDENT"));
                row.put("program",  rs.getString("PROGRAM"));
                row.put("date",     rs.getString("SIGNUP_DATE"));
                row.put("units",    rs.getString("UNITS_COMPLETED"));
                row.put("progress", rs.getString("PROGRESS_PCT"));
                list.add(row);
            }
        } catch (SQLException e) { System.err.println("[Enrollments] " + e.getMessage()); }
        tblEnrollments.setItems(list);
    }

    @FXML
    private void enroll() {
        if (cbStudent.getValue()==null || cbProgram.getValue()==null) {
            setStatus(lblEnrollStatus, "Select student and program.", false); return;
        }
        int sId = Integer.parseInt(cbStudent.getValue().split(" – ")[0]);
        int pId = Integer.parseInt(cbProgram.getValue().split(" – ")[0]);
        int eId = DAO.getNextId("ENROLLMENT","ENROLLMENT_ID");
        boolean ok = DAO.insertEnrollment(eId, sId, pId);
        setStatus(lblEnrollStatus, ok ? "Enrolled (ID: "+eId+")." : "Failed. Already enrolled?", ok);
        if (ok) { populateCombos(); loadEnrollments(); }
    }

    @FXML
    private void updateProgress() {
        try {
            if (cbEnrollment.getValue()==null || tfUnits.getText().isBlank() || tfPct.getText().isBlank()) {
                setStatus(lblUpdateStatus, "All fields required.", false); return;
            }
            int eId = Integer.parseInt(cbEnrollment.getValue().split(" – ")[0]);
            boolean ok = DAO.updateEnrollmentProgress(eId, Integer.parseInt(tfUnits.getText().trim()),
                                                           Integer.parseInt(tfPct.getText().trim()));
            setStatus(lblUpdateStatus, ok ? "Progress updated." : "Update failed.", ok);
            if (ok) loadEnrollments();
        } catch (NumberFormatException e) { setStatus(lblUpdateStatus, "Enter valid integers.", false); }
    }

    @FXML
    private void deleteEnrollment() {
        if (cbDelete.getValue()==null) { setStatus(lblDeleteStatus, "Select an enrollment.", false); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete this enrollment?", ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                int eId = Integer.parseInt(cbDelete.getValue().split(" – ")[0]);
                boolean ok = DAO.deleteEnrollment(eId);
                setStatus(lblDeleteStatus, ok ? "Enrollment deleted." : "Delete failed.", ok);
                if (ok) { populateCombos(); loadEnrollments(); }
            }
        });
    }

    private void setStatus(Label lbl, String msg, boolean success) {
        lbl.setText((success ? "✔  " : "✖  ") + msg);
        lbl.setStyle("-fx-text-fill:"+(success?"#10B981":"#EF4444")+";-fx-font-size:12px;");
    }
}

package controller;

import db.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.*;
import java.util.*;

public class DashboardController implements Initializable {

    @FXML private Label lblStudentCount, lblProgramCount, lblEnrollCount, lblCredCount, lblInstrCount;

    @FXML private TableView<Map<String,String>> tblEnrollments;
    @FXML private TableColumn<Map<String,String>,String> colEnStudent, colEnProgram, colEnDate, colEnProg;

    @FXML private TableView<Map<String,String>> tblCredentials;
    @FXML private TableColumn<Map<String,String>,String> colCrStudent, colCrProgram, colCrCode, colCrDate;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Stat counts
        lblStudentCount.setText(count("STUDENT",    "STUDENT_ID"));
        lblProgramCount.setText(count("PROGRAM",    "PROGRAM_ID"));
        lblEnrollCount .setText(count("ENROLLMENT", "ENROLLMENT_ID"));
        lblCredCount   .setText(count("CREDENTIAL", "CREDENTIAL_ID"));
        lblInstrCount  .setText(count("INSTRUCTOR", "INSTRUCTOR_ID"));

        // Enrollment table columns
        colEnStudent.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("student")));
        colEnProgram.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("program")));
        colEnDate   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("date")));
        colEnProg   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("progress")));

        // Credential table columns
        colCrStudent.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("student")));
        colCrProgram.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("program")));
        colCrCode   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("code")));
        colCrDate   .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("date")));

        loadEnrollments();
        loadCredentials();
    }

    private String count(String table, String col) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT("+col+") FROM "+table)) {
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) { System.err.println("[Dashboard] count: " + e.getMessage()); }
        return "–";
    }

    private void loadEnrollments() {
        String sql = "SELECT TOP 8 s.FULL_NAME AS student, p.TITLE AS program, "
                   + "CONVERT(VARCHAR,e.SIGNUP_DATE,23) AS date, "
                   + "CAST(e.PROGRESS_PCT AS VARCHAR) AS progress "
                   + "FROM ENROLLMENT e "
                   + "JOIN STUDENT s ON e.STUDENT_ID=s.STUDENT_ID "
                   + "JOIN PROGRAM p ON e.PROGRAM_ID=p.PROGRAM_ID "
                   + "ORDER BY e.SIGNUP_DATE DESC";
        tblEnrollments.setItems(query(sql, "student","program","date","progress"));
    }

    private void loadCredentials() {
        String sql = "SELECT TOP 6 s.FULL_NAME AS student, p.TITLE AS program, "
                   + "cr.VERIFICATION_CODE AS code, CONVERT(VARCHAR,cr.ISSUED_DATE,23) AS date "
                   + "FROM CREDENTIAL cr "
                   + "JOIN STUDENT s ON cr.STUDENT_ID=s.STUDENT_ID "
                   + "JOIN PROGRAM p ON cr.PROGRAM_ID=p.PROGRAM_ID "
                   + "ORDER BY cr.ISSUED_DATE DESC";
        tblCredentials.setItems(query(sql, "student","program","code","date"));
    }

    private ObservableList<Map<String,String>> query(String sql, String... keys) {
        ObservableList<Map<String,String>> list = FXCollections.observableArrayList();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                for (String k : keys) row.put(k, rs.getString(k) == null ? "" : rs.getString(k));
                list.add(row);
            }
        } catch (SQLException e) { System.err.println("[Dashboard] query: " + e.getMessage()); }
        return list;
    }
}

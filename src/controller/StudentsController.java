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

public class StudentsController implements Initializable {

    @FXML private TableView<Map<String,String>> tblStudents;
    @FXML private TableColumn<Map<String,String>,String> colId, colName, colEmail, colJoined;
    @FXML private TextField tfName, tfEmail, tfUpdId, tfUpdName, tfUpdEmail;
    @FXML private Label lblInsertStatus, lblUpdateStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId    .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("id")));
        colName  .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("name")));
        colEmail .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("email")));
        colJoined.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("joined")));
        loadStudents();
    }

    private void loadStudents() {
        ObservableList<Map<String,String>> list = FXCollections.observableArrayList();
        try (ResultSet rs = DAO.getAllStudents()) {
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                row.put("id",     rs.getString("STUDENT_ID"));
                row.put("name",   rs.getString("FULL_NAME"));
                row.put("email",  rs.getString("EMAIL"));
                row.put("joined", rs.getString("ACCOUNT_CREATED"));
                list.add(row);
            }
        } catch (SQLException e) { System.err.println("[Students] " + e.getMessage()); }
        tblStudents.setItems(list);
    }

    @FXML
    private void addStudent() {
        String name = tfName.getText().trim(), email = tfEmail.getText().trim();
        if (name.isEmpty() || email.isEmpty()) { setStatus(lblInsertStatus, "Name and email required.", false); return; }
        int nextId = DAO.getNextId("STUDENT", "STUDENT_ID");
        boolean ok = DAO.insertStudent(nextId, name, email);
        setStatus(lblInsertStatus, ok ? "Student added (ID: "+nextId+")." : "Failed. Email may already exist.", ok);
        if (ok) { tfName.clear(); tfEmail.clear(); loadStudents(); }
    }

    @FXML
    private void updateStudent() {
        try {
            int id = Integer.parseInt(tfUpdId.getText().trim());
            String name = tfUpdName.getText().trim(), email = tfUpdEmail.getText().trim();
            if (name.isEmpty() || email.isEmpty()) { setStatus(lblUpdateStatus, "All fields required.", false); return; }
            boolean ok = DAO.updateStudent(id, name, email);
            setStatus(lblUpdateStatus, ok ? "Updated successfully." : "Update failed. Check the ID.", ok);
            if (ok) loadStudents();
        } catch (NumberFormatException e) { setStatus(lblUpdateStatus, "Enter a valid numeric ID.", false); }
    }

    private void setStatus(Label lbl, String msg, boolean success) {
        lbl.setText((success ? "✔  " : "✖  ") + msg);
        lbl.setStyle("-fx-text-fill:" + (success ? "#10B981" : "#EF4444") + ";-fx-font-size:12px;");
    }
}

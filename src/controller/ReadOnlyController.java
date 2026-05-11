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

public class ReadOnlyController implements Initializable {

    @FXML private TableView<Map<String,String>> tblData;
    @FXML private TableColumn<Map<String,String>,String> col1, col2, col3;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        col1.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("c1")));
        col2.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("c2")));
        col3.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getOrDefault("c3", "")));

        String path = url.toString();
        if      (path.contains("instructors")) loadInstructors();
        else if (path.contains("categories"))  loadCategories();
        else if (path.contains("units"))       loadUnits();
    }

    private void loadInstructors() {
        tblData.setItems(query(
            "SELECT INSTRUCTOR_ID, FULL_NAME, EMAIL FROM INSTRUCTOR ORDER BY INSTRUCTOR_ID",
            "INSTRUCTOR_ID","FULL_NAME","EMAIL"));
    }

    private void loadCategories() {
        tblData.setItems(query(
            "SELECT CATEGORY_ID, CATEGORY_NAME, '' AS X FROM CATEGORY ORDER BY CATEGORY_ID",
            "CATEGORY_ID","CATEGORY_NAME","X"));
    }

    private void loadUnits() {
        tblData.setItems(query(
            "SELECT CAST(lu.UNIT_ID AS VARCHAR) AS ID, p.TITLE, CAST(lu.SEQUENCE_ORDER AS VARCHAR) AS ORD "
          + "FROM LEARNING_UNIT lu JOIN PROGRAM p ON lu.PROGRAM_ID=p.PROGRAM_ID "
          + "ORDER BY lu.PROGRAM_ID, lu.SEQUENCE_ORDER",
            "ID","TITLE","ORD"));
    }

    private ObservableList<Map<String,String>> query(String sql, String k1, String k2, String k3) {
        ObservableList<Map<String,String>> list = FXCollections.observableArrayList();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                row.put("c1", rs.getString(k1) == null ? "" : rs.getString(k1));
                row.put("c2", rs.getString(k2) == null ? "" : rs.getString(k2));
                row.put("c3", rs.getString(k3) == null ? "" : rs.getString(k3));
                list.add(row);
            }
        } catch (SQLException e) { System.err.println("[ReadOnly] " + e.getMessage()); }
        return list;
    }
}

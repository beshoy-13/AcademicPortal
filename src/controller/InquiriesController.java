package controller;

import db.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.beans.property.SimpleStringProperty;

import java.net.URL;
import java.sql.*;
import java.util.*;

public class InquiriesController implements Initializable {

    @FXML private TableView<Map<String,String>> tblQ1, tblQ2, tblQ3, tblQ4, tblQ5, tblQ6;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Tables are hidden until their button is clicked — nothing to do here
    }

    @FXML private void runQ1() { runQuery(tblQ1, DAO::getMostPopularProgram); }
    @FXML private void runQ2() { runQuery(tblQ2, DAO::getProgramsNoSignupsLastMonth); }
    @FXML private void runQ3() { runQuery(tblQ3, DAO::getTopInstructorLastMonth); }
    @FXML private void runQ4() { runQuery(tblQ4, DAO::getStudentsNoProgressLastMonth); }
    @FXML private void runQ5() { runQuery(tblQ5, DAO::getActiveProgramsByCategory); }
    @FXML private void runQ6() { runQuery(tblQ6, DAO::getStudentCredentialCounts); }

    @FunctionalInterface
    interface ResultSetSupplier { ResultSet get() throws SQLException; }

    @SuppressWarnings("unchecked")
    private void runQuery(TableView<Map<String,String>> table, ResultSetSupplier supplier) {
        try {
            ResultSet rs = supplier.get();
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            // Build columns dynamically from the ResultSet metadata
            table.getColumns().clear();
            List<String> keys = new ArrayList<>();
            for (int i = 1; i <= colCount; i++) {
                String key = "c" + i;
                keys.add(key);
                TableColumn<Map<String,String>, String> col = new TableColumn<>(meta.getColumnLabel(i));
                col.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getOrDefault(key, "")));
                table.getColumns().add(col);
            }

            // Fill rows
            ObservableList<Map<String,String>> data = FXCollections.observableArrayList();
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                for (int i = 1; i <= colCount; i++)
                    row.put("c" + i, rs.getString(i) == null ? "" : rs.getString(i));
                data.add(row);
            }

            table.setItems(data);
            table.setVisible(true);

            if (data.isEmpty()) {
                table.setPlaceholder(new Label("No results found for this query."));
            }

        } catch (SQLException e) {
            table.setVisible(true);
            table.setPlaceholder(new Label("Query failed: " + e.getMessage()));
            System.err.println("[Inquiries] " + e.getMessage());
        }
    }
}

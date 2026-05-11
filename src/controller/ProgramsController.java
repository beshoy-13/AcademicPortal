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

public class ProgramsController implements Initializable {

    @FXML private TableView<Map<String,String>> tblPrograms;
    @FXML private TableColumn<Map<String,String>,String> colId, colTitle, colDiff,
                                                          colFee, colStatus, colCategory, colInstructor;
    @FXML private TextField tfTitle, tfFee;
    @FXML private ComboBox<String> cbDifficulty, cbCategory, cbInstructor, cbProgram, cbStatus;
    @FXML private Label lblInsertStatus, lblUpdateStatus;

    private final List<String[]> categories  = new ArrayList<>();
    private final List<String[]> instructors = new ArrayList<>();
    private final List<String[]> programs    = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId        .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("id")));
        colTitle     .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("title")));
        colDiff      .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("diff")));
        colFee       .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("fee")));
        colStatus    .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("status")));
        colCategory  .setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("category")));
        colInstructor.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().get("instructor")));
        populateCombos();
        loadPrograms();
    }

    private void populateCombos() {
        cbDifficulty.setItems(FXCollections.observableArrayList("Beginner","Intermediate","Advanced"));

        categories.clear(); categories.addAll(DAO.getCategoryList());
        cbCategory.setItems(FXCollections.observableArrayList(
                categories.stream().map(a -> a[0]+" – "+a[1]).toList()));

        instructors.clear(); instructors.addAll(DAO.getInstructorList());
        cbInstructor.setItems(FXCollections.observableArrayList(
                instructors.stream().map(a -> a[0]+" – "+a[1]).toList()));

        programs.clear(); programs.addAll(DAO.getProgramList());
        cbProgram.setItems(FXCollections.observableArrayList(
                programs.stream().map(a -> a[0]+" – "+a[1]).toList()));

        cbStatus.setItems(FXCollections.observableArrayList("Active","Inactive"));
    }

    private void loadPrograms() {
        ObservableList<Map<String,String>> list = FXCollections.observableArrayList();
        try (ResultSet rs = DAO.getAllPrograms()) {
            while (rs.next()) {
                Map<String,String> row = new HashMap<>();
                row.put("id",         rs.getString("PROGRAM_ID"));
                row.put("title",      rs.getString("TITLE"));
                row.put("diff",       rs.getString("DIFFICYLTY_LEVEL"));
                row.put("fee",        rs.getString("REGISTRATION_FEE"));
                row.put("status",     rs.getString("STATUS"));
                row.put("category",   rs.getString("CATEGORY_NAME"));
                row.put("instructor", rs.getString("INSTRUCTOR"));
                list.add(row);
            }
        } catch (SQLException e) { System.err.println("[Programs] load: " + e.getMessage()); }
        tblPrograms.setItems(list);
    }

    @FXML
    private void addProgram() {
        if (tfTitle.getText().isBlank() || cbDifficulty.getValue()==null || tfFee.getText().isBlank()
                || cbCategory.getValue()==null || cbInstructor.getValue()==null) {
            setStatus(lblInsertStatus, "All fields are required.", false); return;
        }
        try {
            int catId  = Integer.parseInt(cbCategory.getValue().split(" – ")[0]);
            int instId = Integer.parseInt(cbInstructor.getValue().split(" – ")[0]);
            double fee = Double.parseDouble(tfFee.getText().trim());
            int nextId = DAO.getNextId("PROGRAM","PROGRAM_ID");
            boolean ok = DAO.insertProgram(nextId, tfTitle.getText().trim(), cbDifficulty.getValue(), fee, catId, instId);
            setStatus(lblInsertStatus, ok ? "Program added (ID: "+nextId+")." : "Insert failed.", ok);
            if (ok) { tfTitle.clear(); tfFee.clear(); populateCombos(); loadPrograms(); }
        } catch (NumberFormatException e) { setStatus(lblInsertStatus, "Invalid fee value.", false); }
    }

    @FXML
    private void updateStatus() {
        if (cbProgram.getValue()==null || cbStatus.getValue()==null) {
            setStatus(lblUpdateStatus, "Select program and status.", false); return;
        }
        int progId = Integer.parseInt(cbProgram.getValue().split(" – ")[0]);
        boolean ok = DAO.updateProgramStatus(progId, cbStatus.getValue());
        setStatus(lblUpdateStatus, ok ? "Status updated." : "Update failed.", ok);
        if (ok) { populateCombos(); loadPrograms(); }
    }

    private void setStatus(Label lbl, String msg, boolean success) {
        lbl.setText((success ? "✔  " : "✖  ") + msg);
        lbl.setStyle("-fx-text-fill:"+(success?"#10B981":"#EF4444")+";-fx-font-size:12px;");
    }
}

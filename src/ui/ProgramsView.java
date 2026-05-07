package ui;

import db.DAO;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProgramsView extends VBox {

    public ProgramsView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Programs", "Manage learning programs"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(18);
        body.setPadding(new Insets(0, 28, 28, 28));

        // Table
        VBox tableCard = UIHelper.card("All Programs");
        refreshTable(tableCard);
        body.getChildren().add(tableCard);

        // INSERT
        VBox insertCard = UIHelper.card("Add New Program");
        TextField tfTitle = new TextField(); tfTitle.setPromptText("Program Title");
        ComboBox<String> cbDiff = new ComboBox<>();
        cbDiff.getItems().addAll("Beginner", "Intermediate", "Advanced");
        cbDiff.setPromptText("Difficulty");
        cbDiff.setMaxWidth(Double.MAX_VALUE);
        TextField tfFee = new TextField(); tfFee.setPromptText("Registration Fee (e.g. 199.99)");

        ComboBox<String> cbCat = buildCombo(DAO.getCategoryList());
        cbCat.setPromptText("Select Category");
        cbCat.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cbInst = buildCombo(DAO.getInstructorList());
        cbInst.setPromptText("Select Instructor");
        cbInst.setMaxWidth(Double.MAX_VALUE);

        Label insStatus = new Label();
        Button btnAdd = UIHelper.primaryBtn("Add Program");
        btnAdd.setOnAction(e -> {
            try {
                if (tfTitle.getText().isBlank() || cbDiff.getValue()==null || tfFee.getText().isBlank()
                    || cbCat.getValue()==null || cbInst.getValue()==null) {
                    insStatus.setText(" All fields are required."); insStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return;
                }
                int nextId   = DAO.getNextId("PROGRAM","PROGRAM_ID");
                int catId    = Integer.parseInt(cbCat.getValue().split(" – ")[0]);
                int instId   = Integer.parseInt(cbInst.getValue().split(" – ")[0]);
                double fee   = Double.parseDouble(tfFee.getText().trim());
                boolean ok   = DAO.insertProgram(nextId, tfTitle.getText().trim(), cbDiff.getValue(), fee, catId, instId);
                insStatus.setText(ok ? " Program added (ID: "+nextId+")." : " Insert failed.");
                insStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
                if (ok) { tfTitle.clear(); tfFee.clear(); refreshTable(tableCard); }
            } catch (NumberFormatException ex) {
                insStatus.setText(" Invalid fee value."); insStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";");
            }
        });
        insertCard.getChildren().addAll(
            UIHelper.formRow("Title:", tfTitle),
            UIHelper.formRow("Difficulty:", cbDiff),
            UIHelper.formRow("Fee ($):", tfFee),
            UIHelper.formRow("Category:", cbCat),
            UIHelper.formRow("Instructor:", cbInst),
            btnAdd, insStatus
        );

        // UPDATE STATUS
        VBox updateCard = UIHelper.card("Toggle Program Status");
        ComboBox<String> cbProg = buildCombo(DAO.getProgramList());
        cbProg.setPromptText("Select Program"); cbProg.setMaxWidth(Double.MAX_VALUE);
        ComboBox<String> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll("Active", "Inactive");
        cbStatus.setPromptText("New Status"); cbStatus.setMaxWidth(Double.MAX_VALUE);
        Label updStatus = new Label();
        Button btnUpd = UIHelper.secondaryBtn("Update Status");
        btnUpd.setOnAction(e -> {
            if (cbProg.getValue()==null || cbStatus.getValue()==null) {
                updStatus.setText(" Select program and status."); updStatus.setStyle("-fx-text-fill:"+MainApp.C_DANGER+";"); return;
            }
            int progId = Integer.parseInt(cbProg.getValue().split(" – ")[0]);
            boolean ok = DAO.updateProgramStatus(progId, cbStatus.getValue());
            updStatus.setText(ok ? " Status updated." : " Update failed.");
            updStatus.setStyle("-fx-text-fill:"+(ok?MainApp.C_ACCENT2:MainApp.C_DANGER)+";");
            if (ok) refreshTable(tableCard);
        });
        updateCard.getChildren().addAll(
            UIHelper.formRow("Program:", cbProg),
            UIHelper.formRow("Status:", cbStatus),
            btnUpd, updStatus
        );

        HBox ops = new HBox(18);
        HBox.setHgrow(insertCard, Priority.ALWAYS);
        HBox.setHgrow(updateCard, Priority.ALWAYS);
        ops.getChildren().addAll(insertCard, updateCard);
        body.getChildren().add(ops);

        scroll.setContent(body);
        getChildren().add(scroll);
    }

    private void refreshTable(VBox card) {
        card.getChildren().removeIf(n -> n instanceof TableView);
        try {
            ResultSet rs = DAO.getAllPrograms();
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(290);
            card.getChildren().add(tv);
        } catch (SQLException e) { card.getChildren().add(UIHelper.errorLabel(e.getMessage())); }
    }

    private ComboBox<String> buildCombo(List<String[]> list) {
        ComboBox<String> cb = new ComboBox<>();
        for (String[] item : list) cb.getItems().add(item[0] + " – " + item[1]);
        return cb;
    }
}

package ui;

import db.DAO;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;

public class LearningUnitsView extends VBox {

    public LearningUnitsView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Learning Units", "Sequential units within each program"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(18);
        body.setPadding(new Insets(0, 28, 28, 28));

        VBox tableCard = UIHelper.card("All Learning Units");
        try {
            ResultSet rs = DAO.getAllLearningUnits();
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(450);
            tableCard.getChildren().add(tv);
        } catch (SQLException e) {
            tableCard.getChildren().add(UIHelper.errorLabel(e.getMessage()));
        }
        body.getChildren().add(tableCard);
        scroll.setContent(body);
        getChildren().add(scroll);
    }
}

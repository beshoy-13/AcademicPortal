package ui;

import db.DAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The 6 Inquiry queries from the project specification.
 * Each runs a JOIN query and displays results in a table.
 */
public class InquiriesView extends VBox {

    public InquiriesView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Analytics & Inquiries",
                "All 6 project-specified analytical queries using JOINs"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(20);
        body.setPadding(new Insets(0, 28, 28, 28));

        // Row 1
        HBox row1 = new HBox(18);
        row1.getChildren().addAll(
            inquiryCard("1", " Most Popular Program",
                "Which program title had the maximum number of signups?",
                () -> DAO.getMostPopularProgram()),
            inquiryCard("2", " Programs with No Signups Last Month",
                "Which programs had zero student signups in the past month?",
                () -> DAO.getProgramsNoSignupsLastMonth())
        );

        // Row 2
        HBox row2 = new HBox(18);
        row2.getChildren().addAll(
            inquiryCard("3", "⭐  Top Instructor Last Month",
                "Whose programs generated the most signups last month?",
                () -> DAO.getTopInstructorLastMonth()),
            inquiryCard("4", " Students with No Progress Last Month",
                "Students who signed up last month but completed 0 units.",
                () -> DAO.getStudentsNoProgressLastMonth())
        );

        // Row 3
        HBox row3 = new HBox(18);
        row3.getChildren().addAll(
            inquiryCard("5", " Active Programs by Category",
                "Active learning programs available under each academic category.",
                () -> DAO.getActiveProgramsByCategory()),
            inquiryCard("6", " Student Credential Counts",
                "Each student's email and the total count of credentials they earned.",
                () -> DAO.getStudentCredentialCounts())
        );

        body.getChildren().addAll(row1, row2, row3);
        scroll.setContent(body);
        getChildren().add(scroll);
    }

    private VBox inquiryCard(String number, String title, String description,
                              ResultSetSupplier supplier) {
        VBox card = UIHelper.card(null);
        card.setSpacing(10);
        HBox.setHgrow(card, Priority.ALWAYS);

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label numLbl = new Label(number);
        numLbl.setStyle(
            "-fx-background-color: " + MainApp.C_ACCENT + "; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 50; " +
            "-fx-min-width: 28; -fx-min-height: 28; -fx-alignment: center;"
        );
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + MainApp.C_TEXT + ";");
        titleLbl.setWrapText(true);
        header.getChildren().addAll(numLbl, titleLbl);

        Label desc = new Label(description);
        desc.setStyle("-fx-font-size: 11px; -fx-text-fill: " + MainApp.C_MUTED + ";");
        desc.setWrapText(true);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + MainApp.C_BORDER + ";");

        // Result area
        VBox resultArea = new VBox(6);
        Label placeholder = new Label("Click 'Run Query' to see results.");
        placeholder.setStyle("-fx-text-fill: " + MainApp.C_MUTED + "; -fx-font-style: italic;");
        resultArea.getChildren().add(placeholder);

        Button runBtn = UIHelper.primaryBtn("▶  Run Query");
        runBtn.setOnAction(e -> {
            resultArea.getChildren().clear();
            try {
                ResultSet rs = supplier.get();
                TableView<?> tv = UIHelper.buildDynamicTable(rs);
                tv.setPrefHeight(200);
                resultArea.getChildren().add(tv);
            } catch (SQLException ex) {
                resultArea.getChildren().add(UIHelper.errorLabel("Query failed: " + ex.getMessage()));
            }
        });

        card.getChildren().addAll(header, desc, sep, runBtn, resultArea);
        return card;
    }

    @FunctionalInterface
    interface ResultSetSupplier {
        ResultSet get() throws SQLException;
    }
}

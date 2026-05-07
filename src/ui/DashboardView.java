package ui;

import db.DBConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.*;

public class DashboardView extends VBox {

    public DashboardView() {
        setSpacing(0);
        setStyle("-fx-background-color: " + MainApp.C_BG + ";");
        getChildren().add(UIHelper.pageHeader("Dashboard", "Live overview of the Academic Portal"));
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox body = new VBox(20);
        body.setPadding(new Insets(0, 28, 28, 28));

        // ── Stat cards row ────────────────────────────────────────────────
        HBox stats = new HBox(16);
        stats.getChildren().addAll(
            UIHelper.statCard("S", count("STUDENT", "STUDENT_ID"),      "Total Students",     MainApp.C_ACCENT),
            UIHelper.statCard("P", count("PROGRAM", "PROGRAM_ID"),         "Total Programs",     "#7C3AED"),
            UIHelper.statCard("E", count("ENROLLMENT", "ENROLLMENT_ID"),   "Total Enrollments",  MainApp.C_ACCENT2),
            UIHelper.statCard("C", count("CREDENTIAL", "CREDENTIAL_ID"),   "Credentials Issued", "#F59E0B"),
            UIHelper.statCard("I", count("INSTRUCTOR", "INSTRUCTOR_ID"), "Instructors",        "#EC4899")
        );

        // ── Recent enrollments ────────────────────────────────────────────
        VBox recentCard = UIHelper.card("Recent Enrollments");
        try {
            String sql = "SELECT TOP 8 s.FULL_NAME AS Student, p.TITLE AS Program, "
                       + "e.SIGNUP_DATE, e.PROGRESS_PCT AS [Progress %] "
                       + "FROM ENROLLMENT e "
                       + "JOIN STUDENT s ON e.STUDENT_ID=s.STUDENT_ID "
                       + "JOIN PROGRAM p ON e.PROGRAM_ID=p.PROGRAM_ID "
                       + "ORDER BY e.SIGNUP_DATE DESC";
            ResultSet rs = DBConnection.getConnection()
                    .createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)
                    .executeQuery(sql);
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(240);
            recentCard.getChildren().add(tv);
        } catch (SQLException e) {
            recentCard.getChildren().add(UIHelper.errorLabel("Could not load enrollments: " + e.getMessage()));
        }

        // ── Recent credentials ────────────────────────────────────────────
        VBox credCard = UIHelper.card("Recently Issued Credentials");
        try {
            String sql = "SELECT TOP 6 s.FULL_NAME AS Student, p.TITLE AS Program, "
                       + "cr.VERIFICATION_CODE AS [Code], cr.ISSUED_DATE AS [Date] "
                       + "FROM CREDENTIAL cr "
                       + "JOIN STUDENT s ON cr.STUDENT_ID=s.STUDENT_ID "
                       + "JOIN PROGRAM p ON cr.PROGRAM_ID=p.PROGRAM_ID "
                       + "ORDER BY cr.ISSUED_DATE DESC";
            ResultSet rs = DBConnection.getConnection()
                    .createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)
                    .executeQuery(sql);
            TableView<?> tv = UIHelper.buildDynamicTable(rs);
            tv.setPrefHeight(200);
            credCard.getChildren().add(tv);
        } catch (SQLException e) {
            credCard.getChildren().add(UIHelper.errorLabel("Could not load credentials: " + e.getMessage()));
        }

        body.getChildren().addAll(stats, recentCard, credCard);
        scroll.setContent(body);
        getChildren().add(scroll);
    }

    private String count(String table, String col) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(" + col + ") FROM " + table)) {
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (SQLException e) { /* ignore */ }
        return "–";
    }
}

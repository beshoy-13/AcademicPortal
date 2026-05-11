package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controls the main shell (sidebar + content area).
 * Each sidebar button swaps the center StackPane with a different FXML pane.
 * This is the standard Scene Builder pattern — the sidebar never reloads,
 * only the center content changes.
 */
public class MainController implements Initializable {

    @FXML private StackPane contentArea;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Load Dashboard as the default view on startup
        loadPane("dashboard.fxml");
    }

    // ── Sidebar button handlers ───────────────────────────────────────────────

    @FXML private void showDashboard()   { loadPane("dashboard.fxml");   }
    @FXML private void showStudents()    { loadPane("students.fxml");     }
    @FXML private void showPrograms()    { loadPane("programs.fxml");     }
    @FXML private void showEnrollments() { loadPane("enrollments.fxml");  }
    @FXML private void showCredentials() { loadPane("credentials.fxml");  }
    @FXML private void showInstructors() { loadPane("instructors.fxml");  }
    @FXML private void showCategories()  { loadPane("categories.fxml");   }
    @FXML private void showUnits()       { loadPane("units.fxml");        }
    @FXML private void showInquiries()   { loadPane("inquiries.fxml");    }

    // ── Internal loader ───────────────────────────────────────────────────────

    /**
     * Loads an FXML file from resources/fxml/ and places it in the center content area.
     * This is the core of the Scene Builder approach — each screen is its own FXML file.
     */
    private void loadPane(String fxmlFile) {
        try {
            URL resource = getClass().getClassLoader().getResource("fxml/" + fxmlFile);
            if (resource == null) {
                System.err.println("[Nav] FXML not found: " + fxmlFile);
                return;
            }
            Node pane = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(pane);
        } catch (IOException e) {
            System.err.println("[Nav] Failed to load " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}

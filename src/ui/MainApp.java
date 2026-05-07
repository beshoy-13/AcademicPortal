package ui;

import db.DBConnection;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    // ── Palette ──────────────────────────────────────────────────────────────
    static final String C_BG        = "#F8F9FC";
    static final String C_SIDEBAR   = "#FFFFFF";
    static final String C_ACCENT    = "#2563EB";   // blue
    static final String C_ACCENT2   = "#10B981";   // green
    static final String C_DANGER    = "#EF4444";
    static final String C_TEXT      = "#111827";
    static final String C_MUTED     = "#6B7280";
    static final String C_BORDER    = "#E5E7EB";
    static final String C_HOVER     = "#EFF6FF";
    static final String C_HEADER_BG = "#2563EB";

    // Shared CSS injected into every scene
    static final String GLOBAL_CSS =
        ".table-view { -fx-background-color: white; -fx-border-color: " + C_BORDER + "; -fx-border-radius: 8; }" +
        ".table-view .column-header-background { -fx-background-color: " + C_HEADER_BG + "; }" +
        ".table-view .column-header { -fx-background-color: transparent; }" +
        ".table-view .column-header .label { -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; }" +
        ".table-view .table-row-cell:selected { -fx-background-color: " + C_HOVER + "; }" +
        ".table-view .table-row-cell:hover { -fx-background-color: #F0F9FF; }" +
        ".scroll-bar:vertical .thumb { -fx-background-color: " + C_BORDER + "; -fx-background-radius: 4; }" +
        ".text-field, .combo-box { -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + C_BORDER + "; -fx-border-width: 1; -fx-padding: 6 10; }" +
        ".text-field:focused, .combo-box:focused { -fx-border-color: " + C_ACCENT + "; }" +
        ".label { -fx-font-family: 'Segoe UI'; }" +
        ".tab-pane .tab { -fx-background-color: transparent; }" +
        ".tab-pane .tab:selected { -fx-background-color: " + C_ACCENT + "; }" +
        ".tab-pane .tab:selected .tab-label { -fx-text-fill: white; }";

    private Stage primaryStage;
    private BorderPane root;
    private VBox sidebar;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Academic Course & Certification Portal  |  IS211/SIS211");

        root = new BorderPane();
        root.setStyle("-fx-background-color: " + C_BG + ";");

        buildSidebar();
        buildTopBar();

        root.setLeft(sidebar);

        // Default view
        showView(new DashboardView());

        Scene scene = new Scene(root, 1200, 750);
        scene.getStylesheets().add("data:text/css," + GLOBAL_CSS.replace(" ", "%20"));
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        stage.setOnCloseRequest(e -> {
            DBConnection.closeConnection();
            Platform.exit();
        });
    }

    // ─── Top bar ─────────────────────────────────────────────────────────────
    private void buildTopBar() {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(0, 24, 0, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setMinHeight(56);
        topBar.setStyle("-fx-background-color: " + C_ACCENT + ";");

        Text logo = new Text(" Academic Portal");
        logo.setFill(Color.WHITE);
        logo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Text subtitle = new Text("IS211 / SIS211  •  Academic Course & Certification Portal");
        subtitle.setFill(Color.web("#BFDBFE"));
        subtitle.setFont(Font.font("Segoe UI", 12));

        topBar.getChildren().addAll(logo, spacer, subtitle);
        root.setTop(topBar);
    }

    // ─── Sidebar ─────────────────────────────────────────────────────────────
    private void buildSidebar() {
        sidebar = new VBox(4);
        sidebar.setPadding(new Insets(16, 12, 16, 12));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: " + C_SIDEBAR + "; -fx-border-color: " + C_BORDER + "; -fx-border-width: 0 1 0 0;");

        addSection("OVERVIEW");
        addNavBtn("Dashboard",           () -> showView(new DashboardView()));

        addSection("MANAGE");
        addNavBtn("Students",       () -> showView(new StudentsView()));
        addNavBtn("Programs",        () -> showView(new ProgramsView()));
        addNavBtn("Enrollments",     () -> showView(new EnrollmentsView()));
        addNavBtn("Credentials",     () -> showView(new CredentialsView()));
        addNavBtn("Instructors",    () -> showView(new InstructorsView()));
        addNavBtn("Categories",      () -> showView(new CategoriesView()));
        addNavBtn("Learning Units",  () -> showView(new LearningUnitsView()));

        addSection("ANALYTICS");
        addNavBtn("Inquiries",       () -> showView(new InquiriesView()));
    }

    private void addSection(String label) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: " + C_MUTED + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        lbl.setPadding(new Insets(12, 0, 4, 6));
        sidebar.getChildren().add(lbl);
    }

    private void addNavBtn(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(9, 14, 9, 14));
        btn.setStyle(
            "-fx-background-color: transparent; -fx-background-radius: 7; " +
            "-fx-text-fill: " + C_TEXT + "; -fx-font-size: 13px; -fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + C_HOVER + "; -fx-background-radius: 7; " +
            "-fx-text-fill: " + C_ACCENT + "; -fx-font-size: 13px; -fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: transparent; -fx-background-radius: 7; " +
            "-fx-text-fill: " + C_TEXT + "; -fx-font-size: 13px; -fx-cursor: hand;"
        ));
        btn.setOnAction(e -> action.run());
        sidebar.getChildren().add(btn);
    }

    void showView(Region view) {
        root.setCenter(view);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

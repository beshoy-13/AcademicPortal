@echo off
REM ============================================================
REM  Academic Portal - Build & Run Script (Windows)
REM  IS211 / SIS211 - Project Phase 2 & 3
REM ============================================================

SET JAVAFX_LIB=C:\javafx-sdk\lib
SET JDBC_JAR=lib\mssql-jdbc-13.4.0.jre11.jar
SET SRC_DIR=src
SET OUT_DIR=out

REM Create output directory
if not exist %OUT_DIR% mkdir %OUT_DIR%

echo [1/2] Compiling Java sources...
javac --module-path "%JAVAFX_LIB%" ^
      --add-modules javafx.controls,javafx.fxml ^
      -cp "%JDBC_JAR%" ^
      -d %OUT_DIR% ^
      %SRC_DIR%\db\DBConnection.java ^
      %SRC_DIR%\db\DAO.java ^
      %SRC_DIR%\ui\UIHelper.java ^
      %SRC_DIR%\ui\MainApp.java ^
      %SRC_DIR%\ui\DashboardView.java ^
      %SRC_DIR%\ui\StudentsView.java ^
      %SRC_DIR%\ui\ProgramsView.java ^
      %SRC_DIR%\ui\EnrollmentsView.java ^
      %SRC_DIR%\ui\CredentialsView.java ^
      %SRC_DIR%\ui\InstructorsView.java ^
      %SRC_DIR%\ui\CategoriesView.java ^
      %SRC_DIR%\ui\LearningUnitsView.java ^
      %SRC_DIR%\ui\InquiriesView.java

IF ERRORLEVEL 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo [2/2] Running application...
java --module-path "%JAVAFX_LIB%" ^
     --add-modules javafx.controls,javafx.fxml ^
     -cp "%OUT_DIR%;%JDBC_JAR%" ^
     ui.MainApp

pause

@echo off
REM ============================================================
REM  Academic Course & Certification Portal
REM  IS211 / SIS211 — Build & Run Script (Windows)
REM ============================================================

SET JAVAFX_LIB=C:\javafx-sdk\lib
SET JDBC_JAR=lib\mssql-jdbc-13.4.0.jre11.jar
SET OUT_DIR=out

IF NOT EXIST %OUT_DIR% mkdir %OUT_DIR%

REM Copy FXML files into out/ so FXMLLoader can find them on the classpath
xcopy /E /Y /Q resources\fxml %OUT_DIR%\fxml\ > nul

echo [1/2] Compiling...
javac ^
    --module-path "%JAVAFX_LIB%" ^
    --add-modules javafx.controls,javafx.fxml ^
    -cp "%JDBC_JAR%" ^
    -d %OUT_DIR% ^
    src\db\DBConnection.java ^
    src\db\DAO.java ^
    src\ui\MainApp.java ^
    src\controller\MainController.java ^
    src\controller\DashboardController.java ^
    src\controller\StudentsController.java ^
    src\controller\ProgramsController.java ^
    src\controller\EnrollmentsController.java ^
    src\controller\CredentialsController.java ^
    src\controller\ReadOnlyController.java ^
    src\controller\InquiriesController.java

IF ERRORLEVEL 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo [2/2] Launching...
java ^
    --module-path "%JAVAFX_LIB%" ^
    --add-modules javafx.controls,javafx.fxml ^
    -cp "%OUT_DIR%;%JDBC_JAR%" ^
    ui.MainApp

pause

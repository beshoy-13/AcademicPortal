#!/bin/bash

JAVAFX_LIB="$HOME/javafx-sdk/javafx-sdk-17.0.19/lib"
JDBC_JAR="lib/mssql-jdbc-13.4.0.jre11.jar"
SRC_DIR="src"
OUT_DIR="out"

mkdir -p $OUT_DIR

echo "[1/2] Compiling..."
javac --module-path "$JAVAFX_LIB" \
      --add-modules javafx.controls,javafx.fxml \
      -cp "$JDBC_JAR" \
      -d $OUT_DIR \
      $SRC_DIR/db/DBConnection.java \
      $SRC_DIR/db/DAO.java \
      $SRC_DIR/ui/UIHelper.java \
      $SRC_DIR/ui/MainApp.java \
      $SRC_DIR/ui/DashboardView.java \
      $SRC_DIR/ui/StudentsView.java \
      $SRC_DIR/ui/ProgramsView.java \
      $SRC_DIR/ui/EnrollmentsView.java \
      $SRC_DIR/ui/CredentialsView.java \
      $SRC_DIR/ui/InstructorsView.java \
      $SRC_DIR/ui/CategoriesView.java \
      $SRC_DIR/ui/LearningUnitsView.java \
      $SRC_DIR/ui/InquiriesView.java

if [ $? -ne 0 ]; then echo "Compilation failed."; exit 1; fi

echo "[2/2] Running..."
java --module-path "$JAVAFX_LIB" \
     --add-modules javafx.controls,javafx.fxml \
     -cp "$OUT_DIR:$JDBC_JAR" \
     ui.MainApp

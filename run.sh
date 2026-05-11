#!/bin/bash

# ============================================================
#  Academic Course & Certification Portal
#  IS211 / SIS211 — Build & Run Script (Linux)
#  JavaFX + FXML + MSSQL JDBC
# ============================================================

JAVAFX_LIB="$HOME/javafx-sdk/javafx-sdk-17.0.19/lib"
JDBC_JAR="lib/mssql-jdbc-13.4.0.jre11.jar"
SRC_DIR="src"
RES_DIR="resources"
OUT_DIR="out"

# ── 1. Sanity checks ─────────────────────────────────────────
if [ ! -d "$JAVAFX_LIB" ]; then
    echo "[ERROR] JavaFX not found at: $JAVAFX_LIB"
    echo "        Update JAVAFX_LIB in run.sh to your actual JavaFX path."
    exit 1
fi

if [ ! -f "$JDBC_JAR" ]; then
    echo "[ERROR] JDBC driver not found: $JDBC_JAR"
    echo "        Make sure lib/mssql-jdbc-13.4.0.jre11.jar exists."
    exit 1
fi

# ── 2. Create output directory ───────────────────────────────
mkdir -p "$OUT_DIR"

# ── 3. Copy FXML resources into out/ so they're on the classpath ──
#       FXMLLoader looks for fxml/*.fxml relative to the classpath root
cp -r "$RES_DIR/fxml" "$OUT_DIR/"

# ── 4. Collect all .java source files ────────────────────────
SOURCES=$(find "$SRC_DIR" -name "*.java")

# ── 5. Compile ───────────────────────────────────────────────
echo "[1/2] Compiling..."
javac \
    --module-path "$JAVAFX_LIB" \
    --add-modules javafx.controls,javafx.fxml \
    -cp "$JDBC_JAR" \
    -d "$OUT_DIR" \
    $SOURCES

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Compilation failed. Fix the errors above and try again."
    exit 1
fi

echo "       Done."

# ── 6. Run ───────────────────────────────────────────────────
echo "[2/2] Launching Academic Portal..."
java \
    --module-path "$JAVAFX_LIB" \
    --add-modules javafx.controls,javafx.fxml \
    -cp "$OUT_DIR:$JDBC_JAR" \
    ui.MainApp

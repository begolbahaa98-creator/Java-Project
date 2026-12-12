#!/bin/bash
# Library Management System - Compile and Run Script
# Compiles with Java 8 compatibility and runs the GUI application

echo "========================================"
echo "Library Management System - OOP Demo"
echo "========================================"
echo ""

echo "[1/3] Cleaning old class files..."
rm -f *.class
echo "Done."
echo ""

echo "[2/3] Compiling Java sources (Java 8 compatible)..."
javac -source 1.8 -target 1.8 *.java
if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "COMPILATION FAILED!"
    echo "========================================"
    exit 1
fi
echo "Compilation successful."
echo ""

echo "[3/3] Starting Library GUI..."
echo ""
java LibraryGUI

echo ""
echo "Application closed."
read -p "Press Enter to exit..."
#!/usr/bin/env bash
set -euo pipefail

ZIP_FILE=".test/.hidden.zip"
SRC_FILE="src/hiddenTest/java/lisp/LispMathParserHiddenTest.java"
PW_FILE="hidden-test-password.txt"

if [ ! -f "$SRC_FILE" ]; then
    echo "Error: Source file not found at $SRC_FILE"
    exit 1
fi

if [ -f "$PW_FILE" ] && [ -s "$PW_FILE" ]; then
    PW="$(tr -d '\r\n' < "$PW_FILE")"
    echo "Read password from $PW_FILE"
else
    read -r -s -p "No $PW_FILE found. Enter password to encrypt $ZIP_FILE: " PW
    echo
    if [ -z "$PW" ]; then
        echo "Error: Password cannot be empty."
        exit 1
    fi
    printf '%s\n' "$PW" > "$PW_FILE"
    chmod 600 "$PW_FILE"
    echo "Saved password to $PW_FILE"
fi

mkdir -p "$(dirname "$ZIP_FILE")"
rm -f "$ZIP_FILE"

zip -e -P "$PW" -r "$ZIP_FILE" "$SRC_FILE"
echo "Updated $ZIP_FILE"

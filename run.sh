#!/usr/bin/env sh
set -eu

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
  echo "[ERROR] javac/java tidak ditemukan. Pastikan JDK 17+ sudah terpasang." >&2
  exit 1
fi

mkdir -p out
find src/main/java -name "*.java" > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
rm -f sources.txt

exec java -cp out com.campusnav.Main

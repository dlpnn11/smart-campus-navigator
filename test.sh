#!/usr/bin/env sh
set -eu

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
  echo "[ERROR] javac/java tidak ditemukan. Pastikan JDK 17+ sudah terpasang." >&2
  exit 1
fi

mkdir -p out-test
find src/main/java src/test/java -name "*.java" > sources-test.txt
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out-test @sources-test.txt
rm -f sources-test.txt

echo "=== Menjalankan Pengujian Java ==="
java -cp out-test com.campusnav.NavigatorTestRunner

echo ""
echo "=== Menjalankan Pengujian SWI-Prolog ==="
if command -v swipl >/dev/null 2>&1; then
  swipl -q -s prolog/test_queries.pl -g run_tests -t halt
else
  echo "[INFO] swipl tidak ditemukan di PATH. Lewati uji Prolog otomatis."
fi

echo ""
echo "[SUCCESS] Semua pengujian selesai."

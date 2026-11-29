#!/usr/bin/env bash
# Membangun Dompet Deadline tanpa Maven atau Gradle.
# Pemakaian: ./build.sh [bangun|test|jalan]
set -euo pipefail
cd "$(dirname "$0")"

SQLITE="lib/sqlite-jdbc-3.36.0.3.jar"
JUNIT="lib/junit-platform-console-standalone-1.10.2.jar"
SUMBER="src/*.java src/model/*.java src/repository/*.java src/service/*.java src/view/*.java"

periksa() {
    if [ ! -f "$1" ]; then
        echo "Berkas $1 belum ada. Unduh dulu, caranya ada di lib/README.md." >&2
        exit 1
    fi
}

kompilasi() {
    rm -rf build
    mkdir -p build/classes
    # shellcheck disable=SC2086
    javac --release 11 -encoding UTF-8 -d build/classes $SUMBER
}

perintah="${1:-bangun}"
case "$perintah" in
    bangun)
        periksa "$SQLITE"
        kompilasi
        # Gabungkan driver SQLite ke dalam JAR supaya bisa berjalan sendiri.
        mkdir -p build/jar
        (cd build/jar && jar xf "../../$SQLITE")
        rm -f build/jar/META-INF/MANIFEST.MF
        cp -r build/classes/. build/jar/
        echo "Main-Class: Main" > build/manifest.txt
        mkdir -p dist
        jar cfm dist/DompetDeadline.jar build/manifest.txt -C build/jar .
        echo
        echo "Selesai. JAR ada di dist/DompetDeadline.jar"
        echo "Jalankan dengan: java -jar dist/DompetDeadline.jar"
        ;;
    test)
        periksa "$JUNIT"
        kompilasi
        mkdir -p build/test-classes
        javac --release 11 -encoding UTF-8 -cp "build/classes:$JUNIT" -d build/test-classes test/service/*.java
        java -jar "$JUNIT" --class-path "build/classes:build/test-classes" --scan-class-path
        ;;
    jalan)
        periksa "$SQLITE"
        kompilasi
        java -cp "build/classes:$SQLITE" Main
        ;;
    *)
        echo "Perintah tidak dikenal: $perintah" >&2
        echo "Pakai: ./build.sh [bangun|test|jalan]" >&2
        exit 1
        ;;
esac

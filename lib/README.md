# Folder lib

Folder ini berisi pustaka pihak ketiga yang **diunduh sendiri** dan tidak ikut diunggah ke GitHub
(berkas `.jar` diabaikan oleh `.gitignore`).

| Berkas | Dipakai untuk |
|---|---|
| `sqlite-jdbc-3.36.0.3.jar` | Driver JDBC untuk SQLite (wajib untuk menjalankan dan mem-build aplikasi) |
| `junit-platform-console-standalone-1.10.2.jar` | Menjalankan unit test JUnit 5 (hanya untuk `build.bat test`) |

Unduh lewat Command Prompt dari folder utama proyek:

```bat
curl -L -o lib\sqlite-jdbc-3.36.0.3.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar
curl -L -o lib\junit-platform-console-standalone-1.10.2.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar
```

Setelah diunduh, ukuran `sqlite-jdbc` sekitar 13 MB dan `junit-platform-console-standalone` sekitar 2 MB.
Kalau ukurannya jauh lebih kecil, unduhan gagal dan berkasnya perlu diunduh ulang.

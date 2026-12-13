# CRUD Data Mahasiswa (Java Thread + Database)

Aplikasi Java Swing untuk menambah, melihat, mengubah, dan menghapus data mahasiswa di MySQL.

## Struktur File

| File | Fungsi |
|------|--------|
| `MainApp.java` | GUI, event tombol, dan thread |
| `MahasiswaDAO.java` | CRUD dengan PreparedStatement, ResultSet, dan transaction |
| `DBConnection.java` | Koneksi ke database |
| `database.sql` | Script membuat database dan tabel |
| `lib/` | Tempat file MySQL Connector/J (`.jar`) |

## Alur Thread

Klik tombol > tombol dinonaktifkan > label "Saving..." > proses database di thread baru > `SwingUtilities.invokeLater` > GUI diperbarui > tombol aktif lagi.

## Cara Menjalankan

1. Nyalakan MySQL di XAMPP.
2. Jalankan `database.sql` lewat phpMyAdmin (tab SQL).
3. Download MySQL Connector/J, lalu letakkan file `.jar` di folder `lib`.
4. Di VS Code: JAVA PROJECTS > Referenced Libraries > `+` > pilih file `.jar`.
5. Jalankan `MainApp.java`.

## Screenshot

![Screenshot aplikasi](screenshot.png)

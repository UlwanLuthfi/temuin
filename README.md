# Temuin - Aplikasi Pelaporan Barang Hilang
Java Swing + PostgreSQL (JDBC). Kelompok 2 - TI01 - PBO STT-NF.

## Cara menjalankan di IntelliJ IDEA
1. **Siapkan database**: buat database `dbtemuin`, lalu jalankan `sql/temuin_db.sql`
   (pgAdmin > Query Tool, atau `psql -U postgres -d dbtemuin -f sql/temuin_db.sql`).
2. **Atur koneksi**: buka `src/main/java/temuin/util/KoneksiDB.java`, sesuaikan URL, USER, PASSWORD.
3. **Buka project**: IntelliJ > File > Open > pilih file `pom.xml` > "Open as Project".
   Tunggu Maven mengunduh driver PostgreSQL (butuh internet pertama kali).
   Catatan: JDK 17 atau lebih baru.
4. **Run**: buka `src/main/java/temuin/ui/Main.java`, klik tombol Run di samping `main`.

Kalau tidak memakai Maven: unduh `postgresql-42.x.jar` dari https://jdbc.postgresql.org/download/ lalu
File > Project Structure > Libraries > + > Java > pilih jar tersebut.

## Akun contoh
| Email | Password | Peran |
|---|---|---|
| arfa@student.nurulfikri.ac.id | arfa123 | Mahasiswa |
| imad@student.nurulfikri.ac.id | imad123 | Mahasiswa |
| budi@nurulfikri.ac.id | budi123 | Petugas |
| siti@nurulfikri.ac.id | siti123 | Petugas |

## Struktur package
- `model`  : Pengguna (abstract) -> Mahasiswa, Petugas; Kategori, Lokasi, Laporan, SerahTerima
- `dao`    : CrudDao<T> (interface generik), interface + Impl per tabel (PreparedStatement, try-with-resources)
- `util`   : KoneksiDB, Sesi
- `ui`     : HalamanPanel (abstract), LoginFrame, MainFrame, Dashboard, Laporan, Kategori, Lokasi, SerahTerima, LaporanJoin

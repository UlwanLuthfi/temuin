# Temuin - Aplikasi Pelaporan Barang Hilang

Aplikasi desktop pelaporan barang hilang berbasis Java Swing dan PostgreSQL (JDBC).  
Kelompok 2 - TI01 - PBO STT-NF.

## Prasyarat

- **JDK 17 atau lebih baru** (cek dengan `java -version`)
- **Apache Maven** (cek dengan `mvn -version`), atau file JAR driver PostgreSQL JDBC jika tidak memakai Maven
- **PostgreSQL** (instalasi lokal atau container **Rootless Podman**)

## 1. Siapkan Database

Jalankan semua perintah dari direktori root proyek (lokasi file `pom.xml` dan folder `sql/`).

### Opsi A: Rootless Podman (Direkomendasikan)

Jalankan container PostgreSQL 17 yang ringan:

```sh
podman run -d \
  --name temuin-pg \
  --memory=512m \
  -e POSTGRES_DB=dbtemuin \
  -e POSTGRES_PASSWORD=password \
  -p 127.0.0.1:5432:5432 \
  -v temuin_pgdata:/var/lib/postgresql/data \
  docker.io/library/postgres:17-alpine
```

Tunggu hingga PostgreSQL siap menerima koneksi:

```sh
podman exec temuin-pg pg_isready -U postgres -d dbtemuin
```

Setelah statusnya `accepting connections`, impor skema dan data awal:

```sh
podman exec -i temuin-pg psql -U postgres -d dbtemuin < sql/temuin_db.sql
```

Pastikan seluruh tabel sudah terbentuk:

```sh
podman exec temuin-pg psql -U postgres -d dbtemuin -c "\dt"
```

Setelah selesai mengerjakan proyek, hentikan container agar memori kembali lega:

```sh
podman stop temuin-pg
```

### Opsi B: PostgreSQL Lokal

Buat database `dbtemuin`, lalu jalankan `sql/temuin_db.sql` melalui pgAdmin Query Tool atau perintah `psql`:

```sh
psql -U postgres -c "CREATE DATABASE dbtemuin;"
psql -U postgres -d dbtemuin -f sql/temuin_db.sql
```

## 2. Atur Koneksi Database

Buka `src/main/java/temuin/util/KoneksiDB.java`, lalu sesuaikan nilai `URL`, `USER`, dan `PASSWORD` dengan konfigurasi database yang digunakan. Jika memakai Opsi A di atas:

- `URL`: `jdbc:postgresql://localhost:5432/dbtemuin`
- `USER`: `postgres`
- `PASSWORD`: `password`

## 3. Jalankan Aplikasi

### Opsi A: CLI dengan Maven (Ringan)

Unduh driver PostgreSQL JDBC (butuh koneksi internet saat pertama kali), compile proyek, lalu jalankan antarmuka Swing:

```sh
mvn dependency:copy-dependencies compile
java -Xmx512m -cp "target/classes:target/dependency/*" temuin.ui.Main
```

> Di Windows (PowerShell/CMD), ganti `:` menjadi `;` pada argumen `-cp`:  
> `java -Xmx512m -cp "target/classes;target/dependency/*" temuin.ui.Main`

### Opsi B: IntelliJ IDEA

1. Buka IntelliJ IDEA, masuk ke **File -> Open**, pilih file `pom.xml`, lalu pilih **Open as Project**.
2. Tunggu Maven selesai mengunduh driver PostgreSQL (butuh internet pertama kali).
3. Pastikan Project SDK sudah menggunakan **JDK 17 atau lebih baru**.
4. Buka `src/main/java/temuin/ui/Main.java`, lalu klik tombol **Run** di samping method `main`.

### Opsi C: Tanpa Maven (JAR JDBC Manual)

1. Unduh `postgresql-42.x.jar` dari https://jdbc.postgresql.org/download/.
2. Di IntelliJ IDEA, masuk ke **File -> Project Structure -> Libraries -> + -> Java**, lalu pilih file JAR yang sudah diunduh.
3. Jalankan `src/main/java/temuin/ui/Main.java`.

## Akun Contoh

| Email | Password | Peran |
|---|---|---|
| arfa@student.nurulfikri.ac.id | arfa123 | Mahasiswa |
| imad@student.nurulfikri.ac.id | imad123 | Mahasiswa |
| budi@nurulfikri.ac.id | budi123 | Petugas |
| siti@nurulfikri.ac.id | siti123 | Petugas |

## Struktur Package

- `model`: `Pengguna` (abstract) -> `Mahasiswa`, `Petugas`; `Kategori`, `Lokasi`, `Laporan`, `SerahTerima`
- `dao`: `CrudDao<T>` (interface generik), interface + Impl per tabel (`PreparedStatement`, `try-with-resources`)
- `util`: `KoneksiDB`, `Sesi`
- `ui`: `HalamanPanel` (abstract), `LoginFrame`, `MainFrame`, `Dashboard`, `Laporan`, `Kategori`, `Lokasi`, `SerahTerima`, `LaporanJoin`

## Troubleshooting

- **`Connection refused`**: Pastikan PostgreSQL sedang berjalan (`podman ps`) dan port `5432` tidak sedang dipakai layanan lokal lain (`ss -tlnp | grep 5432` di Linux).
- **`password authentication failed` atau `database "dbtemuin" does not exist`**: Periksa kembali `URL`, `USER`, dan `PASSWORD` di `KoneksiDB.java`, lalu pastikan file `sql/temuin_db.sql` sudah terimpor tanpa error.
- **Font Swing buram atau kasar di Linux (Wayland/XWayland)**: Jalankan aplikasi dengan flag anti-aliasing eksplisit:

```sh
java -Xmx512m -Dawt.useSystemAAFontSettings=on -Dswing.aatext=true -cp "target/classes:target/dependency/*" temuin.ui.Main
```

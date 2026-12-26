-- =====================================================
-- Temuin - Aplikasi Pelaporan Barang Hilang
-- Database: PostgreSQL
-- Cara pakai:
--   1. Buat database:  CREATE DATABASE dbtemuin;
--   2. Konek ke dbtemuin, lalu jalankan file ini (psql / pgAdmin Query Tool)
-- =====================================================

DROP TABLE IF EXISTS serah_terima CASCADE;
DROP TABLE IF EXISTS laporan CASCADE;
DROP TABLE IF EXISTS lokasi CASCADE;
DROP TABLE IF EXISTS kategori CASCADE;
DROP TABLE IF EXISTS pengguna CASCADE;

-- ---------- CREATE TABLE ----------

CREATE TABLE pengguna (
    id_pengguna SERIAL PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    no_hp       VARCHAR(20),
    role        VARCHAR(10)  NOT NULL CHECK (role IN ('MAHASISWA', 'PETUGAS'))
);

CREATE TABLE kategori (
    id_kategori   SERIAL PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE lokasi (
    id_lokasi   SERIAL PRIMARY KEY,
    nama_lokasi VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE laporan (
    id_laporan  SERIAL PRIMARY KEY,
    id_pengguna INT NOT NULL REFERENCES pengguna(id_pengguna),
    id_kategori INT NOT NULL REFERENCES kategori(id_kategori),
    id_lokasi   INT NOT NULL REFERENCES lokasi(id_lokasi),
    jenis       VARCHAR(10)  NOT NULL CHECK (jenis IN ('HILANG', 'TEMUAN')),
    nama_barang VARCHAR(100) NOT NULL,
    deskripsi   TEXT,
    tanggal     DATE NOT NULL DEFAULT CURRENT_DATE,
    foto_path   VARCHAR(255),
    status      VARCHAR(15)  NOT NULL DEFAULT 'DILAPORKAN'
                CHECK (status IN ('DILAPORKAN', 'DITEMUKAN', 'DISERAHKAN'))
);

CREATE TABLE serah_terima (
    id_serah_terima SERIAL PRIMARY KEY,
    id_laporan      INT NOT NULL UNIQUE REFERENCES laporan(id_laporan),
    id_petugas      INT NOT NULL REFERENCES pengguna(id_pengguna),
    nama_penerima   VARCHAR(100) NOT NULL,
    tanggal_serah   DATE NOT NULL DEFAULT CURRENT_DATE,
    catatan         TEXT
);

-- ---------- INSERT DATA CONTOH ----------

INSERT INTO pengguna (nama, email, password, no_hp, role) VALUES
('Dhiauddin Arfa',        'arfa@student.nurulfikri.ac.id',  'arfa123',  '081200000001', 'MAHASISWA'),
('Imad Ezzat Fanany',     'imad@student.nurulfikri.ac.id',  'imad123',  '081200000002', 'MAHASISWA'),
('Muhammad Hafiz',        'hafiz@student.nurulfikri.ac.id', 'hafiz123', '081200000003', 'MAHASISWA'),
('Pak Budi (Satpam)',     'budi@nurulfikri.ac.id',          'budi123',  '081200000004', 'PETUGAS'),
('Bu Siti (Sarpras)',     'siti@nurulfikri.ac.id',          'siti123',  '081200000005', 'PETUGAS');

INSERT INTO kategori (nama_kategori) VALUES
('Dompet & Kartu'), ('Kunci'), ('Elektronik'), ('Dokumen'), ('Tas & Aksesori');

INSERT INTO lokasi (nama_lokasi) VALUES
('Ruang Kelas'), ('Perpustakaan'), ('Kantin'), ('Area Parkir'), ('Musala');

INSERT INTO laporan (id_pengguna, id_kategori, id_lokasi, jenis, nama_barang, deskripsi, tanggal, status) VALUES
(1, 1, 3, 'HILANG',  'Dompet hitam',     'Dompet kulit hitam berisi KTM dan KTP',       '2026-12-10', 'DISERAHKAN'),
(2, 3, 2, 'HILANG',  'Earbuds putih',    'TWS putih dengan case ada stiker bintang',    '2026-12-12', 'DILAPORKAN'),
(4, 2, 4, 'TEMUAN',  'Kunci motor Honda','Gantungan kunci karakter kucing',             '2026-12-14', 'DITEMUKAN'),
(3, 4, 1, 'HILANG',  'Map dokumen biru', 'Berisi KRS dan transkrip sementara',          '2026-12-15', 'DILAPORKAN'),
(5, 5, 5, 'TEMUAN',  'Tas selempang abu','Tertinggal di teras musala, ada payung lipat','2026-12-16', 'DITEMUKAN'),
(1, 3, 1, 'TEMUAN',  'Charger laptop',   'Charger 65W merk Asus',                       '2026-12-17', 'DISERAHKAN');

INSERT INTO serah_terima (id_laporan, id_petugas, nama_penerima, tanggal_serah, catatan) VALUES
(1, 4, 'Dhiauddin Arfa',   '2026-12-11', 'Dompet dicek, isi lengkap'),
(6, 5, 'Imad Ezzat Fanany','2026-12-18', 'Diserahkan dengan menunjukkan KTM'),
(3, 4, 'Rizky (staf TU)',  '2026-12-19', 'Pemilik mengaku, dicek lewat STNK'),
(5, 5, 'Muhammad Hafiz',   '2026-12-20', 'Ciri-ciri tas sesuai'),
(2, 4, 'Imad Ezzat Fanany','2026-12-21', 'Case dicocokkan dengan stiker');

-- Samakan status laporan yang sudah punya data serah terima
UPDATE laporan SET status = 'DISERAHKAN'
WHERE id_laporan IN (SELECT id_laporan FROM serah_terima);

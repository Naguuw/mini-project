IF DB_ID('db_perpustakaan') IS NULL
BEGIN
    CREATE DATABASE db_perpustakaan;
END
GO

USE db_perpustakaan;
GO

IF OBJECT_ID('dbo.detail_peminjaman', 'U') IS NOT NULL DROP TABLE dbo.detail_peminjaman;
IF OBJECT_ID('dbo.peminjaman', 'U') IS NOT NULL DROP TABLE dbo.peminjaman;
IF OBJECT_ID('dbo.koleksi', 'U') IS NOT NULL DROP TABLE dbo.koleksi;
IF OBJECT_ID('dbo.anggota', 'U') IS NOT NULL DROP TABLE dbo.anggota;
IF OBJECT_ID('dbo.petugas', 'U') IS NOT NULL DROP TABLE dbo.petugas;
GO

CREATE TABLE petugas (
    id_petugas INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama VARCHAR(100) NOT NULL
);
GO

CREATE TABLE anggota (
    id_anggota INT IDENTITY(1,1) PRIMARY KEY,
    jenis VARCHAR(20) NOT NULL CHECK (jenis IN ('Mahasiswa', 'Dosen')),
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    nim VARCHAR(20) NULL,
    prodi VARCHAR(100) NULL,
    angkatan INT NULL,
    nidn VARCHAR(20) NULL,
    unit VARCHAR(100) NULL,
    jabatan VARCHAR(100) NULL
);
GO

CREATE TABLE koleksi (
    id_koleksi INT IDENTITY(1,1) PRIMARY KEY,
    kode VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(200) NOT NULL,
    jenis VARCHAR(20) NOT NULL CHECK (jenis IN ('Buku', 'Skripsi')),
    stok INT NOT NULL CHECK (stok >= 0),
    isbn VARCHAR(30) NULL,
    pengarang VARCHAR(100) NULL,
    penerbit VARCHAR(100) NULL,
    tahun_terbit INT NULL,
    edisi INT NULL,
    penulis VARCHAR(100) NULL,
    tahun INT NULL,
    bidang_ilmu VARCHAR(100) NULL,
    pembimbing VARCHAR(100) NULL
);
GO

CREATE TABLE peminjaman (
    id_peminjaman INT IDENTITY(1,1) PRIMARY KEY,
    no_peminjaman VARCHAR(30) NOT NULL UNIQUE,
    tanggal DATE NOT NULL,
    id_anggota INT NOT NULL,
    id_petugas INT NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('DIPINJAM', 'DIKEMBALIKAN')),
    CONSTRAINT FK_peminjaman_anggota
        FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota),
    CONSTRAINT FK_peminjaman_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
);
GO

CREATE TABLE detail_peminjaman (
    id_detail INT IDENTITY(1,1) PRIMARY KEY,
    id_peminjaman INT NOT NULL,
    id_koleksi INT NOT NULL,
    jumlah INT NOT NULL CHECK (jumlah > 0),
    tgl_kembali DATE NULL,
    denda INT NOT NULL DEFAULT 0 CHECK (denda >= 0),
    CONSTRAINT FK_detail_peminjaman
        FOREIGN KEY (id_peminjaman) REFERENCES peminjaman(id_peminjaman) ON DELETE CASCADE,
    CONSTRAINT FK_detail_koleksi
        FOREIGN KEY (id_koleksi) REFERENCES koleksi(id_koleksi)
);
GO

-- Data petugas
INSERT INTO petugas (username, password, nama) VALUES
('loket01', 'sari2026', 'Sari Oktaviani'),
('admin02', 'budi2026', 'Budi Hartono'),
('loket03', 'rina2026', 'Rina Marlina'),
('admin04', 'dedi2026', 'Dedi Kurniawan'),
('loket05', 'maya2026', 'Maya Anggraini');
GO

-- Data anggota
INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, angkatan, nidn, unit, jabatan) VALUES
('Mahasiswa', 'Nadia Kusuma', '081377845210', '202410012', 'Teknologi Informasi', 2024, NULL, NULL, NULL),
('Dosen', 'Dr. Hendra Wijaya', '081255690812', NULL, NULL, NULL, '0015088702', 'Prodi Informatika', 'Lektor Kepala'),
('Mahasiswa', 'Raka Pratama', '082112345678', '202310045', 'Sistem Informasi', 2023, NULL, NULL, NULL),
('Dosen', 'Dr. Ratna Sari', '081398765432', NULL, NULL, NULL, '0021058201', 'Prodi Sistem Informasi', 'Lektor'),
('Mahasiswa', 'Bima Nugroho', '085712349876', '202210033', 'Informatika', 2022, NULL, NULL, NULL),
('Dosen', 'Prof. Agus Salim', '081211223344', NULL, NULL, NULL, '0008076501', 'Prodi Teknologi Informasi', 'Guru Besar');
GO

-- Data koleksi
INSERT INTO koleksi (kode, nama, jenis, stok, isbn, pengarang, penerbit, tahun_terbit, edisi, penulis, tahun, bidang_ilmu, pembimbing) VALUES
('BK-101', 'Dasar Rekayasa Perangkat Lunak', 'Buku', 5, '9786021234567', 'Rizky Ananda', 'Pustaka Nusantara', 2022, 2, NULL, NULL, NULL, NULL),
('BK-102', 'Jaringan Komputer Terapan', 'Buku', 4, '9786027654321', 'Dwi Cahyani', 'Media Informatika', 2024, 1, NULL, NULL, NULL, NULL),
('BK-103', 'Basis Data Terdistribusi', 'Buku', 3, '9786234567890', 'Fajar Ramadhan', 'Informatika Press', 2023, 1, NULL, NULL, NULL, NULL),
('SK-201', 'Klasifikasi Buku Perpustakaan Menggunakan Metode Naive Bayes', 'Skripsi', 2, NULL, NULL, NULL, NULL, NULL, 'Intan Permatasari', 2024, 'Informatika', 'Dr. Bambang Setiawan'),
('SK-202', 'Sistem Rekomendasi Peminjaman Buku Berbasis Collaborative Filtering', 'Skripsi', 1, NULL, NULL, NULL, NULL, NULL, 'Aditya Nugraha', 2023, 'Sistem Informasi', 'Dr. Lestari Wulandari'),
('SK-203', 'Analisis Kepuasan Pengguna Perpustakaan dengan Metode EUCS', 'Skripsi', 2, NULL, NULL, NULL, NULL, NULL, 'Melati Putri', 2025, 'Teknologi Informasi', 'Dr. Bambang Setiawan');
GO

-- Data peminjaman
INSERT INTO peminjaman (no_peminjaman, tanggal, id_anggota, id_petugas, status) VALUES
('PJM-2026-101', '2026-12-01', 1, 1, 'DIKEMBALIKAN'),
('PJM-2026-102', '2026-12-01', 2, 1, 'DIKEMBALIKAN'),
('PJM-2026-103', '2026-12-18', 3, 2, 'DIPINJAM');
GO

INSERT INTO detail_peminjaman (id_peminjaman, id_koleksi, jumlah, tgl_kembali, denda) VALUES
(1, 1, 2, '2026-12-11', 6000),
(1, 4, 1, '2026-12-11', 10500),
(2, 2, 1, '2026-12-17', 2000),
(3, 3, 1, NULL, 0),
(3, 5, 1, NULL, 0);
GO

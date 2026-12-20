SET NOCOUNT ON;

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

INSERT INTO petugas (username, password, nama) VALUES
('admin', 'admin123', 'Administrator'),
('loket01', 'sari2026', 'Sari Oktaviani'),
('admin02', 'budi2026', 'Budi Hartono'),
('loket03', 'rina2026', 'Rina Marlina'),
('admin04', 'dedi2026', 'Dedi Kurniawan');
GO

DECLARE @i INT = 1;
WHILE @i <= 150
BEGIN
    IF @i % 5 < 3
    BEGIN
        INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, angkatan, nidn, unit, jabatan)
        VALUES (
            'Mahasiswa',
            CONCAT(
                CHOOSE((@i % 8) + 1, 'Adi', 'Budi', 'Citra', 'Dewi', 'Eka', 'Fajar', 'Gita', 'Hendra'),
                ' ',
                CHOOSE((@i % 6) + 1, 'Pratama', 'Sari', 'Wijaya', 'Lestari', 'Nugraha', 'Kusuma'),
                ' ', @i
            ),
            CONCAT('0812', RIGHT('00000000' + CAST(10000000 + @i AS VARCHAR(20)), 8)),
            CONCAT('202', 1 + (@i % 4), RIGHT('000' + CAST(@i AS VARCHAR(20)), 3)),
            CHOOSE((@i % 3) + 1, 'Teknologi Informasi', 'Sistem Informasi', 'Informatika'),
            2020 + (@i % 6),
            NULL, NULL, NULL
        );
    END
    ELSE
    BEGIN
        INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, angkatan, nidn, unit, jabatan)
        VALUES (
            'Dosen',
            CONCAT(
                'Dr. ',
                CHOOSE((@i % 8) + 1, 'Adi', 'Budi', 'Citra', 'Dewi', 'Eka', 'Fajar', 'Gita', 'Hendra'),
                ' ',
                CHOOSE((@i % 6) + 1, 'Pratama', 'Sari', 'Wijaya', 'Lestari', 'Nugraha', 'Kusuma'),
                ' ', @i
            ),
            CONCAT('0813', RIGHT('00000000' + CAST(10000000 + @i AS VARCHAR(20)), 8)),
            NULL, NULL, NULL,
            CONCAT('0015', RIGHT('000000' + CAST(@i AS VARCHAR(20)), 6)),
            CHOOSE((@i % 3) + 1, 'Prodi Informatika', 'Prodi Sistem Informasi', 'Prodi Teknologi Informasi'),
            CHOOSE((@i % 4) + 1, 'Asisten Ahli', 'Lektor', 'Lektor Kepala', 'Guru Besar')
        );
    END
    SET @i = @i + 1;
END
GO

DECLARE @i INT = 1;
DECLARE @noBuku INT = 0;
DECLARE @noSkripsi INT = 0;
WHILE @i <= 120
BEGIN
    IF @i % 3 = 0
    BEGIN
        SET @noSkripsi = @noSkripsi + 1;
        INSERT INTO koleksi (kode, nama, jenis, stok, penulis, tahun, bidang_ilmu, pembimbing)
        VALUES (
            CONCAT('SK-', RIGHT('000' + CAST(@noSkripsi AS VARCHAR(20)), 3)),
            CONCAT(
                'Analisis ',
                CHOOSE((@noSkripsi % 6) + 1, 'Sistem Informasi', 'Basis Data', 'Jaringan Komputer',
                    'Rekayasa Perangkat Lunak', 'Kecerdasan Buatan', 'Keamanan Informasi'),
                ' ', @noSkripsi
            ),
            'Skripsi',
            1 + (@noSkripsi % 4),
            CONCAT(
                CHOOSE((@noSkripsi % 6) + 1, 'Intan Permatasari', 'Aditya Nugraha', 'Melati Putri',
                    'Rizky Ananda', 'Dwi Cahyani', 'Fajar Ramadhan'),
                ' ', @noSkripsi
            ),
            2020 + (@noSkripsi % 7),
            CHOOSE((@noSkripsi % 3) + 1, 'Informatika', 'Sistem Informasi', 'Teknologi Informasi'),
            CHOOSE((@noSkripsi % 4) + 1, 'Dr. Bambang Setiawan', 'Dr. Lestari Wulandari',
                'Dr. Hendra Wijaya', 'Prof. Agus Salim')
        );
    END
    ELSE
    BEGIN
        SET @noBuku = @noBuku + 1;
        INSERT INTO koleksi (kode, nama, jenis, stok, isbn, pengarang, penerbit, tahun_terbit, edisi)
        VALUES (
            CONCAT('BK-', RIGHT('000' + CAST(@noBuku AS VARCHAR(20)), 3)),
            CONCAT(
                'Dasar ',
                CHOOSE((@noBuku % 6) + 1, 'Sistem Informasi', 'Basis Data', 'Jaringan Komputer',
                    'Rekayasa Perangkat Lunak', 'Kecerdasan Buatan', 'Keamanan Informasi'),
                ' ', @noBuku
            ),
            'Buku',
            3 + (@noBuku % 8),
            CONCAT('978602', RIGHT('0000000' + CAST(1000000 + @noBuku AS VARCHAR(20)), 7)),
            CHOOSE((@noBuku % 6) + 1, 'Rizky Ananda', 'Dwi Cahyani', 'Fajar Ramadhan',
                'Intan Permatasari', 'Aditya Nugraha', 'Melati Putri'),
            CHOOSE((@noBuku % 4) + 1, 'Pustaka Nusantara', 'Media Informatika',
                'Informatika Press', 'Andi Offset'),
            2018 + (@noBuku % 8),
            1 + (@noBuku % 3)
        );
    END
    SET @i = @i + 1;
END
GO

DECLARE @i INT = 1;
DECLARE @idPjm INT;
DECLARE @idAnggota INT;
DECLARE @idPetugas INT;
DECLARE @tanggal DATE;
DECLARE @status VARCHAR(20);
DECLARE @jenisAnggota VARCHAR(20);
DECLARE @lamaPinjam INT;
DECLARE @idKoleksi INT;
DECLARE @jenisKoleksi VARCHAR(20);
DECLARE @jumlah INT;
DECLARE @tglKembali DATE;
DECLARE @terlambat INT;
DECLARE @denda INT;
DECLARE @d INT;

WHILE @i <= 80
BEGIN
    SET @status = CASE WHEN @i % 4 = 0 THEN 'DIPINJAM' ELSE 'DIKEMBALIKAN' END;
    SET @tanggal = DATEADD(DAY, @i % 90, '2026-09-01');
    SET @idAnggota = 1 + ((@i * 7) % 150);
    SET @idPetugas = 1 + (@i % 5);

    INSERT INTO peminjaman (no_peminjaman, tanggal, id_anggota, id_petugas, status)
    VALUES (
        CONCAT('PJM-2026-', RIGHT('000' + CAST(@i AS VARCHAR(20)), 3)),
        @tanggal, @idAnggota, @idPetugas, @status
    );
    SET @idPjm = SCOPE_IDENTITY();

    SELECT @jenisAnggota = jenis FROM anggota WHERE id_anggota = @idAnggota;
    SET @lamaPinjam = CASE WHEN @jenisAnggota = 'Dosen' THEN 14 ELSE 7 END;

    IF @status = 'DIKEMBALIKAN'
    BEGIN
        SET @tglKembali = DATEADD(DAY, @lamaPinjam + 1 + (@i % 12), @tanggal);
        SET @d = 1;
        WHILE @d <= 2
        BEGIN
            SET @idKoleksi = 1 + ((@i * 5 + @d * 17) % 120);
            SET @jumlah = 1 + ((@i + @d) % 2);
            SELECT @jenisKoleksi = jenis FROM koleksi WHERE id_koleksi = @idKoleksi;
            SET @terlambat = DATEDIFF(DAY, DATEADD(DAY, @lamaPinjam, @tanggal), @tglKembali);
            IF @terlambat < 0
            BEGIN
                SET @terlambat = 0;
            END
            SET @denda = @terlambat * @jumlah
                * CASE WHEN @jenisKoleksi = 'Skripsi' THEN 3500 ELSE 1000 END;

            INSERT INTO detail_peminjaman (id_peminjaman, id_koleksi, jumlah, tgl_kembali, denda)
            VALUES (@idPjm, @idKoleksi, @jumlah, @tglKembali, @denda);

            SET @d = @d + 1;
        END
    END
    ELSE
    BEGIN
        SET @idKoleksi = 1 + ((@i * 7) % 120);
        INSERT INTO detail_peminjaman (id_peminjaman, id_koleksi, jumlah, tgl_kembali, denda)
        VALUES (@idPjm, @idKoleksi, 1, NULL, 0);
    END

    SET @i = @i + 1;
END
GO

SELECT 'petugas' AS tabel, COUNT(*) AS jumlah FROM petugas
UNION ALL SELECT 'anggota', COUNT(*) FROM anggota
UNION ALL SELECT 'koleksi', COUNT(*) FROM koleksi
UNION ALL SELECT 'peminjaman', COUNT(*) FROM peminjaman
UNION ALL SELECT 'detail_peminjaman', COUNT(*) FROM detail_peminjaman;
GO

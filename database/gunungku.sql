-- =====================================================================
--  GunungKu - Sistem Reservasi Pendakian Gunung
--  Script database MySQL / MariaDB (XAMPP)
--  Cara pakai: buka phpMyAdmin -> tab SQL -> tempel seluruh isi file -> Go
--  Peringatan: script ini MENGHAPUS database gunungku lama (jika ada).
-- =====================================================================

DROP DATABASE IF EXISTS gunungku;
CREATE DATABASE gunungku CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE gunungku;

-- ---------- Fitur 1: Autentikasi & pengguna (Gracella) ----------
CREATE TABLE pengguna (
    id_pengguna     VARCHAR(20)  PRIMARY KEY,
    nama            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password        CHAR(64)     NOT NULL,          -- hash SHA-256
    peran           VARCHAR(10)  NOT NULL,          -- PENDAKI / ADMIN / PETUGAS
    no_ktp          VARCHAR(16),
    no_hp           VARCHAR(15),
    kontak_darurat  VARCHAR(100),
    kode_admin      VARCHAR(20),
    nama_pos        VARCHAR(60)
) ENGINE=InnoDB;

-- ---------- Fitur 2: Gunung, jalur, kuota (Shafa) ----------
CREATE TABLE gunung (
    id_gunung        VARCHAR(20)  PRIMARY KEY,
    nama             VARCHAR(60)  NOT NULL,
    lokasi           VARCHAR(100) NOT NULL,
    ketinggian_mdpl  INT          NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'BUKA'   -- BUKA / TUTUP_SEMENTARA / DITUTUP
) ENGINE=InnoDB;

CREATE TABLE jalur_pendakian (
    id_jalur           VARCHAR(20)   PRIMARY KEY,
    id_gunung          VARCHAR(20)   NOT NULL,
    nama_jalur         VARCHAR(60)   NOT NULL,
    tingkat_kesulitan  VARCHAR(20)   NOT NULL,
    estimasi_jam       INT           NOT NULL,
    harga_tiket        DECIMAL(12,2) NOT NULL,
    kuota_default      INT           NOT NULL,
    FOREIGN KEY (id_gunung) REFERENCES gunung(id_gunung) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE kuota_harian (
    id_jalur    VARCHAR(20) NOT NULL,
    tanggal     DATE        NOT NULL,
    kuota_maks  INT         NOT NULL,
    terpakai    INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id_jalur, tanggal),
    FOREIGN KEY (id_jalur) REFERENCES jalur_pendakian(id_jalur) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Fitur 3: Reservasi rombongan (Inaba) ----------
CREATE TABLE reservasi (
    id_reservasi   VARCHAR(20)   PRIMARY KEY,
    id_ketua       VARCHAR(20)   NOT NULL,
    id_jalur       VARCHAR(20)   NOT NULL,
    tanggal_naik   DATE          NOT NULL,
    tanggal_turun  DATE          NOT NULL,
    status         VARCHAR(25)   NOT NULL,   -- MENUNGGU_PEMBAYARAN / LUNAS / DIBATALKAN / SELESAI
    total_biaya    DECIMAL(12,2) NOT NULL,
    dibuat_pada    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_ketua) REFERENCES pengguna(id_pengguna),
    FOREIGN KEY (id_jalur) REFERENCES jalur_pendakian(id_jalur)
) ENGINE=InnoDB;

CREATE TABLE anggota_rombongan (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_reservasi    VARCHAR(20)  NOT NULL,
    nama            VARCHAR(100) NOT NULL,
    nik             CHAR(16)     NOT NULL,
    usia            INT          NOT NULL,
    kontak_darurat  VARCHAR(100),
    FOREIGN KEY (id_reservasi) REFERENCES reservasi(id_reservasi) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Fitur 4: Pembayaran & tiket (Novena) ----------
CREATE TABLE pembayaran (
    id_pembayaran  VARCHAR(20)   PRIMARY KEY,
    id_reservasi   VARCHAR(20)   NOT NULL,
    metode         VARCHAR(20)   NOT NULL,   -- Transfer Bank / E-Wallet / Tunai
    detail         VARCHAR(100),
    jumlah         DECIMAL(12,2) NOT NULL,
    waktu_bayar    DATETIME      NOT NULL,
    berhasil       BOOLEAN       NOT NULL,
    FOREIGN KEY (id_reservasi) REFERENCES reservasi(id_reservasi) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tiket (
    kode_tiket    VARCHAR(20) PRIMARY KEY,
    id_reservasi  VARCHAR(20) NOT NULL UNIQUE,
    status        VARCHAR(20) NOT NULL,      -- BELUM_DIGUNAKAN / SEDANG_NAIK / SELESAI
    FOREIGN KEY (id_reservasi) REFERENCES reservasi(id_reservasi) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Fitur 5: Check-in / check-out (Inaba) ----------
CREATE TABLE log_pendakian (
    kode_tiket      VARCHAR(20) PRIMARY KEY,
    id_petugas      VARCHAR(20) NOT NULL,
    waktu_checkin   DATETIME    NOT NULL,
    waktu_checkout  DATETIME    NULL,
    sampah_turun    INT         NOT NULL DEFAULT 0,
    FOREIGN KEY (kode_tiket) REFERENCES tiket(kode_tiket) ON DELETE CASCADE,
    FOREIGN KEY (id_petugas) REFERENCES pengguna(id_pengguna)
) ENGINE=InnoDB;

CREATE TABLE barang_bawaan (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    kode_tiket      VARCHAR(20) NOT NULL,
    nama_barang     VARCHAR(60) NOT NULL,
    jumlah          INT         NOT NULL,
    sampah_plastik  BOOLEAN     NOT NULL,
    FOREIGN KEY (kode_tiket) REFERENCES log_pendakian(kode_tiket) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
--  DATA CONTOH (harga & kuota hanya perkiraan untuk keperluan demo)
--  Password: admin123 / petugas123 / pendaki123
-- =====================================================================
INSERT INTO pengguna VALUES
('ADM-001', 'Admin GunungKu', 'admin@gunungku.id',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', NULL, NULL, NULL, 'ADM-JATIM', NULL),
('PTG-001', 'Budi Santoso', 'petugas@gunungku.id',
 '2dad904f71aa0dcf6ea1addaa084a5865ffe448e4d3f900668e1cc7e7b6153d7', 'PETUGAS', NULL, NULL, NULL, NULL, 'Pos Tamiajeng'),
('PDK-001', 'Raka Pratama', 'pendaki@gunungku.id',
 '270ea3f4385b2d5093f58c3de6638b3177968d761d8b1ce5d8d599c4cff721e3', 'PENDAKI', '3578010101990001',
 '081234567890', 'Ibu Sari - 081298765432', NULL, NULL);

INSERT INTO gunung VALUES
('GNG-001', 'Semeru',      'Lumajang, Jawa Timur',            3676, 'BUKA'),
('GNG-002', 'Arjuno',      'Malang - Pasuruan, Jawa Timur',   3339, 'BUKA'),
('GNG-003', 'Welirang',    'Mojokerto - Pasuruan, Jawa Timur', 3156, 'BUKA'),
('GNG-004', 'Penanggungan','Mojokerto, Jawa Timur',           1653, 'BUKA'),
('GNG-005', 'Lawu',        'Magetan, Jawa Timur',             3265, 'BUKA'),
('GNG-006', 'Butak',       'Malang - Blitar, Jawa Timur',     2868, 'TUTUP_SEMENTARA'),
('GNG-007', 'Raung',       'Banyuwangi, Jawa Timur',          3344, 'DITUTUP');

INSERT INTO jalur_pendakian VALUES
('JLR-001', 'GNG-001', 'Ranu Pani',      'Sulit',        16, 35000, 200),
('JLR-002', 'GNG-002', 'Tretes',         'Sulit',        12, 25000, 150),
('JLR-003', 'GNG-002', 'Purwosari',      'Sedang',       10, 20000, 100),
('JLR-004', 'GNG-003', 'Tretes Kop-kopan','Sedang',      10, 25000, 120),
('JLR-005', 'GNG-004', 'Tamiajeng',      'Mudah',         4, 15000, 300),
('JLR-006', 'GNG-004', 'Jolotundo',      'Sedang',        5, 15000, 150),
('JLR-007', 'GNG-005', 'Cemoro Sewu',    'Sedang',        8, 25000, 250),
('JLR-008', 'GNG-005', 'Cemoro Kandang', 'Sedang',        9, 25000, 200),
('JLR-009', 'GNG-006', 'Panderman',      'Sedang',        9, 20000,  80),
('JLR-010', 'GNG-007', 'Kalibaru',       'Sangat Sulit', 14, 30000,  50);

-- Kuota hari ini (sebagian sudah terisi agar dashboard terlihat hidup)
INSERT INTO kuota_harian VALUES
('JLR-001', CURDATE(), 200, 184),
('JLR-002', CURDATE(), 150,  96),
('JLR-003', CURDATE(), 100,  41),
('JLR-005', CURDATE(), 300, 122),
('JLR-007', CURDATE(), 250, 231),
('JLR-008', CURDATE(), 200,  77),
('JLR-005', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 300, 3),
('JLR-007', DATE_ADD(CURDATE(), INTERVAL 1 DAY), 180, 0);

-- Reservasi demo:
--  RSV-DEMO01 : lunas, naik HARI INI  -> uji check-in dengan kode GK-DEMO-0001
--  RSV-DEMO02 : menunggu pembayaran   -> uji pembayaran
--  RSV-DEMO03 : selesai (sudah turun) -> contoh riwayat & cek sampah
INSERT INTO reservasi (id_reservasi, id_ketua, id_jalur, tanggal_naik, tanggal_turun, status, total_biaya) VALUES
('RSV-DEMO01', 'PDK-001', 'JLR-005', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'LUNAS', 30000),
('RSV-DEMO02', 'PDK-001', 'JLR-005', DATE_ADD(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 8 DAY),
 'MENUNGGU_PEMBAYARAN', 45000),
('RSV-DEMO03', 'PDK-001', 'JLR-007', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 19 DAY),
 'SELESAI', 50000);

INSERT INTO anggota_rombongan (id_reservasi, nama, nik, usia, kontak_darurat) VALUES
('RSV-DEMO01', 'Raka Pratama',  '3578010101990001', 27, 'Ibu Sari - 081298765432'),
('RSV-DEMO01', 'Dimas Saputra', '3578010202000002', 25, 'Bapak Joko - 081311112222'),
('RSV-DEMO02', 'Raka Pratama',  '3578010101990001', 27, 'Ibu Sari - 081298765432'),
('RSV-DEMO02', 'Ayu Lestari',   '3578014503010003', 24, 'Ibu Wati - 081377778888'),
('RSV-DEMO02', 'Nadia Putri',   '3578015506120004', 14, 'Ibu Sari - 081298765432'),
('RSV-DEMO03', 'Raka Pratama',  '3578010101990001', 27, 'Ibu Sari - 081298765432'),
('RSV-DEMO03', 'Fajar Nugroho', '3578010707980005', 28, 'Ibu Rina - 081255556666');

INSERT INTO pembayaran VALUES
('PAY-DEMO01', 'RSV-DEMO01', 'E-Wallet',      'GoPay - 081234567890', 30000, DATE_SUB(NOW(), INTERVAL 2 DAY), TRUE),
('PAY-DEMO03', 'RSV-DEMO03', 'Transfer Bank', 'BCA - 1234567890',     50000, DATE_SUB(NOW(), INTERVAL 25 DAY), TRUE);

INSERT INTO tiket VALUES
('GK-DEMO-0001', 'RSV-DEMO01', 'BELUM_DIGUNAKAN'),
('GK-DEMO-0003', 'RSV-DEMO03', 'SELESAI');

INSERT INTO log_pendakian VALUES
('GK-DEMO-0003', 'PTG-001', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 19 DAY), 9);

INSERT INTO barang_bawaan (kode_tiket, nama_barang, jumlah, sampah_plastik) VALUES
('GK-DEMO-0003', 'Botol air mineral', 6, TRUE),
('GK-DEMO-0003', 'Mi instan', 4, TRUE),
('GK-DEMO-0003', 'Tenda', 1, FALSE);

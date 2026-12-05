CREATE DATABASE IF NOT EXISTS db_inventaris
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_inventaris;

CREATE TABLE IF NOT EXISTS barang (
  kode VARCHAR(20) NOT NULL,
  nama VARCHAR(100) NOT NULL,
  kategori VARCHAR(50) NOT NULL,
  jumlah INT NOT NULL,
  harga DECIMAL(15,2) NOT NULL,
  PRIMARY KEY (kode),
  CONSTRAINT chk_barang_jumlah CHECK (jumlah >= 0),
  CONSTRAINT chk_barang_harga CHECK (harga >= 0)
);

-- Data awal Tugas 3; jalankan sekali pada database kosong.
INSERT INTO barang (kode,nama,kategori,jumlah,harga) VALUES
('B001','Laptop','Elektronik',5,7500000.00),
('B002','Mouse','Elektronik',10,75000.00),
('B003','Keyboard','Elektronik',8,150000.00),
('B004','Monitor','Elektronik',4,1200000.00),
('B005','Buku Tulis','Alat Tulis',20,5000.00),
('B006','Pulpen','Alat Tulis',30,3000.00),
('B007','Pensil','Alat Tulis',25,2500.00),
('B008','Meja','Perlengkapan',6,450000.00),
('B009','Kursi','Perlengkapan',10,200000.00),
('B010','Lemari','Perlengkapan',3,1500000.00);

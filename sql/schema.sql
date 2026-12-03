-- =====================================================================
-- Project marugameudon  ->  database PostgreSQL "marugameudon" (server baru di pgAdmin)
-- Struktur tabel mengikuti ClassDiagram_MarugameUdon_Kasir_v3.drawio
-- dengan pola Joined Table yang sama seperti sql/schema.sql di project MVCGUI_FXML.
-- Data awal diambil dari src/menu.txt (MarugameUdon_Kasir).
-- Jalankan di Query Tool pgAdmin yang terbuka pada database "marugameudon".
-- Aman dijalankan ulang, dan aman dijalankan di database versi sebelumnya
-- (pesanan lama yang pakai kolom array otomatis dipindah ke tabel pesanan_item).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Class Menu (parent, abstract)  : - nama : String, - harga : int
-- kolom "kategori" = penentu subclass (sama perannya seperti kolom "tipe" di tabel perangkat),
-- isinya sama dengan kolom kategori di menu.txt: Udon / Tempura / Minuman
-- (Lauk dan PaketTempura ada di class diagram, belum ada barisnya di menu.txt)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS menu (
    id       integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kategori character varying(15) NOT NULL,   -- 'Udon', 'Lauk', 'Tempura', 'Minuman', 'PaketTempura'
    nama     character varying(50) NOT NULL,
    harga    integer NOT NULL
);

-- ---------------------------------------------------------------------
-- Subclass Udon, Lauk, Tempura, Minuman (extends Menu)
-- Di class diagram v3 keempatnya tidak punya atribut sendiri (hanya mewarisi nama & harga),
-- jadi tabelnya hanya berisi PK yang sekaligus FK ke menu.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS udon (
    udon_id integer PRIMARY KEY,
    CONSTRAINT fk_menu_id FOREIGN KEY (udon_id) REFERENCES menu (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS lauk (
    lauk_id integer PRIMARY KEY,
    CONSTRAINT fk_menu_id FOREIGN KEY (lauk_id) REFERENCES menu (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tempura (
    tempura_id integer PRIMARY KEY,
    CONSTRAINT fk_menu_id FOREIGN KEY (tempura_id) REFERENCES menu (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS minuman (
    minuman_id integer PRIMARY KEY,
    CONSTRAINT fk_menu_id FOREIGN KEY (minuman_id) REFERENCES menu (id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- PaketTempura extends Tempura (di class diagram panahnya ke Tempura, bukan ke Menu)
-- atribut: - bonus : String, - jumlahBonus : int
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS paket_tempura (
    paket_tempura_id integer PRIMARY KEY,
    bonus            character varying(50) NOT NULL,
    jumlah_bonus     integer NOT NULL,
    CONSTRAINT fk_tempura_id FOREIGN KEY (paket_tempura_id) REFERENCES tempura (tempura_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Class Pesanan (header): tglwaktu = kapan pesanan dibuat, bayar = uang yang dibayarkan
-- (pola sama seperti tabel penjualan: ada tglwaktu)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pesanan (
    id       integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tglwaktu timestamp NOT NULL DEFAULT now(),
    bayar    bigint NOT NULL DEFAULT 0
);

-- Kalau tabel pesanan berasal dari versi sebelumnya, tambahkan kolom barunya
ALTER TABLE pesanan ADD COLUMN IF NOT EXISTS tglwaktu timestamp NOT NULL DEFAULT now();
ALTER TABLE pesanan ADD COLUMN IF NOT EXISTS bayar bigint NOT NULL DEFAULT 0;

-- ---------------------------------------------------------------------
-- Asosiasi Pesanan "*" -- "0..*" Menu (daftarMenu + daftarJumlah di class diagram)
-- Satu baris = satu item pesanan. Tiap item menyimpan salinan nama, kategori, dan harga
-- saat transaksi, jadi pesanan lama tidak berubah kalau menu diedit atau dihapus.
-- menu_id jadi NULL kalau menunya dihapus (itemnya tetap ada).
-- bonus/jumlah_bonus hanya terisi untuk PaketTempura.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pesanan_item (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pesanan_id   integer NOT NULL,
    menu_id      integer,
    kategori     character varying(15) NOT NULL,
    nama         character varying(50) NOT NULL,
    harga        integer NOT NULL,
    jumlah       integer NOT NULL,
    bonus        character varying(50),
    jumlah_bonus integer,
    CONSTRAINT fk_pesanan_id FOREIGN KEY (pesanan_id) REFERENCES pesanan (id) ON DELETE CASCADE,
    CONSTRAINT fk_menu_id    FOREIGN KEY (menu_id)    REFERENCES menu (id)    ON DELETE SET NULL
);

-- ---------------------------------------------------------------------
-- Upgrade dari versi sebelumnya: pindahkan isi kolom array daftarmenu/daftarjumlah
-- ke pesanan_item (harga diambil dari harga menu saat ini), lalu hapus kolom array.
-- Tidak melakukan apa-apa kalau kolom array sudah tidak ada.
-- ---------------------------------------------------------------------
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema()
                 AND table_name = 'pesanan' AND column_name = 'daftarmenu') THEN
        EXECUTE '
            INSERT INTO pesanan_item (pesanan_id, menu_id, kategori, nama, harga, jumlah, bonus, jumlah_bonus)
            SELECT p.id, m.id, m.kategori, m.nama, m.harga, x.jumlah, pt.bonus, pt.jumlah_bonus
            FROM pesanan p
            CROSS JOIN LATERAL unnest(p.daftarmenu, p.daftarjumlah) WITH ORDINALITY AS x(menu_id, jumlah, urutan)
            JOIN menu m ON m.id = x.menu_id
            LEFT JOIN paket_tempura pt ON pt.paket_tempura_id = m.id
            ORDER BY p.id, x.urutan';
        EXECUTE 'ALTER TABLE pesanan DROP COLUMN daftarmenu';
        EXECUTE 'ALTER TABLE pesanan DROP COLUMN daftarjumlah';
    END IF;
END $$;

-- ---------------------------------------------------------------------
-- DATA AWAL dari src/menu.txt (format: kategori,nama,harga)
-- Hanya jalan kalau tabel menu masih kosong, jadi tidak dobel kalau script dijalankan ulang.
-- ---------------------------------------------------------------------
WITH m AS (
    INSERT INTO menu (kategori, nama, harga)
    SELECT v.kategori, v.nama, v.harga
    FROM (VALUES
        (1,  'Udon',    'Kake',        32000),
        (2,  'Udon',    'Kitsune',     38000),
        (3,  'Udon',    'Niku',        48000),
        (4,  'Udon',    'Curry',       45000),
        (5,  'Tempura', 'Ebi Tempura',  7500),
        (6,  'Tempura', 'Kakiage',     14000),
        (7,  'Minuman', 'Ocha Panas',  10000),
        (8,  'Minuman', 'Ocha Dingin', 10000),
        (9,  'Minuman', 'Lemon Tea',   12000),
        (10, 'Minuman', 'Air Mineral',  8000)
    ) AS v(no, kategori, nama, harga)
    WHERE NOT EXISTS (SELECT 1 FROM menu)
    ORDER BY v.no
    RETURNING id, kategori
),
u AS (INSERT INTO udon    (udon_id)    SELECT id FROM m WHERE kategori = 'Udon'),
t AS (INSERT INTO tempura (tempura_id) SELECT id FROM m WHERE kategori = 'Tempura'),
d AS (INSERT INTO minuman (minuman_id) SELECT id FROM m WHERE kategori = 'Minuman')
SELECT count(*) AS menu_ditambahkan FROM m;

-- =====================================================================
-- PENGGUNA: abstract class Pengguna -> Admin dan Kasir (login)
-- Pola Joined Table yang sama seperti Menu -> Udon/Lauk/Tempura/Minuman:
-- Admin dan Kasir tidak punya atribut sendiri, jadi tabelnya hanya berisi PK yang sekaligus FK.
-- Kolom "peran" = penentu subclass ('Admin' atau 'Kasir').
-- Aman dijalankan ulang, dan aman dijalankan di database versi sebelumnya.
-- =====================================================================
CREATE TABLE IF NOT EXISTS pengguna (
    id       integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama     character varying(50) NOT NULL,
    username character varying(30) NOT NULL UNIQUE,
    password character varying(64) NOT NULL,
    peran    character varying(10) NOT NULL   -- 'Admin' atau 'Kasir'
);

CREATE TABLE IF NOT EXISTS admin (
    admin_id integer PRIMARY KEY,
    CONSTRAINT fk_pengguna_id FOREIGN KEY (admin_id) REFERENCES pengguna (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS kasir (
    kasir_id integer PRIMARY KEY,
    CONSTRAINT fk_pengguna_id FOREIGN KEY (kasir_id) REFERENCES pengguna (id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Pesanan mencatat KASIR yang melayani lewat foreign key ke tabel kasir.
-- (Hanya Kasir yang membuat pesanan, jadi FK-nya ke kasir, bukan ke pengguna.)
-- NULL untuk pesanan lama, dan menjadi NULL kalau kasirnya dihapus (riwayat pesanan tetap ada).
-- ---------------------------------------------------------------------
DO $$
BEGIN
    -- Upgrade dari versi sebelumnya: kolom petugas_id (FK ke pengguna) diganti menjadi kasir_id (FK ke kasir).
    -- Nilai yang menunjuk ke Admin (bukan Kasir) dikosongkan.
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'pesanan' AND column_name = 'petugas_id') THEN
        ALTER TABLE pesanan DROP CONSTRAINT IF EXISTS fk_pesanan_petugas;
        ALTER TABLE pesanan RENAME COLUMN petugas_id TO kasir_id;
        UPDATE pesanan SET kasir_id = NULL
        WHERE kasir_id IS NOT NULL AND kasir_id NOT IN (SELECT kasir_id FROM kasir);
    END IF;
END $$;

ALTER TABLE pesanan ADD COLUMN IF NOT EXISTS kasir_id integer;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_pesanan_kasir') THEN
        ALTER TABLE pesanan
            ADD CONSTRAINT fk_pesanan_kasir FOREIGN KEY (kasir_id) REFERENCES kasir (kasir_id) ON DELETE SET NULL;
    END IF;
END $$;

-- ---------------------------------------------------------------------
-- AKUN AWAL (hanya jalan kalau tabel pengguna masih kosong)
--   Admin : username admin  / password admin123   (menu: Manage Menu, Manage Pesanan, Manage Pengguna)
--   Kasir : username kasir1 / password kasir123   (menu: Hitung Pesanan, Cetak Struk)
-- Ganti passwordnya lewat tab Manage Pengguna setelah login.
-- ---------------------------------------------------------------------
WITH u AS (
    INSERT INTO pengguna (nama, username, password, peran)
    SELECT v.nama, v.username, v.password, v.peran
    FROM (VALUES
        ('Administrator', 'admin',  'admin123',  'Admin'),
        ('Kasir 1',       'kasir1', 'kasir123',  'Kasir')
    ) AS v(nama, username, password, peran)
    WHERE NOT EXISTS (SELECT 1 FROM pengguna)
    RETURNING id, peran
),
a AS (INSERT INTO admin (admin_id) SELECT id FROM u WHERE peran = 'Admin'),
k AS (INSERT INTO kasir (kasir_id) SELECT id FROM u WHERE peran = 'Kasir')
SELECT count(*) AS pengguna_ditambahkan FROM u;

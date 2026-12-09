# GunungKu – Sistem Reservasi Pendakian Gunung

Tugas Besar Pemrograman Berorientasi Objek – Sains Data, Telkom University Surabaya.

| Anggota | NIM | Fitur |
|---|---|---|
| Gracella Mangalik | 103102400011 | 1 – Autentikasi & manajemen pengguna |
| Talitha Shafa Azzahra | 103102400079 | 2 – Gunung, jalur, kuota |
| Inaba Yustio Wibowo | 103102400058 | 3 – Reservasi rombongan, 5 – Check-in/out |
| Novena Aurelia Luisma | 103102400050 | 4 – Pembayaran & tiket |

## Teknologi
Java 17, Java Swing + FlatLaf, MySQL (XAMPP), JDBC, Maven (NetBeans).

## Cara menjalankan
1. Jalankan **MySQL** di XAMPP Control Panel.
2. Buka phpMyAdmin → tab **SQL** → tempel isi `database/gunungku.sql` → **Go**.
3. Buka folder project ini di **NetBeans** (File → Open Project). Maven akan mengunduh FlatLaf dan MySQL Connector otomatis.
4. Jika password MySQL kalian tidak kosong, ubah `PASSWORD` di `src/main/java/com/gunungku/database/Koneksi.java`.
5. Klik kanan project → **Run** (atau F6).

## Akun demo
| Peran | Email | Password |
|---|---|---|
| Pendaki | pendaki@gunungku.id | pendaki123 |
| Admin | admin@gunungku.id | admin123 |
| Petugas basecamp | petugas@gunungku.id | petugas123 |

Kode tiket demo untuk uji check-in hari ini: **GK-DEMO-0001**.

## Struktur (pola MVC)
```
src/main/java/com/gunungku/
├── Main.java              titik masuk aplikasi
├── model/                 kelas sesuai class diagram (Pengguna, Gunung, Reservasi, Tiket, ...)
├── controller/            logika bisnis (SistemGunungKu, GunungController, ...)
├── database/              koneksi JDBC & DAO per tabel
├── exception/             exception khusus aplikasi
├── util/                  format rupiah/tanggal, pembuat ID, hash password
└── view/                  tampilan Swing (+ view/komponen untuk komponen kustom)
```

## Konsep OOP yang diterapkan
- **Encapsulation**: semua atribut `private` + getter/setter.
- **Inheritance**: `Pendaki`, `Admin`, `PetugasBasecamp` ← `Pengguna`; semua DAO ← `BaseDAO`; semua halaman ← `Halaman`; exception ← `GunungKuException`.
- **Abstraction**: `Pengguna` dan `BaseDAO` adalah abstract class.
- **Interface & polymorphism**: `MetodePembayaran` diimplementasikan `TransferBank`, `EWallet`, `Tunai`; `prosesBayar()` dan `tampilkanMenu()`/`getDaftarMenu()` berperilaku berbeda per kelas.
- **Composition**: Gunung → JalurPendakian → KuotaHarian, Reservasi → AnggotaRombongan, LogPendakian → BarangBawaan.
- **Static & Collection**: `IdGenerator`, `Format`, singleton `SistemGunungKu`, `Koneksi`; `ArrayList`, `HashMap`, `LinkedHashMap`.
- **Exception**: checked (`ValidasiException`, `KuotaPenuhException`, ...) dan unchecked (`DatabaseException`), try-catch-finally, rollback transaksi.
- **MVC + JDBC**: view → controller → model/DAO → MySQL dengan `PreparedStatement`.

📌 Point Of Sale System (POS Kasir)

Sistem Point of Sale (POS) Kasir berbasis Java yang dikembangkan menggunakan konsep Object-Oriented Programming (OOP) dengan arsitektur layered. Aplikasi ini dirancang untuk membantu proses transaksi penjualan, manajemen produk, dan pelaporan penjualan secara terstruktur.

Project ini cocok untuk:
Mahasiswa pembelajaran OOP Java
Studi kasus sistem kasir retail
Implementasi CRUD + database
Praktik UML dan desain sistem

🚀 Fitur Utama
🛒 1. Manajemen Produk

CRUD produk (Create, Read, Update, Delete)
Barcode produk
Harga modal & harga jual
Manajemen stok
Tanggal kadaluarsa

📂 2. Manajemen Kategori

Pengelompokan produk
Organisasi data barang
Analisis penjualan berdasarkan kategori

💳 3. Transaksi Penjualan

Scan barcode / input manual
Keranjang belanja dinamis
Perhitungan subtotal otomatis
Diskon (persentase / nominal)
Pajak (PPN)
Metode pembayaran
Perhitungan kembalian

🔎 4. Pencarian Produk

Pencarian barcode
Pencarian nama produk

📊 5. Laporan Penjualan

Laporan harian
Laporan bulanan
Laporan tahunan
Filter tanggal
Analisis data transaksi

🧾 6. Cetak Struk

Format struk profesional
Detail transaksi lengkap
Support printer thermal

👥 Role Pengguna
🔐 Administrator

Manajemen produk & kategori
Manajemen pengguna
Akses laporan lengkap
Konfigurasi sistem

👨‍💼 Kasir

Proses transaksi
Scan produk
Pembayaran
Cetak struk
Riwayat transaksi

🧱 Arsitektur Sistem

Project menggunakan Layered Architecture:

src/
 ├── main        → Entry point aplikasi
 ├── database    → Koneksi database
 ├── models      → Entity / POJO
 ├── dao         → Data Access Object
 ├── gui         → Interface Java Swing
 └── utils       → Helper & utilities
Layer System

Model Layer → Representasi data
DAO Layer → Akses database
GUI Layer → Interface pengguna
Utility Layer → Helper functions

🗄️ Struktur Database

Sistem menggunakan 5 entitas utama:

Categories
Products
Users
Transactions
Transaction Details

Relasi utama:

1 kategori → banyak produk
1 transaksi → banyak detail transaksi
1 kasir → banyak transaksi
Database telah dinormalisasi hingga 3NF.

⚙️ Teknologi yang Digunakan

Java
Java Swing GUI
JDBC
MySQL Database
DAO Pattern
MVC / Layered Architecture
BCrypt Password Hashing

💻 Cara Instalasi & Menjalankan
1. Clone Repository
git clone https://github.com/username/repository-name.git

2. Setup Database
Buat database MySQL
Import struktur tabel
Konfigurasi koneksi pada:
DatabaseConnection.java
Contoh konfigurasi:
jdbc:mysql://localhost:3306/pos_system

3. Jalankan Project
Buka project di IDE Java
Jalankan class Main

📷 Tampilan Sistem

Login Form
Dashboard Transaksi
Dashboard Produk
CRUD Produk
Laporan Penjualan

📖 Konsep yang Dipelajari
Project ini mengimplementasikan:
Object-Oriented Programming
Encapsulation
Polymorphism
DAO Pattern
UML Modeling
Database Design
Transaction Management
GUI Programming

🔒 Keamanan Sistem

Password hashing (BCrypt)
Role-based access
Validasi input
Transaction rollback database

🔮 Pengembangan Selanjutnya

Manajemen supplier
Membership / loyalty system
Integrasi payment gateway
Backup database otomatis
Mobile POS
Audit log aktivitas

👨‍💻 Author

Nama: Islah Abdul Ghoffar
NIM : 24131310057
Universitas : Universitas Tangerang Raya
Project: Sistem POS Java

⭐ Ebook
https://ebook.webiot.id/ebooks/buku-panduan-sistem-kasir

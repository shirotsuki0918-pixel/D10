# Drone Delivery Management System (Tema D10)

Aplikasi simulasi manajemen pengiriman paket berbasis drone yang dikembangkan menggunakan bahasa pemrograman Java dengan pendekatan Object-Oriented Analysis (OOA), Object-Oriented Design (OOD), dan Object-Oriented Programming (OOP).

## Anggota Kelompok
- **Ramadhan Adicahya Firdaus** (257006111141)
- **Naysa Sri Izati** (257006111142)
- **Ridhiya Syarahani Nadzra** (257006111145)

## Struktur Folder
- `src/drone/exception/` : Hierarki custom exception (`PengirimanException`, dll.)
- `src/drone/model/` : Kelas domain (`Drone`, `StandardDrone`, `HeavyCargoDrone`, `Paket`, `Pelanggan`, `Pengiriman`, `Gangguan`)
- `src/drone/service/` : Logika bisnis dan persistensi CSV (`ManajerArmada`, `FileStorageManager`)
- `src/drone/web/` : Pengendali HTTP lokal (`ApiController`)
- `src/drone/app/` : Titik masuk aplikasi (`MainApp`)
- `web/` : Antarmuka pengguna berbasis web (`index.html`)
- `data/` : Penyimpanan data persisten (`drone.csv` dan `riwayat.csv`)

## Cara Menjalankan Aplikasi
1. Buka terminal/PowerShell di folder root proyek.
2. Kompilasi seluruh kode sumber Java:
   ```bash
   javac -d out src/drone/exception/*.java src/drone/model/*.java src/drone/service/*.java src/drone/web/*.java src/drone/app/*.java

3. Jalankan server aplikasi:
  ``java -cp out drone.app.MainApp``

4. Buka browser dan akses http://localhost:8080.

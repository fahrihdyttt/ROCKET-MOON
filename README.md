# Space Mission: Moon Landing (JavaFX Game)

Game 2D berbasis JavaFX dengan konsep roket meluncur menghindari asteroid selama mungkin. Game berjalan tanpa batas skor dan makin lama makin sulit.

## Fitur Game
- Main Menu & Layar Game Over
- Input username, tombol Restart, dan Leaderboard (Top 10) tersimpan di MySQL
- Kesulitan naik bertahap (asteroid makin sering & makin cepat)
- Animasi semburan api roket (*Thruster Particles*)
- Efek ledakan partikel (*Explosion FX*) saat tabrakan
- Struktur modular OOP & siap dimainkan via Maven JavaFX Plugin

## Cara menjalankan project via Terminal/CMD:
```bash
mvn javafx:run
```

## Setup database (MySQL / MariaDB)
1. Jalankan MySQL (mis. lewat XAMPP). Default koneksi: `localhost:3306`, user `root`, password kosong.
2. Database `rocket_game` dan tabel `players` serta `game_history` dibuat otomatis saat game pertama kali menyimpan skor
   (atau jalankan manual `database/schema.sql`).
3. Kalau konfigurasimu berbeda, set environment variable `ROCKET_DB_HOST`, `ROCKET_DB_PORT`,
   `ROCKET_DB_NAME`, `ROCKET_DB_USER`, `ROCKET_DB_PASS`.

Kalau database tidak menyala, game tetap bisa dimainkan; skor hanya tidak tersimpan.

## Kontrol
- `A` / `D` atau panah kiri/kanan: gerak roket
- `ENTER`: mulai, `R`: restart setelah game over, `Q`: keluar game (di menu/game over), `ESC`: kembali dari leaderboard
- Semua tombol juga bisa diklik dengan mouse

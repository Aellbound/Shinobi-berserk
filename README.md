# Berserk Shinobi

Mod Fabric untuk Minecraft Java Edition 26.3. Ada dua mode: **Human** (normal) dan **Berserk**.
Semua skill cuma bisa dipakai di mode Berserk.

## Tombol (bisa diganti di Options > Controls > Key Binds > Berserk Shinobi)

| Tombol | Fungsi |
|--------|--------|
| R | Toggle mode Human / Berserk (tetap tersimpan setelah relog) |
| V | Mist Raven |
| G (tahan) | Tembus tembok |
| Z | Bikin portal |
| B | Mortal Draw |

## Skill

- **Mist Raven**: kamu jadi kabut dan gagak, kebal damage sebentar, lalu loncat ke arah pandang (maks 9 blok, berhenti sebelum tembok).
- **Tembus tembok**: tahan tombol, kamu bisa jalan menembus blok. Lompat = naik, jongkok = turun. Maksimal 8 detik, lalu cooldown. Kalau dilepas di dalam blok, kamu otomatis dipindah ke ruang kosong terdekat.
- **Portal**: pemakaian pertama bikin portal A di titik yang kamu lihat, pemakaian kedua bikin portal B. Pemain, mob, dan item yang masuk satu portal keluar di portal satunya. Portal hilang setelah 30 detik.
- **Mortal Draw**: tarik napas sebentar (partikel berkumpul), lalu gelombang tebasan melesat lurus ke depan dan melukai semua yang dilewati. Tanpa ayunan pedang dan ga perlu pegang pedang.

Semua angka (cooldown, jarak, damage, durasi) ada di `src/main/java/com/berserkshinobi/BerserkConfig.java`.

## Cara build

1. Install **JDK 25**.
2. Di folder ini jalankan:
   - Windows: `gradlew.bat build`
   - Linux/Mac: `./gradlew build`
3. Hasilnya ada di `build/libs/berserk-shinobi-1.0.0.jar` (bukan yang `-sources`).
4. Taruh jar itu di folder `mods` bareng **Fabric Loader 0.19.5+** dan **Fabric API untuk 26.3**.

Kalau Gradle bilang versi dependency ga ketemu, cek angka terbaru buat 26.3 di https://fabricmc.net/develop dan ganti di `gradle.properties`.

## Penting

Kode ini ditulis tanpa bisa di-compile atau dites di game (belum ada Minecraft 26.3 di tempat penulisannya), jadi kemungkinan ada error kecil di nama class atau method. Kalau `gradlew build` gagal, kirim pesan error-nya apa adanya, nanti diperbaiki.
Titik yang paling mungkin perlu penyesuaian:

- `util/Fx.java`: nama partikel dan suara
- `util/Msg.java`: `sendOverlayMessage` (pesan di atas hotbar)
- `mixin/LivingEntityMixin.java`: tembus tembok dan kebal Mist Raven
- `client/BerserkShinobiClient.java`: nama field tombol lompat/jongkok

Teleport sengaja lewat command `/tp` bawaan (lewat `util/Teleporter.java`) karena API teleport di kode sering berubah antar versi.

## Build tanpa install apa-apa (lewat GitHub)

1. Bikin repo baru di github.com, lalu upload semua isi folder ini (termasuk folder `.github`).
2. Buka tab **Actions**. Build jalan otomatis setelah upload, atau klik **Build mod** lalu **Run workflow**.
3. Tunggu sampai centang hijau, buka run-nya, lalu download artifact **berserk-shinobi-jar** di bagian bawah.
4. Ekstrak zip artifact itu, ambil file `.jar` di dalamnya, taruh di folder `mods`.

Kalau build gagal (X merah), buka log langkah **Build**, copy pesan error-nya, dan kirim ke sini.

## Model (`com.unpri.charactermanager.model`)

Lapisan Model bertanggung jawab penuh atas struktur data inti dan penegakan aturan bisnis (validasi domain) secara mandiri tanpa ketergantungan pada komponen antarmuka pengguna (`javafx` maupun `javax.swing`).

### 1. `CharacterType` (Enum)
Mendefinisikan kategori *role* yang valid untuk sebuah karakter:
* `WARRIOR`, `MAGE`, `ARCHER`, `HEALER`, `MARLIN`.

### 2. `Character` (Entity)
Merepresentasikan data satu karakter beserta invarian bisnisnya:
* **Atribut:** `id` (`int`), `name` (`String`), `type` (`CharacterType`), `level` (`int`), `hitPoints` (`int`), `attackPower` (`int`), `mana` (`int`).
* **Aturan Validasi:**
  * `name` tidak boleh `null` atau kosong (otomatis di-*trim*), serta tidak boleh menggunakan nama sistem (`admin`, `system`, `gm`, *case-insensitive*).
  * `type` tidak boleh `null`.
  * `level` harus berada dalam rentang `1` hingga `99`. Khusus role `MAGE`, batas maksimal `level` adalah `60`.
  * `mana` tidak boleh bernilai negatif (nilai negatif akan ditolak tanpa mengubah state).
* **Kalkulasi Otomatis:**
  * `hitPoints` dasar dihitung dengan rumus `100 + (level * 10)`.
  * `attackPower` dasar dihitung dengan rumus `10 + (level * 5)`.
  * Pemanggilan `setLevel(int)` otomatis memperbarui ulang `hitPoints` dan `attackPower`.
* **Kesetaraan (`equals` & `hashCode`):** Dua objek `Character` dianggap sama jika memiliki `name` yang identik (*case-insensitive*).

### 3. `CharacterManager` (Collection & Aggregate Operations)
Mengelola koleksi objek `Character` di dalam memori:
* **Kapasitas:** Maksimal menampung `20` karakter (`MAX_CHARACTERS = 20`). Penambahan melebihi batas akan melempar `IllegalArgumentException`.
* **Keunikan Data:** Menolak penambahan karakter jika `name` sudah terdaftar (*case-insensitive*) dan mengembalikan `false`.
* **Operasi Kueri & Agregasi:**
  * `findByName(String)` & `findByType(CharacterType)`: Mencari karakter berdasarkan nama atau memfilter berdasarkan *role*.
  * `findStrongest()`: Mengembalikan karakter dengan `attackPower` tertinggi, atau `null` jika daftar kosong.
  * `getAverageLevel()`: Menghitung rata-rata `level` seluruh karakter dalam daftar; mengembalikan `0` apabila daftar karakter kosong.

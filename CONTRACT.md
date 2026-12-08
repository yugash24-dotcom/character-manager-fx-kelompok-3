## Model (`com.unpri.charactermanager.model`)

<<<<<<< HEAD
Lapisan Model bertanggung jawab penuh atas struktur data inti dan penegakan aturan bisnis (validasi domain) secara mandiri tanpa ketergantungan pada komponen antarmuka pengguna (`javafx` maupun `javax.swing`).
=======
Lapisan Model bertanggung jawab penuh atas struktur data inti dan penegakan aturan bisnis (validasi domain) secara mandiri tanpa k# CONTRACT — Character Manager v0.7

## 1. Model (milik: [Nama Model Manager])
Package: com.unpri.charactermanager.model

| Class            | Anggota yang dipakai Controller                              |
|------------------|--------------------------------------------------------------|
| Character        | new Character(name, type, level) -> IllegalArgumentException |
|                  | jika nama kosong / type null / level di luar 1-99            |
|                  | getName(), getType(), getLevel(), getHitPoints(),            |
|                  | getAttackPower()                                             |
| CharacterType    | enum (sama persis dengan v0.6)                               |
| CharacterManager | boolean addCharacter(Character)  (false jika duplikat)       |
|                  | ArrayList getAllCharacters()  (salinan)                      |
|                  | int getTotalCharacters()                                     |
|                  | boolean isNameTaken(String)                                  |
|                  | double getAverageLevel()  (0 bila kosong)                    |

Kebutuhan Controller -> method Model (hanya ini yang dipakai):
| Kebutuhan                    | Method                              |
|------------------------------|-------------------------------------|
| Tolak nama dobel             | isNameTaken(name)                   |
| Buat karakter dari input     | new Character(name, type, level)    |
| Simpan                       | addCharacter(c)                     |
| Gambar kartu                 | getAllCharacters() + getter Character |
| Bar status: jumlah           | getTotalCharacters()                |
| Bar status: rata-rata level  | getAverageLevel()                   |

Aturan: model TIDAK mengimpor javafx.* maupun javax.swing.*.
Model v0.6 tidak diubah, kecuali menambah getAverageLevel() bila belum ada.

## 2. View / FXML (milik: [Nama View Manager])
Berkas: src/main/resources/com/unpri/charactermanager/view/CharacterView.fxml
fx:controller = com.unpri.charactermanager.view.CharacterController

| fx:id          | Tipe node  | Fungsi                                  |
|----------------|------------|-----------------------------------------|
| nameField      | TextField  | Input nama (onAction = #handleSave)     |
| typeCombo      | ComboBox   | Pilihan CharacterType                   |
| levelSpinner   | Spinner    | Input level                             |
| messageLabel   | Label      | Pesan error / sukses                    |
| cardsBox       | VBox       | Wadah kartu karakter                    |
| countLabel     | Label      | Jumlah karakter                         |
| avgLevelLabel  | Label      | Rata-rata level                         |
| statusLabel    | Label      | Ringkasan status di bar bawah           |

| Tombol | onAction       |
|--------|----------------|
| Simpan | #handleSave    |
| Reset  | #handleReset   |

## 3. Controller (milik: [Nama Controller Manager])
Class: com.unpri.charactermanager.view.CharacterController

| Method                           | Keterangan                                   |
|----------------------------------|----------------------------------------------|
| initialize()                     | Isi typeCombo, atur Spinner                  |
| setManager(CharacterManager)     | Dipanggil oleh CharacterManagerApp           |
| handleSave()                     | Baca input -> Model -> refreshList()         |
| handleReset()                    | Kosongkan input dan pesan                    |
| refreshList()                    | Bangun ulang kartu + countLabel + avgLevelLabel |

## 4. Aturan Perubahan
- Mengubah nama fx:id / method WAJIB lewat PR yang di-approve ketiga anggota.
- PR yang mengubah kontrak diberi label "contract".etergantungan pada komponen antarmuka pengguna (`javafx` maupun `javax.swing`).
>>>>>>> 0e269d94f0bddebddbf07d9a54cf1e307e978ae7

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
<<<<<<< HEAD
  * `getAverageLevel()`: Menghitung rata-rata `level` seluruh karakter dalam daftar; mengembalikan `0` apabila daftar karakter kosong.
=======
  * `getAverageLevel()`: Menghitung rata-rata `level` seluruh karakter dalam daftar; mengembalikan `0` apabila daftar karakter kosong.
>>>>>>> 0e269d94f0bddebddbf07d9a54cf1e307e978ae7

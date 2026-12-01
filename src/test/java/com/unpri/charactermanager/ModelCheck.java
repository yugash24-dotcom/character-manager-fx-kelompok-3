package com.unpri.charactermanager;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

public class ModelCheck {

    public static void main(String[] args) {
        System.out.println("=== Memulai Pengujian Lapisan Model ===");

        // 1. Pemeriksaan pembuatan karakter valid & kalkulasi HP/Attack dasar
        Character c1 = new Character("  Arthur  ", CharacterType.WARRIOR, 10);
        if (!c1.getName().equals("Arthur") || c1.getHitPoints() != 200 || c1.getAttackPower() != 60) {
            throw new AssertionError("Gagal Check 1: Nama atau kalkulasi stat dasar tidak sesuai!");
        }
        System.out.println("[PASS] Check 1: Pembuatan karakter valid & kalkulasi stat.");

        // 2. Pemeriksaan validasi nama terlarang ("admin", "system", "gm")
        boolean caughtReservedName = false;
        try {
            new Character("AdMiN", CharacterType.ARCHER, 5);
        } catch (IllegalArgumentException e) {
            caughtReservedName = true;
        }
        if (!caughtReservedName) {
            throw new AssertionError("Gagal Check 2: Nama terlarang 'AdMiN' seharusnya ditolak!");
        }
        System.out.println("[PASS] Check 2: Validasi nama sistem yang dicadangkan.");

        // 3. Pemeriksaan aturan khusus MAGE (maksimal level 60)
        boolean caughtMageOverLevel = false;
        try {
            new Character("Merlin", CharacterType.MAGE, 61);
        } catch (IllegalArgumentException e) {
            caughtMageOverLevel = true;
        }
        if (!caughtMageOverLevel) {
            throw new AssertionError("Gagal Check 3: MAGE dengan level > 60 seharusnya ditolak!");
        }
        System.out.println("[PASS] Check 3: Batas level maksimal untuk role MAGE (60).");

        // 4. Pemeriksaan getAverageLevel() saat daftar karakter kosong (harus 0)
        CharacterManager manager = new CharacterManager();
        if (manager.getAverageLevel() != 0.0) {
            throw new AssertionError("Gagal Check 4: getAverageLevel() saat kosong harus bernilai 0!");
        }
        System.out.println("[PASS] Check 4: getAverageLevel() mengembalikan 0 saat kosong.");

        // 5. Pemeriksaan penambahan karakter & penolakan duplikat nama (case-insensitive)
        boolean addedFirst = manager.addCharacter(c1);
        boolean addedDuplicate = manager.addCharacter(new Character("arthur", CharacterType.MAGE, 20));
        if (!addedFirst || addedDuplicate || manager.getTotalCharacters() != 1) {
            throw new AssertionError("Gagal Check 5: Duplikat nama seharusnya gagal ditambahkan!");
        }
        System.out.println("[PASS] Check 5: Penambahan karakter dan pencegahan duplikat nama.");

        // 6. Pemeriksaan kalkulasi getAverageLevel() & findStrongest() saat berisi data
        Character c2 = new Character("Legolas", CharacterType.ARCHER, 20); // ATK = 110
        Character c3 = new Character("Lancelot", CharacterType.WARRIOR, 30); // ATK = 160
        manager.addCharacter(c2);
        manager.addCharacter(c3);

        // Rata-rata level: (10 + 20 + 30) / 3 = 20.0
        if (manager.getAverageLevel() != 20.0) {
            throw new AssertionError("Gagal Check 6: Rata-rata level seharusnya 20.0!");
        }
        if (manager.findStrongest() != c3) {
            throw new AssertionError("Gagal Check 6: Karakter terkuat seharusnya Lancelot!");
        }
        System.out.println("[PASS] Check 6: Kalkulasi rata-rata level dan pencarian karakter terkuat.");

        // 7. Pemeriksaan kapasitas maksimal CharacterManager (MAX_CHARACTERS = 20)
        CharacterManager fullManager = new CharacterManager();
        for (int i = 1; i <= CharacterManager.MAX_CHARACTERS; i++) {
            fullManager.addCharacter(new Character("Hero" + i, CharacterType.HEALER, 1));
        }
        boolean caughtMaxCapacity = false;
        try {
            fullManager.addCharacter(new Character("Hero21", CharacterType.MARLIN, 1));
        } catch (IllegalArgumentException e) {
            caughtMaxCapacity = true;
        }
        if (!caughtMaxCapacity) {
            throw new AssertionError("Gagal Check 7: Penambahan melebihi 20 karakter seharusnya melempar exception!");
        }
        System.out.println("[PASS] Check 7: Batas kapasitas maksimal (20 karakter).");

        // 8. Pemeriksaan penghapusan karakter
        boolean removed = manager.removeCharacter("LEGOLAS");
        if (!removed || manager.getTotalCharacters() != 2 || manager.findByName("Legolas") != null) {
            throw new AssertionError("Gagal Check 8: Karakter gagal dihapus dengan benar!");
        }
        System.out.println("[PASS] Check 8: Penghapusan karakter berdasarkan nama.");

        System.out.println("=== Semua Pemeriksaan Model Berhasil! ===");
    }
}

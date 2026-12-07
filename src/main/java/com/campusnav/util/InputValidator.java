package com.campusnav.util;

import com.campusnav.exception.DataTidakValidException;
import com.campusnav.model.Lokasi;
import java.util.Scanner;

/**
 * Utilitas pembacaan input terminal yang aman agar kesalahan ketik pengguna
 * (misalnya huruf pada pilihan angka) tidak menghentikan aplikasi.
 */
public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Membaca bilangan bulat dalam rentang tertentu dan mengulang prompt jika input tidak valid.
     *
     * @param prompt teks ajakan input
     * @param min    batas bawah inklusif
     * @param max    batas atas inklusif
     * @return angka valid dalam rentang {@code [min, max]}
     */
    public int bacaAngka(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String baris = scanner.nextLine().trim();
            try {
                int angka = Integer.parseInt(baris);
                if (angka < min || angka > max) {
                    System.out.printf("Nilai harus antara %d dan %d.%n", min, max);
                    continue;
                }
                return angka;
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka. Silakan coba lagi.");
            }
        }
    }

    /**
     * Membaca teks wajib (tidak boleh kosong).
     *
     * @param prompt teks ajakan input
     * @return string yang sudah di-trim
     */
    public String bacaTeksTidakKosong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String nilai = scanner.nextLine().trim();
            if (!nilai.isEmpty()) {
                return nilai;
            }
            System.out.println("Input tidak boleh kosong.");
        }
    }

    /**
     * Membaca teks opsional (boleh dikosongkan dengan menekan Enter).
     *
     * @param prompt teks ajakan input
     * @return string hasil trim (bisa kosong)
     */
    public String bacaTeksOpsional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Membaca ID atom yang valid untuk sinkronisasi Java-Prolog.
     *
     * @param prompt teks ajakan input
     * @return ID atom valid
     */
    public String bacaAtomId(String prompt) {
        while (true) {
            System.out.print(prompt);
            String nilai = scanner.nextLine().trim();
            try {
                return Lokasi.validasiAtomId(nilai, "ID");
            } catch (DataTidakValidException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Membaca konfirmasi Ya/Tidak dari pengguna.
     *
     * @param prompt teks pertanyaan
     * @return {@code true} untuk y/ya, {@code false} untuk n/t/tidak
     */
    public boolean bacaYaTidak(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String nilai = scanner.nextLine().trim().toLowerCase();
            if (nilai.equals("y") || nilai.equals("ya")) {
                return true;
            }
            if (nilai.equals("n") || nilai.equals("t") || nilai.equals("tidak")) {
                return false;
            }
            System.out.println("Masukkan 'y' atau 'n'.");
        }
    }
}

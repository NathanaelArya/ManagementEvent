import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class menu {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int menu = -1;
        do {
            System.out.println("1. Display Event List\n2. Add New Event\n3. Book Ticket\n4. View Booking Data\n5.Booking Statistics\n6. Check Event Availability\n0. Exit Program");
            System.out.print("Masukkan Pilihan: ");

            if (input.hasNextInt()) {
                menu = input.nextInt();
                if (menu>=0 && menu<=6){
                    switch (menu) {
                        case 1:
                            displayEventList();
                            break;
                        case 2:
                            addNewEvent(input);
                            break;
                        case 0:
                            System.out.println("Program selesai. Terima kasih!");
                            break;
                        default:
                            System.out.println("Fitur menu " + menu + " belum dibuat.");
                            break;
                    }
                    if (menu!=0 && menu>0 && menu<=6){
                        stopper();
                    }
                } else {
                    System.out.println("-".repeat(40));
                    System.out.println("Pilihan Diluar Kriteria");
                    System.out.println("-".repeat(40) + "\n");
                }
            } else {
                System.out.println("-".repeat(40));
                System.out.println("Pilihan tidak valid!!!");
                System.out.println("-".repeat(40) + "\n");
                input.next();
            }

        } while (menu != 0);
    }

    private static final String EVENT_FILE = "events.txt";
    private static final String ADMIN_PASSWORD = "Nathan_Pemuja_Crypto";

    public static void stopper() {
        Scanner input = new Scanner(System.in);
        String stopper = input.nextLine();

        System.out.println("\n".repeat(100));
    }

    public static void displayEventList() {
        File file = new File(EVENT_FILE);

        System.out.println("\n" + "=".repeat(60));
        System.out.println("                     DAFTAR EVENT");
        System.out.println("=".repeat(60));

        if (!file.exists()) {
            System.out.println("File '" + EVENT_FILE + "' belum ditemukan.");
            System.out.println("=".repeat(60) + "\n");
            return;
        }

        int nomor = 1;
        boolean adaData = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            System.out.printf("%-4s %-28s %-14s %-10s%n", "No", "Nama Event", "Harga", "Kuota");
            System.out.println("-".repeat(60));

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length != 3) {
                    System.out.println("Format baris tidak sesuai (dilewati): " + line);
                    continue;
                }

                String namaEvent = parts[0].trim();
                int harga = Integer.parseInt(parts[1].trim());
                int kuota = Integer.parseInt(parts[2].trim());

                System.out.printf("%-4d %-28s Rp %-11d %-10d%n", nomor++, namaEvent, harga, kuota);
                adaData = true;
            }

            if (!adaData) {
                System.out.println("Belum ada event di dalam file.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Harga atau kuota di file harus berupa angka.");
        } catch (IOException e) {
            System.out.println("Terjadi kesalahan saat membaca file: " + e.getMessage());
        }

        System.out.println("=".repeat(60) + "\n");
    }

    public static void addNewEvent(Scanner input) {
        input.nextLine(); // bersihkan sisa newline setelah input.nextInt()

        System.out.println("\n" + "=".repeat(50));
        System.out.println("               TAMBAH EVENT BARU");
        System.out.println("=".repeat(50));

        System.out.print("Masukkan Nama Event : ");
        String namaEvent = input.nextLine().trim();

        System.out.print("Masukkan Harga Tiket: ");
        if (!input.hasNextInt()) {
            System.out.println("Gagal tambah event: Harga tiket harus berupa angka.");
            input.next(); // buang input non-angka
            input.nextLine(); // bersihkan sisa baris agar stopper() tidak terlewat
            System.out.println("=".repeat(50) + "\n");
            return;
        }
        int harga = input.nextInt();

        System.out.print("Masukkan Kuota Tiket: ");
        if (!input.hasNextInt()) {
            System.out.println("Gagal tambah event: Kuota tiket harus berupa angka.");
            input.next(); // buang input non-angka
            input.nextLine(); // bersihkan sisa baris agar stopper() tidak terlewat
            System.out.println("=".repeat(50) + "\n");
            return;
        }
        int kuota = input.nextInt();
        input.nextLine(); // bersihkan sisa newline sebelum baca password

        System.out.print("Masukkan Kata Sandi Pengelola: ");
        String password = input.nextLine();

        if (!ADMIN_PASSWORD.equals(password)) {
            System.out.println("\nGagal tambah event: Kata sandi pengelola salah!");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        if (namaEvent.isEmpty() || harga < 0 || kuota < 0) {
            System.out.println("\nGagal tambah event: Nama event tidak boleh kosong, dan harga/kuota tidak boleh negatif.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        // Hindari karakter ';' di nama event agar format database tetap aman
        String cleanNamaEvent = namaEvent.replace(";", "-");
        String dataBaris = cleanNamaEvent + ";" + harga + ";" + kuota;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EVENT_FILE, true))) {
            writer.write(dataBaris);
            writer.newLine();
            System.out.println("\nBerhasil tambah event: " + cleanNamaEvent + " (Rp " + harga + ", Kuota: " + kuota + ")");
        } catch (IOException e) {
            System.out.println("\nGagal tambah event: Terjadi kesalahan saat menyimpan ke file (" + e.getMessage() + ")");
        }

        System.out.println("=".repeat(50) + "\n");
    }
}
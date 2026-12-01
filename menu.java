import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Comparator;

public class menu {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int menu = -1;
        do {
            System.out.println("1. Display Event List\n2. Add New Event\n3. Delete Event\n4. Book Ticket\n5. View Booking Data\n6. Booking Statistics\n7. Check Event Availability\n0. Exit Program");
            System.out.print("Masukkan Pilihan: ");

            if (input.hasNextInt()) {
                menu = input.nextInt();
                if (menu>=0 && menu<=7){
                    switch (menu) {
                        case 1:
                            displayEventList();
                            break;
                        case 2:
                            addNewEvent(input);
                            break;
                        case 3:
                            deleteEvent(input);
                            break;
                        case 4:
                            bookTicket(input);
                            break;
                        case 5:
                            viewBookingData();
                            break;
                        case 6:
                            bookingStatistics();
                            break;
                        case 7:
                            checkEventAvailability();
                            break;
                        case 0:
                            System.out.println("Program selesai. Terima kasih!");
                            break;
                        default:
                            System.out.println("Fitur menu " + menu + " belum dibuat.");
                            break;
                    }
                    if (menu!=0){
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
    private static final String BOOKING_FILE = "bookings.txt";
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

        File file = new File(EVENT_FILE);
        boolean perluBarisBaru = file.exists() && file.length() > 0;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (perluBarisBaru) {
                writer.newLine();
            }
            writer.write(dataBaris);
            writer.newLine();
            System.out.println("\nBerhasil tambah event: " + cleanNamaEvent + " (Rp " + harga + ", Kuota: " + kuota + ")");
        } catch (IOException e) {
            System.out.println("\nGagal tambah event: Terjadi kesalahan saat menyimpan ke file (" + e.getMessage() + ")");
        }

        System.out.println("=".repeat(50) + "\n");
    }

    public static void deleteEvent(Scanner input) {
        File file = new File(EVENT_FILE);

        displayEventList();

        if (!file.exists()) {
            return;
        }

        List<String> validLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split(";");
                if (parts.length == 3) {
                    validLines.add(trimmed);
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal menghapus event: Terjadi kesalahan saat membaca file (" + e.getMessage() + ")");
            return;
        }

        if (validLines.isEmpty()) {
            return;
        }

        System.out.print("Masukkan nomor event yang ingin dihapus (0 untuk batal): ");
        if (!input.hasNextInt()) {
            System.out.println("Gagal menghapus event: Input nomor event harus berupa angka.");
            input.next();
            input.nextLine();
            return;
        }
        int nomorPilihan = input.nextInt();
        input.nextLine(); // bersihkan sisa newline sebelum baca password

        if (nomorPilihan == 0) {
            System.out.println("Penghapusan event dibatalkan.");
            return;
        }

        if (nomorPilihan < 1 || nomorPilihan > validLines.size()) {
            System.out.println("Gagal menghapus event: Nomor event tidak ditemukan.");
            return;
        }

        System.out.print("Masukkan Kata Sandi Pengelola: ");
        String password = input.nextLine();

        if (!ADMIN_PASSWORD.equals(password)) {
            System.out.println("Gagal menghapus event: Kata sandi pengelola salah!");
            return;
        }

        String removedLine = validLines.remove(nomorPilihan - 1);
        String namaDihapus = removedLine.split(";")[0].trim();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (String eventLine : validLines) {
                writer.write(eventLine);
                writer.newLine();
            }
            System.out.println("Berhasil menghapus event: " + namaDihapus);
        } catch (IOException e) {
            System.out.println("Gagal menghapus event: Terjadi kesalahan saat menyimpan perubahan (" + e.getMessage() + ")");
        }
    }

    public static void bookTicket(Scanner input) {
        File file = new File(EVENT_FILE);

        displayEventList();

        if (!file.exists()) {
            return;
        }

        List<String> eventLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split(";");
                if (parts.length == 3) {
                    Integer.parseInt(parts[1].trim());
                    Integer.parseInt(parts[2].trim());
                    eventLines.add(trimmed);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Format harga atau kuota di file tidak valid.");
            return;
        } catch (IOException e) {
            System.out.println("Gagal memproses booking: " + e.getMessage());
            return;
        }

        if (eventLines.isEmpty()) {
            return;
        }

        System.out.println("\n" + "=".repeat(50));
        System.out.println("                  BOOKING TIKET");
        System.out.println("=".repeat(50));

        System.out.print("Masukkan Nomor Event (0 untuk batal): ");
        if (!input.hasNextInt()) {
            System.out.println("Booking gagal: Nomor event harus berupa angka.");
            input.next();
            input.nextLine();
            System.out.println("=".repeat(50) + "\n");
            return;
        }
        int nomorEvent = input.nextInt();
        input.nextLine(); // bersihkan newline

        if (nomorEvent == 0) {
            System.out.println("Booking dibatalkan.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        if (nomorEvent < 1 || nomorEvent > eventLines.size()) {
            System.out.println("Booking gagal: Nomor event tidak ditemukan.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        String[] selectedParts = eventLines.get(nomorEvent - 1).split(";");
        String namaEvent = selectedParts[0].trim();
        int harga = Integer.parseInt(selectedParts[1].trim());
        int kuotaTersedia = Integer.parseInt(selectedParts[2].trim());

        if (kuotaTersedia <= 0) {
            System.out.println("Booking gagal: Kuota untuk '" + namaEvent + "' sudah habis.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        System.out.print("Masukkan Nama Pembeli: ");
        String namaPembeli = input.nextLine().trim().replace(";", "-");
        if (namaPembeli.isEmpty()) {
            System.out.println("Booking gagal: Nama pembeli tidak boleh kosong.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        System.out.print("Masukkan Jumlah Tiket (Maks. " + kuotaTersedia + "): ");
        if (!input.hasNextInt()) {
            System.out.println("Booking gagal: Jumlah tiket harus berupa angka.");
            input.next();
            input.nextLine();
            System.out.println("=".repeat(50) + "\n");
            return;
        }
        int jumlahTiket = input.nextInt();
        input.nextLine(); // bersihkan newline agar stopper() tidak terlewat

        if (jumlahTiket <= 0) {
            System.out.println("Booking gagal: Jumlah tiket minimal 1.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        if (jumlahTiket > kuotaTersedia) {
            System.out.println("Booking gagal: Kuota tidak mencukupi (tersisa " + kuotaTersedia + " tiket).");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        int sisaKuota = kuotaTersedia - jumlahTiket;
        long totalBayar = (long) harga * jumlahTiket;

        // Update kuota event di list lalu tulis ulang ke events.txt
        eventLines.set(nomorEvent - 1, namaEvent + ";" + harga + ";" + sisaKuota);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (String ev : eventLines) {
                writer.write(ev);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Booking gagal: Gagal memperbarui kuota event (" + e.getMessage() + ")");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        // Simpan data booking ke bookings.txt untuk fitur berikutnya
        File bookingFile = new File(BOOKING_FILE);
        boolean perluBarisBaru = bookingFile.exists() && bookingFile.length() > 0;
        String bookingRecord = namaPembeli + ";" + namaEvent + ";" + jumlahTiket + ";" + totalBayar;

        try (BufferedWriter bWriter = new BufferedWriter(new FileWriter(bookingFile, true))) {
            if (perluBarisBaru) {
                bWriter.newLine();
            }
            bWriter.write(bookingRecord);
            bWriter.newLine();
        } catch (IOException e) {
            System.out.println("Peringatan: Kuota terupdate, tapi gagal mencatat ke " + BOOKING_FILE);
        }

        System.out.println("\nBooking Berhasil!");
        System.out.println("Nama Pembeli : " + namaPembeli);
        System.out.println("Event        : " + namaEvent);
        System.out.println("Jumlah Tiket : " + jumlahTiket);
        System.out.println("Total Bayar  : Rp " + totalBayar);
        System.out.println("=".repeat(50) + "\n");
    }

    public static void viewBookingData() {
        File bookingFile = new File(BOOKING_FILE);

        System.out.println("\n" + "=".repeat(70));
        System.out.println("                      DATA ISI BOOKINGS.TXT");
        System.out.println("=".repeat(70));

        if (!bookingFile.exists()) {
            System.out.println("File '" + BOOKING_FILE + "' belum ditemukan.");
            System.out.println("=".repeat(70) + "\n");
            return;
        }

        int nomor = 1;
        boolean adaData = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(bookingFile))) {
            String line;
            System.out.printf("%-4s %-18s %-22s %-8s %-14s%n", "No", "Pembeli", "Event", "Tiket", "Total Bayar");
            System.out.println("-".repeat(70));

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = trimmed.split(";");
                if (parts.length < 4) {
                    System.out.println("Format baris tidak sesuai (dilewati): " + trimmed);
                    continue;
                }

                String pembeli = parts[0].trim();
                String event = parts[1].trim();
                int tiket = Integer.parseInt(parts[2].trim());
                long totalBayar = Long.parseLong(parts[3].trim());

                System.out.printf("%-4d %-18s %-22s %-8d Rp %-11d%n", nomor++, pembeli, event, tiket, totalBayar);
                adaData = true;
            }

            if (!adaData) {
                System.out.println("Belum ada data booking di dalam file.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Format angka di '" + BOOKING_FILE + "' tidak valid.");
        } catch (IOException e) {
            System.out.println("Terjadi kesalahan saat membaca '" + BOOKING_FILE + "': " + e.getMessage());
        }

        System.out.println("=".repeat(70) + "\n");
    }

    public static void bookingStatistics() {
        File eventFile = new File(EVENT_FILE);
        File bookingFile = new File(BOOKING_FILE);

        System.out.println("\n" + "=".repeat(50));
        System.out.println("              DATA BOOKING PER EVENT");
        System.out.println("=".repeat(50));

        Map<String, Integer> tiketTerjualMap = new LinkedHashMap<>();

        if (eventFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(eventFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    String[] parts = trimmed.split(";");
                    if (parts.length == 3) {
                        String namaEvent = parts[0].trim();
                        tiketTerjualMap.putIfAbsent(namaEvent, 0);
                    }
                }
            } catch (IOException e) {
                System.out.println("Gagal membaca " + EVENT_FILE + ": " + e.getMessage());
                System.out.println("=".repeat(50) + "\n");
                return;
            }
        }

        if (bookingFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(bookingFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    String[] parts = trimmed.split(";");
                    if (parts.length >= 3) {
                        String namaEvent = parts[1].trim();
                        int jumlahTiket = Integer.parseInt(parts[2].trim());
                        tiketTerjualMap.put(namaEvent, tiketTerjualMap.getOrDefault(namaEvent, 0) + jumlahTiket);
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Format jumlah tiket di " + BOOKING_FILE + " tidak valid.");
                System.out.println("=".repeat(50) + "\n");
                return;
            } catch (IOException e) {
                System.out.println("Gagal membaca " + BOOKING_FILE + ": " + e.getMessage());
                System.out.println("=".repeat(50) + "\n");
                return;
            }
        }

        if (tiketTerjualMap.isEmpty()) {
            System.out.println("Belum ada data event maupun booking.");
            System.out.println("=".repeat(50) + "\n");
            return;
        }

        List sortedList = new ArrayList(tiketTerjualMap.entrySet());
        sortedList.sort(new Comparator() {
            @Override
            public int compare(Object o1, Object o2) {
                Map.Entry e1 = (Map.Entry) o1;
                Map.Entry e2 = (Map.Entry) o2;
                Integer v1 = (Integer) e1.getValue();
                Integer v2 = (Integer) e2.getValue();
                return v2.compareTo(v1);
            }
        });

        int nomor = 1;
        for (Object obj : sortedList) {
            Map.Entry entry = (Map.Entry) obj;
            System.out.println(nomor++ + ". " + entry.getKey() + " : " + entry.getValue() + " tiket");
        }

        System.out.println("=".repeat(50) + "\n");
    }

    public static void checkEventAvailability() {
        File file = new File(EVENT_FILE);

        System.out.println("\n" + "=".repeat(60));
        System.out.println("              CEK KETERSEDIAAN KUOTA EVENT");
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
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = trimmed.split(";");
                if (parts.length != 3) {
                    System.out.println("Format baris tidak sesuai (dilewati): " + trimmed);
                    continue;
                }

                String namaEvent = parts[0].trim();
                int sisaKuota = Integer.parseInt(parts[2].trim());

                String status;
                if (sisaKuota <= 0) {
                    status = "[SOLD OUT]";
                } else if (sisaKuota >= 10 && sisaKuota <= 20) {
                    status = "[MAU HABIS]";
                } else {
                    status = "[TERSEDIA]";
                }

                System.out.println(nomor++ + ". " + namaEvent + " - " + sisaKuota + " tiket " + status);
                adaData = true;
            }

            if (!adaData) {
                System.out.println("Belum ada event di dalam file.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Format kuota di '" + EVENT_FILE + "' harus berupa angka.");
        } catch (IOException e) {
            System.out.println("Terjadi kesalahan saat membaca '" + EVENT_FILE + "': " + e.getMessage());
        }

        System.out.println("=".repeat(60) + "\n");
    }
}
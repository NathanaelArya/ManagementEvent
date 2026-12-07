import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

// [PERBAIKAN] Nama class diawali huruf besar sesuai konvensi Java (file harus bernama Menu.java)
public class Menu {
    // Konstanta untuk nama file database teks, kata sandi admin, dan batas maksimal kapasitas array
    private static final String EVENT_FILE = "events.txt";
    private static final String BOOKING_FILE = "bookings.txt";
    private static final String ADMIN_PASSWORD = "Nathan_Pemuja_Crypto";
    private static final int MAX_DATA = 100;
    // [PERBAIKAN] Batas percobaan memasukkan kata sandi pengelola
    private static final int MAX_PERCOBAAN_PASSWORD = 3;

    // Array 1D paralel untuk menyimpan data event di memori selama program berjalan
    // Indeks yang sama pada kelima array ini merepresentasikan satu kesatuan data event
    static String[] idEventArr = new String[MAX_DATA];
    static String[] namaEventArr = new String[MAX_DATA];
    static int[] hargaArr = new int[MAX_DATA];
    static int[] totalKuotaArr = new int[MAX_DATA];
    static int[] tiketTerjualArr = new int[MAX_DATA];
    static int jumlahEvent = 0; // Menyimpan jumlah data event yang aktif saat ini

    // Array 1D paralel untuk menyimpan riwayat transaksi pemesanan (booking) tiket
    static String[] pembeliArr = new String[MAX_DATA];
    // [PERBAIKAN] Array ini sekarang menyimpan ID Event (bukan nama) agar booking terhubung ke event yang benar
    static String[] eventBookingArr = new String[MAX_DATA];
    static int[] jumlahTiketBookingArr = new int[MAX_DATA];
    static long[] totalBayarArr = new long[MAX_DATA];
    static int jumlahBooking = 0; // Menyimpan jumlah data booking yang aktif saat ini

    public static void main(String[] args) {
        // Tahap awal: membaca data dari file .txt ke dalam Array 1D sebelum menu ditampilkan
        muatDataEventKeArray();
        muatDataBookingKeArray();

        Scanner input = new Scanner(System.in);
        int pilihan = -1;

        // Perulangan utama (do-while) agar menu terus berjalan sampai pengguna memilih 0 (Exit)
        do {
            System.out.println("\n=== SISTEM MANAJEMEN EVENT ===");
            System.out.println("1. Display Event List\n2. Add New Event\n3. Delete Event\n4. Book Ticket\n5. View Booking Data\n6. Booking Statistics\n7. Check Event Availability\n0. Exit Program");
            System.out.print("Masukkan Pilihan: ");

            // [PERBAIKAN] Validasi input menu: baca satu baris penuh lalu parse, sehingga sisa
            // karakter (cth: "3 abc") tidak tertinggal di buffer Scanner
            try {
                pilihan = Integer.parseInt(input.nextLine().trim());

                // Validasi rentang menu antara 0 hingga 7
                if (pilihan >= 0 && pilihan <= 7) {
                    switch (pilihan) {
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
                            checkEventAvailability(input);
                            break;
                        case 0:
                            // Tahap akhir: menyimpan ulang seluruh perubahan terbaru di array ke file .txt
                            simpanArrayEventKeFile();
                            simpanArrayBookingKeFile();
                            System.out.println("Data tersimpan. Program selesai. Terima kasih!");
                            break;
                    }
                    // Menahan layar sementara sebelum kembali ke menu utama (kecuali saat keluar)
                    if (pilihan != 0) {
                        stopper(input);
                    }
                } else {
                    System.out.println("Pilihan Diluar Kriteria (0-7).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Pilihan tidak valid! Masukkan angka.");
                pilihan = -1; // Pastikan loop tetap berlanjut setelah input tidak valid
            }
        } while (pilihan != 0);
    }

    // Method untuk menjeda tampilan terminal sampai pengguna menekan tombol ENTER
    public static void stopper(Scanner input) {
        System.out.print("Tekan ENTER untuk kembali ke menu...");
        input.nextLine();
    }

    // [PERBAIKAN] Helper membaca bilangan bulat dengan aman: membaca satu baris penuh,
    // mengulang pertanyaan sampai pengguna memasukkan angka yang valid
    public static int bacaInt(Scanner input, String pesan) {
        while (true) {
            System.out.print(pesan);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka!");
            }
        }
    }

    // [PERBAIKAN] Helper verifikasi kata sandi pengelola dengan batas maksimal percobaan
    public static boolean verifikasiPassword(Scanner input) {
        for (int percobaan = 1; percobaan <= MAX_PERCOBAAN_PASSWORD; percobaan++) {
            System.out.print("Masukkan Kata Sandi Pengelola: ");
            String password = input.nextLine();
            if (ADMIN_PASSWORD.equals(password)) {
                return true;
            }
            System.out.println("Gagal: Kata sandi pengelola salah! (" + percobaan + "/" + MAX_PERCOBAAN_PASSWORD + ")");
        }
        return false;
    }

    // =========================================================================
    // BAGIAN 1: OPERASI SINKRONISASI ANTARA FILE .TXT DAN ARRAY 1D
    // =========================================================================

    // Membaca isi events.txt baris demi baris dan memasukkannya ke Array 1D paralel
    public static void muatDataEventKeArray() {
        File file = new File(EVENT_FILE);
        if (!file.exists()) return; // Jika file belum ada, lewati proses pembacaan
        jumlahEvent = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && jumlahEvent < MAX_DATA) {
                line = line.trim();
                if (line.isEmpty()) continue; // Abaikan baris kosong

                // [PERBAIKAN] try-catch dipindah ke dalam loop agar satu baris rusak
                // hanya dilewati, tidak menggagalkan pembacaan baris sesudahnya
                try {
                    // Memecah baris berdasarkan pemisah ';' menjadi 5 kolom data
                    String[] parts = line.split(";");
                    if (parts.length == 5) {
                        idEventArr[jumlahEvent] = parts[0].trim();
                        namaEventArr[jumlahEvent] = parts[1].trim();
                        hargaArr[jumlahEvent] = Integer.parseInt(parts[2].trim());
                        totalKuotaArr[jumlahEvent] = Integer.parseInt(parts[3].trim());
                        tiketTerjualArr[jumlahEvent] = Integer.parseInt(parts[4].trim());
                        jumlahEvent++;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Baris rusak di events.txt dilewati: " + line);
                }
            }
        } catch (Exception e) {
            System.out.println("Gagal memuat events.txt: " + e.getMessage());
        }
    }

    // Menulis ulang seluruh isi Array 1D event ke dalam events.txt (mode overwrite)
    public static void simpanArrayEventKeFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EVENT_FILE, false))) {
            for (int i = 0; i < jumlahEvent; i++) {
                writer.write(idEventArr[i] + ";" + namaEventArr[i] + ";" + hargaArr[i] + ";" + totalKuotaArr[i] + ";" + tiketTerjualArr[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan ke events.txt: " + e.getMessage());
        }
    }

    // Membaca isi bookings.txt dan menyalinnya ke dalam Array 1D paralel booking
    public static void muatDataBookingKeArray() {
        File file = new File(BOOKING_FILE);
        if (!file.exists()) return;
        jumlahBooking = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && jumlahBooking < MAX_DATA) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // [PERBAIKAN] try-catch dipindah ke dalam loop agar baris rusak hanya dilewati
                try {
                    // Memecah baris berdasarkan ';' (Pembeli;IDEvent;JumlahTiket;TotalBayar)
                    String[] parts = line.split(";");
                    if (parts.length >= 4) {
                        pembeliArr[jumlahBooking] = parts[0].trim();
                        eventBookingArr[jumlahBooking] = parts[1].trim();
                        jumlahTiketBookingArr[jumlahBooking] = Integer.parseInt(parts[2].trim());
                        totalBayarArr[jumlahBooking] = Long.parseLong(parts[3].trim());
                        jumlahBooking++;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Baris rusak di bookings.txt dilewati: " + line);
                }
            }
        } catch (Exception e) {
            System.out.println("Gagal memuat bookings.txt: " + e.getMessage());
        }
    }

    // Menulis ulang seluruh isi Array 1D booking ke dalam bookings.txt
    public static void simpanArrayBookingKeFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKING_FILE, false))) {
            for (int i = 0; i < jumlahBooking; i++) {
                writer.write(pembeliArr[i] + ";" + eventBookingArr[i] + ";" + jumlahTiketBookingArr[i] + ";" + totalBayarArr[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan ke bookings.txt: " + e.getMessage());
        }
    }

    // =========================================================================
    // BAGIAN 2: FITUR UTAMA APLIKASI (MENGOLAH DATA DARI ARRAY 1D)
    // =========================================================================

    // Menu 1: Menampilkan seluruh daftar event beserta sisa tiket dalam format tabel
    public static void displayEventList() {
        System.out.println("\n" + "=".repeat(58));
        System.out.println("                       DAFTAR EVENT");
        System.out.println("=".repeat(58));

        if (jumlahEvent == 0) {
            System.out.println("Belum ada data event.");
            System.out.println("=".repeat(58));
            return;
        }

        // Header kolom tabel
        System.out.printf("%-3s %-4s %-23s %-10s %-6s %-5s%n", "No", "ID", "Nama Event", "Harga", "Kuota", "Sisa");
        System.out.println("-".repeat(58));

        // Menampilkan setiap baris data dari Array 1D menggunakan perulangan for
        // [PERBAIKAN] %-23.23s memotong nama yang terlalu panjang agar kolom tabel tidak bergeser
        for (int i = 0; i < jumlahEvent; i++) {
            int sisa = hitungSisaKuota(totalKuotaArr[i], tiketTerjualArr[i]);
            System.out.printf("%-3d %-4s %-23.23s Rp %-7d %-6d %-5d%n",
                    (i + 1), idEventArr[i], namaEventArr[i], hargaArr[i], totalKuotaArr[i], sisa);
        }
        System.out.println("=".repeat(58));
    }

    // Menu 2: Menambahkan satu atau beberapa event baru ke Array 1D (memerlukan sandi admin)
    public static void addNewEvent(Scanner input) {
        String lanjut;
        do {
            // Cek apakah kapasitas array sudah penuh
            if (jumlahEvent >= MAX_DATA) {
                System.out.println("Kapasitas array event penuh!");
                return;
            }

            System.out.println("\n--- TAMBAH EVENT BARU ---");
            System.out.print("Masukkan ID Event (cth: E06): ");
            String idEvent = input.nextLine().trim().toUpperCase();

            if (!isFormatIdValid(idEvent)) {
                System.out.println("Gagal: Format ID harus huruf 'E' diikuti 2 angka (contoh: E06)!");
            }
            // Validasi agar tidak ada ID Event yang duplikat
            else if (cariIndeksById(idEvent) != -1) {
                System.out.println("Gagal: ID Event '" + idEvent + "' sudah ada!");
            } else {
                System.out.print("Masukkan Nama Event : ");
                // Mengganti karakter ';' menjadi '-' agar tidak merusak format pemisah di file .txt
                String namaEvent = input.nextLine().trim().replace(";", "-");

                // [PERBAIKAN] Harga & kuota dibaca lewat bacaInt (nextLine + parseInt) agar buffer tidak berantakan
                int harga = bacaInt(input, "Masukkan Harga Tiket: ");
                int kuota = bacaInt(input, "Masukkan Total Kuota: ");

                // Autentikasi kata sandi pengelola
                if (!verifikasiPassword(input)) {
                    System.out.println("Gagal: Penambahan event dibatalkan.");
                } else if (idEvent.isEmpty() || namaEvent.isEmpty() || harga < 0 || kuota <= 0) {
                    System.out.println("Gagal: Data tidak valid.");
                } else {
                    // Menyimpan data baru ke indeks kosong berikutnya pada Array 1D paralel
                    idEventArr[jumlahEvent] = idEvent;
                    namaEventArr[jumlahEvent] = namaEvent;
                    hargaArr[jumlahEvent] = harga;
                    totalKuotaArr[jumlahEvent] = kuota;
                    tiketTerjualArr[jumlahEvent] = 0;
                    jumlahEvent++;

                    simpanArrayEventKeFile(); // Langsung sinkronkan perubahan ke events.txt
                    System.out.println("Berhasil tambah event: [" + idEvent + "] " + namaEvent);
                }
            }

            System.out.print("\nIngin menambah event lagi? (y/n): ");
            lanjut = input.nextLine().trim();
        } while (lanjut.equalsIgnoreCase("y"));
    }

    // Menu 3: Menghapus data event dari Array 1D berdasarkan nomor urut
    public static void deleteEvent(Scanner input) {
        do {
            prosesDeleteEvent(input);
        } while (tanyaUlang(input, "Menghapus event"));
    }

    public static void prosesDeleteEvent(Scanner input) {

        displayEventList();
        if (jumlahEvent == 0) return;

        // [PERBAIKAN] Input nomor dibaca lewat bacaInt
        int nomorPilihan = bacaInt(input, "Masukkan nomor event yang ingin dihapus (0 untuk batal): ");

        if (nomorPilihan == 0) {
            System.out.println("Penghapusan event dibatalkan.");
            return;
        }
        if (nomorPilihan < 1 || nomorPilihan > jumlahEvent) {
            System.out.println("Gagal: Nomor event tidak ditemukan.");
            return;
        }

        int idxHapus = nomorPilihan - 1;

        // [PERBAIKAN] Peringatkan jika event yang dihapus sudah memiliki riwayat booking
        int jumlahBookingTerkait = 0;
        for (int i = 0; i < jumlahBooking; i++) {
            if (eventBookingArr[i].equalsIgnoreCase(idEventArr[idxHapus])) {
                jumlahBookingTerkait++;
            }
        }
        if (jumlahBookingTerkait > 0) {
            System.out.println("PERINGATAN: Event ini memiliki " + jumlahBookingTerkait + " data booking. Riwayat booking tetap tersimpan.");
            System.out.print("Tetap hapus event ini? (y/n): ");
            if (!input.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println("Penghapusan event dibatalkan.");
                return;
            }
        }

        // Verifikasi kata sandi sebelum menghapus data
        if (!verifikasiPassword(input)) {
            System.out.println("Gagal: Penghapusan event dibatalkan.");
            return;
        }

        String namaDihapus = namaEventArr[idxHapus];

        // Menggeser elemen array setelah indeks yang dihapus ke kiri untuk menutup celah kosong
        for (int i = idxHapus; i < jumlahEvent - 1; i++) {
            idEventArr[i] = idEventArr[i + 1];
            namaEventArr[i] = namaEventArr[i + 1];
            hargaArr[i] = hargaArr[i + 1];
            totalKuotaArr[i] = totalKuotaArr[i + 1];
            tiketTerjualArr[i] = tiketTerjualArr[i + 1];
        }
        jumlahEvent--; // Mengurangi penghitung jumlah event aktif

        simpanArrayEventKeFile();
        System.out.println("Berhasil menghapus event: " + namaDihapus);
    }

    // Menu 4: Memproses pemesanan tiket, mengurangi sisa kuota, dan mencatat transaksi
    public static void bookTicket(Scanner input) {
        do {
            prosesBookTicket(input);
        } while (tanyaUlang(input, "Melakukan booking"));
    }

    public static void prosesBookTicket(Scanner input) {
        displayEventList();
        if (jumlahEvent == 0) return;

        // [PERBAIKAN] Input nomor dibaca lewat bacaInt
        int nomorEvent = bacaInt(input, "Masukkan Nomor Event (0 untuk batal): ");

        if (nomorEvent == 0) {
            System.out.println("Booking dibatalkan.");
            return;
        }
        if (nomorEvent < 1 || nomorEvent > jumlahEvent) {
            System.out.println("Booking gagal: Nomor event tidak ditemukan.");
            return;
        }

        int idx = nomorEvent - 1;
        int sisaKuota = hitungSisaKuota(totalKuotaArr[idx], tiketTerjualArr[idx]);

        // Cek ketersediaan kuota sebelum melanjutkan pemesanan
        if (sisaKuota <= 0) {
            System.out.println("Booking gagal: Kuota untuk '" + namaEventArr[idx] + "' sudah habis.");
            return;
        }

        System.out.print("Masukkan Nama Pembeli: ");
        String namaPembeli = input.nextLine().trim().replace(";", "-");
        if (namaPembeli.isEmpty()) {
            System.out.println("Booking gagal: Nama pembeli tidak boleh kosong.");
            return;
        }

        int jumlahTiket = bacaInt(input, "Masukkan Jumlah Tiket (Maks. " + sisaKuota + "): ");

        // Validasi jumlah tiket tidak melebihi sisa kuota yang tersedia
        if (jumlahTiket <= 0 || jumlahTiket > sisaKuota) {
            System.out.println("Booking gagal: Jumlah tiket tidak valid atau melebihi sisa kuota (" + sisaKuota + ").");
            return;
        }

        // Semua validasi (termasuk kapasitas booking) diselesaikan SEBELUM data diubah
        if (jumlahBooking >= MAX_DATA) {
            System.out.println("Booking gagal: Kapasitas data booking penuh!");
            return;
        }

        // Menghitung total harga
        long totalBayar = (long) hargaArr[idx] * jumlahTiket;

        // Menambahkan catatan transaksi baru ke Array 1D booking
        // [PERBAIKAN] Disimpan ID Event (bukan nama); pengecekan "if (jumlahBooking < MAX_DATA)" yang mubazir dihapus
        pembeliArr[jumlahBooking] = namaPembeli;
        eventBookingArr[jumlahBooking] = idEventArr[idx];
        jumlahTiketBookingArr[jumlahBooking] = jumlahTiket;
        totalBayarArr[jumlahBooking] = totalBayar;
        jumlahBooking++;

        // Memperbarui jumlah tiket terjual pada Array 1D event (dilakukan setelah booking tercatat)
        tiketTerjualArr[idx] += jumlahTiket;

        // Menyimpan perubahan kedua array ke masing-masing file .txt
        simpanArrayEventKeFile();
        simpanArrayBookingKeFile();

        System.out.println("Booking Berhasil! Total Bayar: Rp " + totalBayar);
    }


    // Menu 5: Menampilkan seluruh riwayat pemesanan tiket dari Array 1D booking
    public static void viewBookingData() {
        System.out.println("\n" + "=".repeat(64));
        System.out.println("                    DATA PEMESANAN TIKET");
        System.out.println("=".repeat(64));

        if (jumlahBooking == 0) {
            System.out.println("Belum ada data booking.");
            System.out.println("=".repeat(64));
            return;
        }

        System.out.printf("%-3s %-15s %-23s %-6s %-12s%n", "No", "Pembeli", "Event", "Tiket", "Total Bayar");
        System.out.println("-".repeat(64));

        // [PERBAIKAN] Nama event dicari dari ID yang tersimpan; teks dipotong agar tabel rapi
        for (int i = 0; i < jumlahBooking; i++) {
            System.out.printf("%-3d %-15.15s %-23.23s %-6d Rp %-9d%n",
                    (i + 1), pembeliArr[i], cariNamaEventUntukBooking(eventBookingArr[i]),
                    jumlahTiketBookingArr[i], totalBayarArr[i]);
        }
        System.out.println("=".repeat(64));
    }

    // Menu 6: Menghitung total penjualan, pendapatan, dan mengurutkan event terlaris
    public static void bookingStatistics() {
        System.out.println("\n" + "=".repeat(56));
        System.out.println("              STATISTIK PENJUALAN TIKET");
        System.out.println("=".repeat(56));

        if (jumlahEvent == 0) {
            System.out.println("Belum ada data event.");
            System.out.println("=".repeat(56));
            return;
        }

        // Membuat array indeks sementara agar pengurutan tidak mengubah urutan asli array utama
        int[] indeksUrut = new int[jumlahEvent];
        for (int i = 0; i < jumlahEvent; i++) {
            indeksUrut[i] = i;
        }

        // Mengurutkan indeks berdasarkan tiket terjual terbanyak (Bubble Sort menurun)
        for (int i = 0; i < jumlahEvent - 1; i++) {
            for (int j = 0; j < jumlahEvent - i - 1; j++) {
                if (tiketTerjualArr[indeksUrut[j]] < tiketTerjualArr[indeksUrut[j + 1]]) {
                    int temp = indeksUrut[j];
                    indeksUrut[j] = indeksUrut[j + 1];
                    indeksUrut[j + 1] = temp;
                }
            }
        }

        int totalSemuaTiket = 0;
        long totalPendapatan = 0;

        // Menampilkan peringkat event dan mengakumulasi total tiket serta pendapatan
        for (int i = 0; i < jumlahEvent; i++) {
            int idx = indeksUrut[i];
            long pendapatanEvent = (long) hargaArr[idx] * tiketTerjualArr[idx];
            totalSemuaTiket += tiketTerjualArr[idx];
            totalPendapatan += pendapatanEvent;

            System.out.printf("%d. %-24.24s : %3d tiket (Rp %d)%n",
                    (i + 1), namaEventArr[idx], tiketTerjualArr[idx], pendapatanEvent);
        }

        System.out.println("-".repeat(56));
        System.out.println("Total Tiket Terjual : " + totalSemuaTiket + " tiket");
        System.out.println("Total Pendapatan    : Rp " + totalPendapatan);
        System.out.println("=".repeat(56));
    }

    // Menu 7: Mencari event berdasarkan kata kunci dan menampilkan status ketersediaan tiket
    public static void checkEventAvailability(Scanner input) {
        do {
            prosesCheckEventAvailability(input);
        } while (tanyaUlang(input, "Mengecek ketersediaan event"));
    }

    public static void prosesCheckEventAvailability(Scanner input) {
        System.out.println("\n" + "=".repeat(62));
        System.out.println("                CEK KETERSEDIAAN TIKET EVENT");
        System.out.println("=".repeat(62));

        if (jumlahEvent == 0) {
            System.out.println("Belum ada data event.");
            System.out.println("=".repeat(62));
            return;
        }

        System.out.print("Cari ID/Nama Event (Tekan ENTER untuk tampilkan semua): ");
        String keyword = input.nextLine().trim().toLowerCase();

        System.out.printf("%-3s %-4s %-24s %-11s %-12s%n", "No", "ID", "Nama Event", "Sisa Tiket", "Status");
        System.out.println("-".repeat(62));

        int nomor = 1;
        boolean adaData = false;

        // Menyaring data array berdasarkan kecocokan ID atau Nama Event
        for (int i = 0; i < jumlahEvent; i++) {
            if (keyword.isEmpty() || idEventArr[i].toLowerCase().contains(keyword) || namaEventArr[i].toLowerCase().contains(keyword)) {
                int sisaKuota = hitungSisaKuota(totalKuotaArr[i], tiketTerjualArr[i]);
                String status = tentukanStatusKuota(sisaKuota);

                System.out.printf("%-3d %-4s %-24.24s %-11d %-12s%n",
                        nomor++, idEventArr[i], namaEventArr[i], sisaKuota, status);
                adaData = true;
            }
        }

        if (!adaData) {
            System.out.println("Event dengan kata kunci '" + keyword + "' tidak ditemukan.");
        }
        System.out.println("=".repeat(62));
    }

    // =========================================================================
    // BAGIAN 3: METHOD MODULAR BERPARAMETER & MENGEMBALIKAN NILAI (RETURN)
    // =========================================================================

    // Menghitung sisa tiket yang masih tersedia dari selisih total kuota dan tiket terjual
    public static int hitungSisaKuota(int totalKuota, int terjual) {
        return totalKuota - terjual;
    }

    // Menentukan kategori status ketersediaan tiket berdasarkan sisa kuota
    public static String tentukanStatusKuota(int sisaKuota) {
        if (sisaKuota <= 0) {
            return "SOLD OUT";
        } else if (sisaKuota <= 10) {
            return "MAU HABIS";
        } else {
            return "TERSEDIA";
        }
    }

    // Mencari posisi indeks event di dalam array berdasarkan ID Event (mengembalikan -1 jika tidak ada)
    public static int cariIndeksById(String idCari) {
        for (int i = 0; i < jumlahEvent; i++) {
            if (idEventArr[i].equalsIgnoreCase(idCari)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean tanyaUlang(Scanner input, String pesan) {
        System.out.print("\n" + pesan + " lagi? (y/n): ");
        String jawaban = input.nextLine().trim();

        return jawaban.equalsIgnoreCase("y");
    }

    // [PERBAIKAN] Mengubah ID Event pada data booking menjadi nama event untuk ditampilkan.
    // Jika event sudah dihapus (atau data lama masih berupa nama), tampilkan nilai aslinya dengan keterangan
    public static String cariNamaEventUntukBooking(String idEvent) {
        int idx = cariIndeksById(idEvent);
        if (idx != -1) {
            return namaEventArr[idx];
        }
        return idEvent + " (dihapus)";
    }

    // Mengecek apakah format ID valid: panjang 3 karakter, diawali 'E', diikuti 2 angka (cth: E06)
    public static boolean isFormatIdValid(String id) {
        if (id.length() != 3 || id.charAt(0) != 'E') {
            return false;
        }
        // Cek apakah karakter ke-2 dan ke-3 adalah angka (0-9)
        return Character.isDigit(id.charAt(1)) && Character.isDigit(id.charAt(2));
    }
}
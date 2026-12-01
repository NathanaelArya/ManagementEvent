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
                    System.out.println("Work");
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
}
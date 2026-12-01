import java.util.Scanner;

public class menu {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int menu = -1;

        do {
            System.out.println("1. Display Event List\n2. Add New Event\n3. Book Ticket\n4. View Booking Data\n5.Booking Statistics\nCheck Event Availability\n0. Exit Program");

            if (input.hasNextInt()) {
                menu = input.nextInt();
            } else {
                System.out.println("Pilihan tidak valid");
                input.next();
            }

        } while (menu != 0);
    }
}
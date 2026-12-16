package Ukol1;

import java.util.ArrayList;
import java.util.Scanner;

public class VyhledejUzivatele {
    public void run(ArrayList<Uzivatel> uzivatele, Scanner scanner) {
        System.out.print("Zadej id: ");
        int hledaneId = scanner.nextInt();
        scanner.nextLine();

        for (Uzivatel uzivatel : uzivatele) {
            if (uzivatel.id() == hledaneId) {
                System.out.println("Uzivatel nalezen: " + uzivatel);
                return;
            }
        }
        System.out.println("Uzivatel nenalezen.");
    }
}

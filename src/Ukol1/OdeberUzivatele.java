package Ukol1;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

public class OdeberUzivatele {
    public void run(ArrayList<Uzivatel> uzivatele, Scanner scanner) {
        System.out.print("Zadej id: ");
        int hledaneId = scanner.nextInt();
        scanner.nextLine();

        Iterator<Uzivatel> iterator = uzivatele.iterator();
        while (iterator.hasNext()) {
            Uzivatel uzivatel = iterator.next();
            if (uzivatel.id() == hledaneId) {
                iterator.remove();
                System.out.println("Uzivatel odstraněn: " + uzivatel);
                ReaderWriter.ulozUzivatele(uzivatele);
                return;
            }
        }
        System.out.println("Uzivatel nenalezen.");
        ReaderWriter.ulozUzivatele(uzivatele);
    }
}

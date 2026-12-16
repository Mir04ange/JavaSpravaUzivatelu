package Ukol1;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class PridejUzivatele {
    public void run(ArrayList<Uzivatel> uzivatele, Scanner scanner) {
        System.out.print("Zadej jméno: ");
        String name = scanner.nextLine();
        System.out.print("Zadej heslo: ");
        String password = scanner.nextLine();

        try {
            int id = ReaderWriter.pridelDalsiId(uzivatele);
            Uzivatel uzivatel = new Uzivatel(name, id, password);
            uzivatele.add(uzivatel);
            System.out.println("Uzivatel pridan s ID: " + uzivatel.id());
            ReaderWriter.ulozUzivatele(uzivatele);
        } catch (IOException e) {
            System.out.println("Chyba pri prideleni ID: " + e.getMessage());
        }
    }
}

package Ukol1;

import java.util.ArrayList;
import java.util.Scanner;

public class Volby {
    private final int volba;

    public Volby(int volba) {
        this.volba = volba;
    }

    public void vykonej(ArrayList<Uzivatel> uzivatele, Scanner scanner) {
        switch (volba) {
            case 1:
                System.out.print("Zadej jméno: ");
                String name = scanner.nextLine();
                System.out.print("Zadej heslo: ");
                String password = scanner.nextLine();
                try {
                    Uzivatel novyUzivatel = Metody.pridejUzivatele(uzivatele, name, password);
                    System.out.println("Uzivatel pridan s ID: " + novyUzivatel.id());
                    ReaderWriter.ulozUzivatele(uzivatele);
                } catch (java.io.IOException e) {
                    System.out.println("Chyba pri prideleni ID: " + e.getMessage());
                }
                break;
            case 2:
                System.out.print("Zadej id: ");
                int idToFind = scanner.nextInt();
                scanner.nextLine();
                Metody.vyhledejUzivatele(uzivatele, String.valueOf(idToFind));
                break;
            case 3:
                System.out.print("Zadej id: ");
                int idToRemove = scanner.nextInt();
                scanner.nextLine();
                Metody.odeberUzivatele(uzivatele, String.valueOf(idToRemove));
                ReaderWriter.ulozUzivatele(uzivatele);
                break;
                case 4:
                System.out.println("Odcházím...");
                System.exit(0);
                break;
            default:
                System.out.println("Neplatná volba.");
        }
    }
}

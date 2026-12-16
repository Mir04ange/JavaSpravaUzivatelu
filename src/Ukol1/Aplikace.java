package Ukol1;

import java.util.ArrayList;
import java.util.Scanner;

public class Aplikace {
    public void run() {
        ArrayList<Uzivatel> uzivatele = ReaderWriter.nactiUzivatele();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Pridej uzivatele   1");
            System.out.println("Vyhledej uzivatele  2");
            System.out.println("odeber uzivatele    3");
            System.out.println("Odejit 4");

            int volba = scanner.nextInt();
            scanner.nextLine();

            switch (volba) {
                case 1 -> new PridejUzivatele().run(uzivatele, scanner);
                case 2 -> new VyhledejUzivatele().run(uzivatele, scanner);
                case 3 -> new OdeberUzivatele().run(uzivatele, scanner);
                case 4 -> {
                    System.out.println("Odcházím...");
                    return;
                }
                default -> System.out.println("Neplatná volba.");
            }
        }
    }
}

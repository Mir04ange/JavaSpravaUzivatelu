package Ukol1;

import java.io.EOFException;
import java.io.IOException;

public class Aplikace {
    public void run() {
        try {
            Konzole konzole = new Konzole();
            UzivatelSluzba sluzba = new UzivatelSluzba(new UzivatelRepository());
            PridejUzivatele pridani = new PridejUzivatele(sluzba, konzole);
            VyhledejUzivatele hledani = new VyhledejUzivatele(sluzba, konzole);
            OdeberUzivatele odebrani = new OdeberUzivatele(sluzba, konzole);

            while (true) {
                System.out.println("\nPřidat uživatele   1");
                System.out.println("Vyhledat uživatele 2");
                System.out.println("Odebrat uživatele  3");
                System.out.println("Ukončit            4");

                String vstup = konzole.ctiRadek("Volba: ");
                if (vstup == null) {
                    return;
                }

                switch (vstup.trim()) {
                    case "1" -> pridani.run();
                    case "2" -> hledani.run();
                    case "3" -> odebrani.run();
                    case "4" -> {
                        System.out.println("Ukončuji aplikaci.");
                        return;
                    }
                    default -> System.out.println("Neplatná volba.");
                }
            }
        } catch (EOFException e) {
            System.out.println("\nVstup byl ukončen.");
        } catch (IOException e) {
            System.err.println("Aplikaci se nepodařilo bezpečně spustit nebo uložit data: "
                    + e.getMessage());
        }
    }
}

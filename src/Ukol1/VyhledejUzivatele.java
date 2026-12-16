package Ukol1;

import java.io.IOException;
import java.util.Optional;

public class VyhledejUzivatele {
    private final UzivatelSluzba sluzba;
    private final Konzole konzole;

    public VyhledejUzivatele(UzivatelSluzba sluzba, Konzole konzole) {
        this.sluzba = sluzba;
        this.konzole = konzole;
    }

    public void run() throws IOException {
        String vstup = konzole.ctiRadek("Zadej ID: ");
        if (vstup == null) {
            return;
        }

        try {
            int id = Integer.parseInt(vstup.trim());
            Optional<Uzivatel> nalezeny = sluzba.najdi(id);
            if (nalezeny.isPresent()) {
                Uzivatel uzivatel = nalezeny.get();
                System.out.println("Uživatel nalezen: " + uzivatel.name()
                        + ", ID: " + uzivatel.id());
            } else {
                System.out.println("Uživatel nenalezen.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID musí být celé číslo.");
        }
    }
}

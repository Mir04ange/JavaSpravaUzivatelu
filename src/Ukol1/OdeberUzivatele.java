package Ukol1;

import java.io.IOException;

public class OdeberUzivatele {
    private final UzivatelSluzba sluzba;
    private final Konzole konzole;

    public OdeberUzivatele(UzivatelSluzba sluzba, Konzole konzole) {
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
            if (sluzba.odeber(id)) {
                System.out.println("Uživatel byl odebrán.");
            } else {
                System.out.println("Uživatel nenalezen.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID musí být celé číslo.");
        }
    }
}

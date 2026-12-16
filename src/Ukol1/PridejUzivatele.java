package Ukol1;

import java.io.IOException;
import java.util.Arrays;

public class PridejUzivatele {
    private final UzivatelSluzba sluzba;
    private final Konzole konzole;

    public PridejUzivatele(UzivatelSluzba sluzba, Konzole konzole) {
        this.sluzba = sluzba;
        this.konzole = konzole;
    }

    public void run() throws IOException {
        String jmeno = konzole.ctiRadek("Zadej jméno: ");
        if (jmeno == null) {
            return;
        }

        char[] heslo = konzole.ctiHeslo("Zadej heslo (alespoň 12 znaků): ");
        if (heslo == null) {
            return;
        }

        try {
            Uzivatel uzivatel = sluzba.pridej(jmeno, heslo);
            System.out.println("Uživatel přidán s ID: " + uzivatel.id());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } finally {
            Arrays.fill(heslo, '\0');
        }
    }
}

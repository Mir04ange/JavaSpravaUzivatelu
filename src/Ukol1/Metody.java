package Ukol1;

import java.util.ArrayList;
import java.util.Iterator;
import java.io.IOException;

public class Metody {
    static Uzivatel pridejUzivatele(ArrayList<Uzivatel> uzivatele, String name, String password)
            throws IOException {
        int id = ReaderWriter.pridelDalsiId(uzivatele);
        Uzivatel uzivatel = new Uzivatel(name, id, password);
        uzivatele.add(uzivatel);
        return uzivatel;
    }

    static void vyhledejUzivatele(ArrayList<Uzivatel> uzivatele, String id)   throws  NullPointerException   {
        for (Uzivatel uzivatel : uzivatele) {
            if (uzivatel.id() == Integer.parseInt(id)) {
                System.out.println("Uzivatel nalezen: " + uzivatel);
                return;
            }
        }
        System.out.println("Uzivatel nenalezen.");
    }

    static void odeberUzivatele(ArrayList<Uzivatel> uzivatele, String id) {
        Iterator<Uzivatel> iterator = uzivatele.iterator();
        while (iterator.hasNext()) {
            Uzivatel uzivatel = iterator.next();
            if (String.valueOf(uzivatel.id()).equals(id)) {
                iterator.remove();
                System.out.println("Uzivatel odstraněn: " + uzivatel);
                return;
            }
        }
        System.out.println("Uzivatel nenalezen.");
    }
}

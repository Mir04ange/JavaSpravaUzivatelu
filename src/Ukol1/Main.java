package Ukol1;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        ArrayList<Uzivatel> uzivatele = ReaderWriter.nactiUzivatele();

        Scanner scanner = new Scanner(System.in);
while (true){


    System.out.println("Pridej uzivatele   1");
    System.out.println("Vyhledej uzivatele  2");
    System.out.println("odeber uzivatele    3");
    System.out.println("Odejit 4");

    int volba = scanner.nextInt();
    scanner.nextLine();
    new Volby(volba).vykonej(uzivatele, scanner);

}
    }
}

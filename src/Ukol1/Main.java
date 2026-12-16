package Ukol1;

import java.io.IOError;

public class Main {
    public static void main(String[] args) {
        try {
            new Aplikace().run();
        }
        catch (IOError e) {
            System.out.println("Chyba: " );
        }
    }
}

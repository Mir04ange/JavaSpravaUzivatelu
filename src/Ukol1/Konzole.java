package Ukol1;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Konzole {
    private final Console console = System.console();
    private final BufferedReader reader = console == null
            ? new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))
            : null;
    private boolean upozornilNaNezabezpecenyVstup;

    public String ctiRadek(String vyzva) throws IOException {
        if (console != null) {
            return console.readLine("%s", vyzva);
        }
        System.out.print(vyzva);
        return reader.readLine();
    }

    public char[] ctiHeslo(String vyzva) throws IOException {
        if (console != null) {
            return console.readPassword("%s", vyzva);
        }
        if (!upozornilNaNezabezpecenyVstup) {
            System.out.println("Upozornění: tento terminál neumí skrýt zadávané heslo.");
            upozornilNaNezabezpecenyVstup = true;
        }
        String heslo = ctiRadek(vyzva);
        return heslo == null ? null : heslo.toCharArray();
    }
}

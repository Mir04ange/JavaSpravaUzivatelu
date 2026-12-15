package Ukol1;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class ReaderWriter {
    private static final Path SOUBOR = Path.of("src", "Ukol1", "uzivatele.txt");
    private static final Path SOUBOR_DALSICH_ID = Path.of("src", "Ukol1", "dalsi_id.txt");

    public static ArrayList<Uzivatel> nactiUzivatele() {
        ArrayList<Uzivatel> uzivatele = new ArrayList<>();

        if (!Files.exists(SOUBOR)) {
            return uzivatele;
        }

        try (BufferedReader reader = Files.newBufferedReader(SOUBOR, StandardCharsets.UTF_8)) {
            String radek;
            while ((radek = reader.readLine()) != null) {
                String[] casti = radek.split(";", -1);
                if (casti.length == 3) {
                    uzivatele.add(new Uzivatel(
                            odkoduj(casti[0]),
                            Integer.parseInt(casti[1]),
                            odkoduj(casti[2])
                    ));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Chyba pri naceni uzivatelu: " + e.getMessage());
        }

        return uzivatele;
    }

    public static void ulozUzivatele(ArrayList<Uzivatel> uzivatele) {
        try (BufferedWriter writer = Files.newBufferedWriter(SOUBOR, StandardCharsets.UTF_8)) {
            for (Uzivatel uzivatel : uzivatele) {
                writer.write(koduj(uzivatel.name()) + ";"
                        + uzivatel.id() + ";"
                        + koduj(uzivatel.password()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Chyba pri ulozeni uzivatelu: " + e.getMessage());
        }
    }

    public static int pridelDalsiId(ArrayList<Uzivatel> uzivatele) throws IOException {
        int nejvyssiId = 0;
        for (Uzivatel uzivatel : uzivatele) {
            nejvyssiId = Math.max(nejvyssiId, uzivatel.id());
        }

        int dalsiId = nejvyssiId + 1;
        if (Files.exists(SOUBOR_DALSICH_ID)) {
            String ulozeneId = Files.readString(SOUBOR_DALSICH_ID, StandardCharsets.UTF_8).trim();
            if (!ulozeneId.isEmpty()) {
                dalsiId = Math.max(dalsiId, Integer.parseInt(ulozeneId));
            }
        }

        Files.writeString(SOUBOR_DALSICH_ID, String.valueOf(dalsiId + 1), StandardCharsets.UTF_8);
        return dalsiId;
    }

    private static String koduj(String value) {
        return value.replace("\\", "\\\\").replace(";", "\\;");
    }

    private static String odkoduj(String value) {
        StringBuilder vysledek = new StringBuilder();
        boolean escape = false;

        for (char znak : value.toCharArray()) {
            if (escape) {
                vysledek.append(znak);
                escape = false;
            } else if (znak == '\\') {
                escape = true;
            } else {
                vysledek.append(znak);
            }
        }

        if (escape) {
            vysledek.append('\\');
        }
        return vysledek.toString();
    }
}

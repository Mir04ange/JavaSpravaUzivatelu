package Ukol1;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UzivatelRepository {
    private static final Path VYCHOZI_SOUBOR = Path.of("src", "Ukol1", "uzivatele.txt");
    private static final Path VYCHOZI_SOUBOR_DALSICH_ID = Path.of("src", "Ukol1", "dalsi_id.txt");
    private static final Set<PosixFilePermission> PRAVA_SOUBORU =
            Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);

    private final Path soubor;
    private final Path souborDalsichId;
    private final HesloHasher hasher = new HesloHasher();

    public UzivatelRepository() {
        this(VYCHOZI_SOUBOR, VYCHOZI_SOUBOR_DALSICH_ID);
    }

    UzivatelRepository(Path soubor, Path souborDalsichId) {
        this.soubor = soubor;
        this.souborDalsichId = souborDalsichId;
    }

    public List<Uzivatel> nactiUzivatele() throws IOException {
        overNeniSymbolickyOdkaz(soubor);
        if (!Files.exists(soubor)) {
            return List.of();
        }
        nastavSoukromaPrava(soubor);

        List<Uzivatel> uzivatele = new ArrayList<>();
        Set<Integer> pouzitaId = new HashSet<>();
        boolean jeTrebaMigrace = false;
        List<String> radky = Files.readAllLines(soubor, StandardCharsets.UTF_8);
        for (int i = 0; i < radky.size(); i++) {
            String radek = radky.get(i);
            if (radek.isBlank()) {
                continue;
            }

            List<String> casti = rozdelRadek(radek);
            try {
                Uzivatel uzivatel;
                if (casti.size() == 3) {
                    char[] stareHeslo = odkoduj(casti.get(2)).toCharArray();
                    try {
                        HesloHasher.ZaznamHesla zaznam = hasher.zahashuj(stareHeslo);
                        uzivatel = new Uzivatel(odkoduj(casti.get(0)),
                                Integer.parseInt(casti.get(1)), zaznam.sul(), zaznam.hash());
                    } finally {
                        java.util.Arrays.fill(stareHeslo, '\0');
                    }
                    jeTrebaMigrace = true;
                } else if (casti.size() == 4) {
                    uzivatel = new Uzivatel(odkoduj(casti.get(0)),
                            Integer.parseInt(casti.get(1)), casti.get(2), casti.get(3));
                    if (!hasher.jePlatnyZaznam(uzivatel.passwordSalt(), uzivatel.passwordHash())) {
                        throw new IllegalArgumentException("Neplatný záznam hesla.");
                    }
                } else {
                    throw new IllegalArgumentException("Neplatný počet polí.");
                }

                if (uzivatel.id() < 1 || uzivatel.name().isBlank()
                        || uzivatel.name().chars().anyMatch(Character::isISOControl)
                        || !pouzitaId.add(uzivatel.id())) {
                    throw new IllegalArgumentException("Neplatné jméno nebo duplicitní ID.");
                }
                uzivatele.add(uzivatel);
            } catch (IllegalArgumentException e) {
                throw new IOException("Chybný záznam uživatele na řádku " + (i + 1) + ".", e);
            }
        }

        if (jeTrebaMigrace) {
            ulozUzivatele(uzivatele);
        }
        return uzivatele;
    }

    public void ulozUzivatele(List<Uzivatel> uzivatele) throws IOException {
        StringBuilder obsah = new StringBuilder();
        for (Uzivatel uzivatel : uzivatele) {
            obsah.append(koduj(uzivatel.name())).append(';')
                    .append(uzivatel.id()).append(';')
                    .append(uzivatel.passwordSalt()).append(';')
                    .append(uzivatel.passwordHash()).append(System.lineSeparator());
        }
        zapisAtomicky(soubor, obsah.toString());
    }

    public int pridelDalsiId(List<Uzivatel> uzivatele) throws IOException {
        overNeniSymbolickyOdkaz(souborDalsichId);
        try {
            int nejvyssiId = uzivatele.stream().mapToInt(Uzivatel::id).max().orElse(0);
            int dalsiId = Math.addExact(nejvyssiId, 1);
            if (Files.exists(souborDalsichId)) {
                nastavSoukromaPrava(souborDalsichId);
                String ulozeneId = Files.readString(souborDalsichId, StandardCharsets.UTF_8).trim();
                if (!ulozeneId.isEmpty()) {
                    dalsiId = Math.max(dalsiId, Integer.parseInt(ulozeneId));
                }
            }

            int dalsiPoVydani = Math.addExact(dalsiId, 1);
            zapisAtomicky(souborDalsichId, Integer.toString(dalsiPoVydani));
            return dalsiId;
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IOException("Soubor s dalším ID obsahuje neplatnou nebo příliš velkou hodnotu.", e);
        }
    }

    private static List<String> rozdelRadek(String radek) {
        List<String> casti = new ArrayList<>();
        StringBuilder pole = new StringBuilder();
        boolean escape = false;
        for (char znak : radek.toCharArray()) {
            if (escape) {
                pole.append('\\').append(znak);
                escape = false;
            } else if (znak == '\\') {
                escape = true;
            } else if (znak == ';') {
                casti.add(pole.toString());
                pole.setLength(0);
            } else {
                pole.append(znak);
            }
        }
        if (escape) {
            pole.append('\\');
        }
        casti.add(pole.toString());
        return casti;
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

    private static void zapisAtomicky(Path cil, String obsah) throws IOException {
        overNeniSymbolickyOdkaz(cil);
        Path adresar = cil.toAbsolutePath().getParent();
        Files.createDirectories(adresar);
        Path docasny = Files.createTempFile(adresar, cil.getFileName().toString(), ".tmp");
        try {
            nastavSoukromaPrava(docasny);
            Files.writeString(docasny, obsah, StandardCharsets.UTF_8);
            try {
                Files.move(docasny, cil, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(docasny, cil, StandardCopyOption.REPLACE_EXISTING);
            }
            nastavSoukromaPrava(cil);
        } finally {
            Files.deleteIfExists(docasny);
        }
    }

    private static void overNeniSymbolickyOdkaz(Path cesta) throws IOException {
        if (Files.isSymbolicLink(cesta)) {
            throw new IOException("Datový soubor nesmí být symbolický odkaz: " + cesta);
        }
    }

    private static void nastavSoukromaPrava(Path cesta) throws IOException {
        try {
            Files.setPosixFilePermissions(cesta, PRAVA_SOUBORU);
        } catch (UnsupportedOperationException ignored) {
            // Some filesystems do not support POSIX permissions.
        }
    }
}

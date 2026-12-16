package Ukol1;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UzivatelSluzba {
    private final UzivatelRepository repository;
    private final HesloHasher hasher;
    private final List<Uzivatel> uzivatele;

    public UzivatelSluzba(UzivatelRepository repository) throws IOException {
        this.repository = repository;
        this.hasher = new HesloHasher();
        this.uzivatele = new ArrayList<>(repository.nactiUzivatele());
    }

    public Uzivatel pridej(String jmeno, char[] heslo) throws IOException {
        String upraveneJmeno = jmeno == null ? "" : jmeno.strip();
        if (upraveneJmeno.isEmpty() || upraveneJmeno.length() > 100
                || upraveneJmeno.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(
                    "Jméno musí mít 1 až 100 znaků a nesmí obsahovat řídicí znaky.");
        }
        if (heslo == null || heslo.length < 12 || heslo.length > 1024) {
            throw new IllegalArgumentException("Heslo musí mít alespoň 12 a nejvýše 1024 znaků.");
        }

        int id = repository.pridelDalsiId(uzivatele);
        HesloHasher.ZaznamHesla zaznam = hasher.zahashuj(heslo);
        Uzivatel novy = new Uzivatel(upraveneJmeno, id, zaznam.sul(), zaznam.hash());
        List<Uzivatel> aktualizovani = new ArrayList<>(uzivatele);
        aktualizovani.add(novy);
        repository.ulozUzivatele(aktualizovani);
        uzivatele.add(novy);
        return novy;
    }

    public Optional<Uzivatel> najdi(int id) {
        return uzivatele.stream().filter(u -> u.id() == id).findFirst();
    }

    public List<Uzivatel> vsichni() {
        return List.copyOf(uzivatele);
    }

    public boolean odeber(int id) throws IOException {
        List<Uzivatel> aktualizovani = new ArrayList<>(uzivatele);
        boolean odstraneno = aktualizovani.removeIf(u -> u.id() == id);
        if (odstraneno) {
            repository.ulozUzivatele(aktualizovani);
            uzivatele.clear();
            uzivatele.addAll(aktualizovani);
        }
        return odstraneno;
    }
}

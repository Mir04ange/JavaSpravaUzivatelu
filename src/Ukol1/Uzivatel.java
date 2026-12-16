package Ukol1;

public record Uzivatel(String name, int id, String passwordSalt, String passwordHash) {
    @Override
    public String toString() {
        return "Uzivatel[name=" + name + ", id=" + id + "]";
    }
}

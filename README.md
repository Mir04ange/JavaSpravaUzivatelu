# JavaSpravaUzivatelu

Desktopová aplikace pro správu uživatelů vytvořená v JavaFX.

## Spuštění

Vyžaduje JDK 21 nebo novější a Maven. Z kořenové složky projektu:

```sh
mvn javafx:run
```

Ve Windows lze aplikaci sestavit a spustit dvojklikem na `run.bat`.
Na macOS lze použít `run.command` (případně jí nejdřív povolit spuštění
příkazem `chmod +x run.command`). Vyžaduje JDK 21+. Pokud Maven není
nainstalovaný, skript ho stáhne do uživatelské cache a ověří jeho SHA-512.

V IntelliJ IDEA lze projekt otevřít jako Maven projekt a spustit cíl
`javafx:run`.

## Ukládání a zabezpečení

Data jsou ukládána do `src/Ukol1/uzivatele.txt`. Hesla se ukládají jako
PBKDF2-HMAC-SHA-256 hash s individuální náhodnou solí; při spuštění se starší
záznamy s hesly v prostém textu automaticky převedou. Zápis používá atomické
přesunutí souboru, pokud ho souborový systém podporuje, a na systémech s POSIX
oprávněními je datový soubor přístupný pouze vlastníkovi. Lokální datové soubory
jsou v `.gitignore`.

Hesla se zadávají do skrytých polí a v přehledu se nikdy nezobrazují.

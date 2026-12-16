# JavaSpravaUzivatelu

Jednoduchá konzolová aplikace pro správu uživatelů.

## Spuštění

Z kořenové složky projektu:

```sh
javac -d out src/Ukol1/*.java
java -cp out Ukol1.Main
```

## Ukládání a zabezpečení

Data jsou ukládána do `src/Ukol1/uzivatele.txt`. Hesla se ukládají jako
PBKDF2-HMAC-SHA-256 hash s individuální náhodnou solí; při spuštění se starší
záznamy s hesly v prostém textu automaticky převedou. Zápis používá atomické
přesunutí souboru, pokud ho souborový systém podporuje, a na systémech s POSIX
oprávněními je datový soubor přístupný pouze vlastníkovi. Lokální datové soubory
jsou v `.gitignore`.

Při zadávání v běžném terminálu aplikace heslo nezobrazuje. Pokud prostředí
skrytý vstup nepodporuje (například některá IDE), aplikace na to upozorní.

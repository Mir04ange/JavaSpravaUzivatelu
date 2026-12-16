#!/bin/sh

PROJECT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)" || exit 1
cd "$PROJECT_DIR" || exit 1

if ! command -v java >/dev/null 2>&1; then
    echo "Java 21 or newer is required. Install a JDK and try again."
    echo "For example: brew install --cask temurin@21"
    read -r -p "Press Return to close..."
    exit 1
fi

JAVA_VERSION="$(java -version 2>&1 | sed -n '1s/.*version "\(.*\)".*/\1/p')"
JAVA_MAJOR="$(printf '%s' "$JAVA_VERSION" | awk -F. '{ if ($1 == 1) print $2; else print $1 }')"
if [ -z "$JAVA_MAJOR" ] || [ "$JAVA_MAJOR" -lt 21 ]; then
    echo "Java 21 or newer is required; found: ${JAVA_VERSION:-unknown}"
    read -r -p "Press Return to close..."
    exit 1
fi

if command -v mvn >/dev/null 2>&1; then
    MAVEN="$(command -v mvn)"
else
    MAVEN_VERSION="3.9.9"
    MAVEN_CACHE="$HOME/Library/Caches/sprava-uzivatelu/apache-maven-$MAVEN_VERSION"
    MAVEN="$MAVEN_CACHE/bin/mvn"

    if [ ! -x "$MAVEN" ]; then
        if ! command -v curl >/dev/null 2>&1 || ! command -v tar >/dev/null 2>&1 \
                || ! command -v shasum >/dev/null 2>&1; then
            echo "Maven is missing, and curl, tar, or shasum is unavailable."
            read -r -p "Press Return to close..."
            exit 1
        fi

        TEMP_DIR="$(mktemp -d "${TMPDIR:-/tmp}/sprava-maven.XXXXXX")" || exit 1
        trap 'rm -rf "$TEMP_DIR"' EXIT HUP INT TERM
        MAVEN_ARCHIVE="$TEMP_DIR/apache-maven-$MAVEN_VERSION-bin.tar.gz"
        MAVEN_URL="https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries"
        MAVEN_SHA512="a555254d6b53d267965a3404ecb14e53c3827c09c3b94b5678835887ab404556bfaf78dcfe03ba76fa2508649dca8531c74bca4d5846513522404d48e8c4ac8b"

        echo "Maven is not installed; downloading it to your user cache..."
        if ! curl -fL "$MAVEN_URL/apache-maven-$MAVEN_VERSION-bin.tar.gz" \
                -o "$MAVEN_ARCHIVE"; then
            echo "Maven download failed. Check your internet connection and try again."
            read -r -p "Press Return to close..."
            exit 1
        fi
        printf '%s  %s\n' "$MAVEN_SHA512" "$MAVEN_ARCHIVE" | shasum -a 512 -c -
        if [ "$?" -ne 0 ]; then
            echo "Maven archive checksum verification failed; refusing to run it."
            read -r -p "Press Return to close..."
            exit 1
        fi

        if ! tar -xzf "$MAVEN_ARCHIVE" -C "$TEMP_DIR"; then
            echo "Could not unpack Maven."
            read -r -p "Press Return to close..."
            exit 1
        fi
        mkdir -p "$(dirname "$MAVEN_CACHE")" || exit 1
        if ! mv "$TEMP_DIR/apache-maven-$MAVEN_VERSION" "$MAVEN_CACHE"; then
            echo "Could not install Maven into the user cache."
            read -r -p "Press Return to close..."
            exit 1
        fi
    fi
fi

echo "Building and starting the JavaFX application..."
"$MAVEN" javafx:run
EXIT_CODE=$?

if [ "$EXIT_CODE" -ne 0 ]; then
    echo
    echo "The application could not be started. See the error above."
    read -r -p "Press Return to close..."
fi

exit "$EXIT_CODE"

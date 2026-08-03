#!/usr/bin/env bash
# Pick JAVA_HOME for a Stonecutter MC version (26.x requires Java 25).

_java_major() {
    local java_bin="$1"
    "$java_bin" -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p' | head -1
}

_find_java_home() {
    local need="$1"
    if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
        local cur
        cur="$(_java_major "${JAVA_HOME}/bin/java")"
        if [ "$cur" = "$need" ]; then
            echo "$JAVA_HOME"
            return 0
        fi
    fi

    local -a candidates=()
    case "$need" in
        25)
            candidates=(
                /usr/lib/jvm/java-25-temurin-jdk
                /usr/lib/jvm/temurin-25-jdk
                /usr/lib/jvm/java-25-openjdk
                /usr/lib/jvm/jdk-25
            )
            ;;
        21)
            candidates=(
                /usr/lib/jvm/java-21-temurin-jdk
                /usr/lib/jvm/temurin-21-jdk
                /usr/lib/jvm/java-21-openjdk
            )
            ;;
        17)
            candidates=(
                /usr/lib/jvm/java-17-temurin-jdk
                /usr/lib/jvm/temurin-17-jdk
                /usr/lib/jvm/java-17-openjdk
            )
            ;;
    esac

    for d in "${candidates[@]}"; do
        [ -x "$d/bin/java" ] || continue
        if [ "$(_java_major "$d/bin/java")" = "$need" ]; then
            echo "$d"
            return 0
        fi
    done
    return 1
}

ensure_java_for_mc() {
    local ver="$1"
    local need=21
    if [[ "$ver" == 26.* ]] || [[ "$ver" == 27.* ]]; then
        need=25
    elif [[ "$ver" == 1.20.1 ]] || [[ "$ver" == 1.20.2 ]] || [[ "$ver" == 1.20.4 ]]; then
        need=17
    fi

    local home
    if ! home="$(_find_java_home "$need")"; then
        echo "[!] MC $ver membutuhkan Java $need." >&2
        echo "    Pasang OpenJDK/Temurin $need atau set JAVA_HOME, lalu ulangi." >&2
        return 1
    fi

    export JAVA_HOME="$home"
    export PATH="$JAVA_HOME/bin:$PATH"
    echo "[*] MC $ver → Java $need ($JAVA_HOME)"
}

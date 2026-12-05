#!/usr/bin/env bash
# Pick JAVA_HOME for Gradle. MC compile level is set in build.gradle (toolchain / release).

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
                /usr/lib/jvm/java-25-temurin-jdk
                /usr/lib/jvm/temurin-25-jdk
                /usr/lib/jvm/java-25-openjdk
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
        if [ "$need" = "21" ]; then
            local major
            major="$(_java_major "$d/bin/java")"
            if [ "$major" -ge 21 ]; then
                echo "$d"
                return 0
            fi
        elif [ "$(_java_major "$d/bin/java")" = "$need" ]; then
            echo "$d"
            return 0
        fi
    done
    return 1
}

_mc_compile_java() {
    local ver="$1"
    if [[ "$ver" == 26.* ]] || [[ "$ver" == 27.* ]]; then
        echo 25
    elif [[ "$ver" == 1.20.1 ]] || [[ "$ver" == 1.20.2 ]] || [[ "$ver" == 1.20.4 ]]; then
        echo 17
    else
        echo 21
    fi
}

ensure_java_for_mc() {
    local ver="$1"
    local compile_java
    compile_java="$(_mc_compile_java "$ver")"

    # Architectury Loom 1.17+ requires JVM 21+ to run Gradle, even for MC 1.20.x builds.
    # Bytecode level for each MC is set in build.gradle (release / toolchain).
    local gradle_java=21
    if [[ "$ver" == 26.* ]] || [[ "$ver" == 27.* ]]; then
        gradle_java=25
    fi

    local home
    if ! home="$(_find_java_home "$gradle_java")"; then
        echo "[!] MC $ver membutuhkan Java $gradle_java untuk menjalankan Gradle (Loom 1.17+)." >&2
        echo "    Pasang OpenJDK/Temurin $gradle_java atau set JAVA_HOME, lalu ulangi." >&2
        return 1
    fi

    export JAVA_HOME="$home"
    export PATH="$JAVA_HOME/bin:$PATH"
    if [ "$compile_java" != "$gradle_java" ]; then
        echo "[*] MC $ver → Gradle JVM $(_java_major "$JAVA_HOME/bin/java") ($JAVA_HOME), compile Java $compile_java"
    else
        echo "[*] MC $ver → Java $compile_java ($JAVA_HOME)"
    fi
}

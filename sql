#!/usr/bin/env bash
# SQL-Befehle gegen die Café-Datenbank ausführen.
#
#   ./sql                          interaktive Konsole
#   ./sql "SELECT * FROM produkte" einzelner Befehl
#   ./sql -f db/testdaten.sql      Datei ausführen
#   ./sql < datei.sql              Befehle von der Standardeingabe
set -euo pipefail

verzeichnis="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# JDBC-Treiber aus dem lokalen Maven-Repository (wird von "mvn compile" heruntergeladen)
treiber="$(ls "$HOME"/.m2/repository/org/mariadb/jdbc/mariadb-java-client/*/mariadb-java-client-*.jar 2>/dev/null | grep -v -e sources -e javadoc | sort -V | tail -n 1 || true)"
if [ -z "$treiber" ]; then
    echo "MariaDB-Treiber nicht gefunden. Einmal 'mvn compile' ausführen, dann erneut versuchen." >&2
    exit 1
fi

if [ $# -eq 0 ] && [ -t 0 ]; then
    set -- --interaktiv
fi

exec java -cp "$treiber" "$verzeichnis/tools/Sql.java" "$@"

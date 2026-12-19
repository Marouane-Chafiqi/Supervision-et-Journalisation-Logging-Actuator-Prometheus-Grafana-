#!/usr/bin/env bash
# Genere du trafic pour alimenter les graphiques.
# Usage : ./scripts/load.sh            (trafic normal, 60 s)
#         ./scripts/load.sh errors     (ajoute des erreurs 500)
#         ./scripts/load.sh slow       (ajoute des requetes lentes de 3 s -> alerte HighLatency)
BASE="${BASE_URL:-http://localhost:8080}"
MODE="${1:-normal}"
DURATION="${DURATION:-60}"
END=$((SECONDS + DURATION))

echo "Generation de trafic ($MODE) pendant ${DURATION}s sur $BASE ... (Ctrl+C pour arreter)"
while [ $SECONDS -lt $END ]; do
  curl -s -o /dev/null "$BASE/process" &
  case "$MODE" in
    errors) curl -s -o /dev/null "$BASE/fail" & ;;
    slow)   curl -s -o /dev/null "$BASE/slow?ms=3000" & ;;
  esac
  sleep 0.5
done
wait
echo "Termine."

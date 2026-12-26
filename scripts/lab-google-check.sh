#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
set -a
# shellcheck disable=SC1091
source "${ROOT}/.env"
set +a
sshpass -p "$PROXMOX_PASSWORD" ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=10 "${PROXMOX_USER:-root}@${PROXMOX_HOST:-192.168.29.231}" bash -s <<'EOF'
echo '=== GOOGLE ENV ==='
pct exec 7501 -- bash -lc 'grep -E "^GOOGLE_CLIENT_ID=" /opt/careerfolio-api/.env | awk -F= "{print (length(\$2)>20)?\"GOOGLE_ID_SET\":\"GOOGLE_ID_EMPTY\"}"'
pct exec 7501 -- bash -lc 'grep -E "^GOOGLE_CLIENT_SECRET=" /opt/careerfolio-api/.env | awk -F= "{print (length(\$2)>10)?\"GOOGLE_SECRET_SET\":\"GOOGLE_SECRET_EMPTY\"}"'
echo '=== JOURNAL GOOGLE ==='
pct exec 7501 -- journalctl -u careerfolio-api -n 30 --no-pager | grep -E "GOOGLE_CLIENT_ID|Started CareerFolio|FAILED" || true
echo '=== HEALTH ==='
pct exec 7501 -- curl -sS -m 5 http://127.0.0.1:8080/actuator/health || true
echo
EOF

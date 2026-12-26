#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
set -a
# shellcheck disable=SC1091
source "${ROOT}/.env"
set +a
sshpass -p "$PROXMOX_PASSWORD" ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=10 "${PROXMOX_USER:-root}@${PROXMOX_HOST:-192.168.29.231}" bash -s <<'EOF'
echo '=== OLLAMA MODEL ==='
pct exec 7501 -- bash -lc 'grep -E "^OLLAMA_MODEL=" /opt/careerfolio-api/.env || true'
echo '=== HEALTH ==='
pct exec 7501 -- curl -sS -m 5 http://127.0.0.1:8080/actuator/health || true
echo
echo '=== STARTED ==='
pct exec 7501 -- journalctl -u careerfolio-api -n 8 --no-pager | grep -E "Started CareerFolio|FAILED|ERROR" || true
EOF

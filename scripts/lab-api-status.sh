#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
set -a
# shellcheck disable=SC1091
source "${ROOT}/.env"
set +a
sshpass -p "$PROXMOX_PASSWORD" ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=10 "${PROXMOX_USER:-root}@${PROXMOX_HOST:-192.168.29.231}" bash -s <<'EOF'
echo '=== PCT 7501 ==='
pct status 7501 || true
echo '=== SERVICE ==='
pct exec 7501 -- systemctl is-active careerfolio-api || true
echo '=== LOCAL HEALTH ==='
pct exec 7501 -- curl -sS -m 5 http://127.0.0.1:8080/actuator/health || true
echo
echo '=== JOURNAL ==='
pct exec 7501 -- journalctl -u careerfolio-api -n 80 --no-pager || true
EOF

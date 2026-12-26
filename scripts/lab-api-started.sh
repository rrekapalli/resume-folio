#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
set -a
# shellcheck disable=SC1091
source "${ROOT}/.env"
set +a
sshpass -p "$PROXMOX_PASSWORD" ssh -o StrictHostKeyChecking=accept-new -o ConnectTimeout=10 "${PROXMOX_USER:-root}@${PROXMOX_HOST:-192.168.29.231}" bash -s <<'EOF'
pct exec 7501 -- systemctl is-active careerfolio-api
pct exec 7501 -- journalctl -u careerfolio-api -n 20 --no-pager
EOF

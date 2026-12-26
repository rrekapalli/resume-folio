#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
set -a
# shellcheck disable=SC1091
source "${ROOT}/.env"
set +a
sshpass -p "$PROXMOX_PASSWORD" ssh -o StrictHostKeyChecking=accept-new "${PROXMOX_USER:-root}@${PROXMOX_HOST:-192.168.29.231}" bash -s <<'EOF'
echo '=== PCT ==='
pct list
echo '=== QM ==='
qm list
echo '=== PGB ==='
qm guest exec 107 -- grep -n careerfolio /etc/pgbouncer/pgbouncer.ini || true
EOF

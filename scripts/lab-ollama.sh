#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
set -a
# shellcheck disable=SC1091
source "${ROOT}/.env"
set +a
sshpass -p "$PROXMOX_PASSWORD" ssh -o StrictHostKeyChecking=accept-new "${PROXMOX_USER:-root}@${PROXMOX_HOST:-192.168.29.231}" bash -s <<'EOF'
qm guest exec 120 -- bash -lc 'hostname; tailscale status --json 2>/dev/null | head -c 400; echo; ss -lntp | grep 11434 || netstat -lntp | grep 11434 || true'
EOF

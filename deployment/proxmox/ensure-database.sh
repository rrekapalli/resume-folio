#!/usr/bin/env bash
# Create the careerfolio database on pg18 when it is missing.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPLOYMENT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
ROOT_DIR="$(cd "${DEPLOYMENT_DIR}/.." && pwd)"
# shellcheck source=../lib/ensure-linux-bash.sh
source "${DEPLOYMENT_DIR}/lib/ensure-linux-bash.sh"
ensure_linux_bash "$@"

# shellcheck source=scripts/deploy-logging.sh
source "${SCRIPT_DIR}/scripts/deploy-logging.sh"
# shellcheck source=deploy-common.sh
source "${SCRIPT_DIR}/deploy-common.sh"

ACCEPT_DEFAULTS=true
RECREATE=false
careerfolio_load_config "$SCRIPT_DIR" "$ROOT_DIR"
careerfolio_init_proxmox "$SCRIPT_DIR" || exit 1

PG_VMID="${VMID_PG:-107}"
DB_NAME="${DB_NAME:-careerfolio}"
if [[ ! "$DB_NAME" =~ ^[a-z][a-z0-9_]*$ ]]; then
  log_error "DB_NAME must be a plain postgres identifier"
  exit 1
fi

pg_guest() {
  local cmd="$1"
  careerfolio_host_exec "qm guest exec ${PG_VMID} -- bash -lc $(printf '%q' "$cmd")"
}

log_info "Checking database ${DB_NAME} on pg18 (VM ${PG_VMID})"
exists="$(pg_guest "sudo -u postgres psql -tAc \"SELECT 1 FROM pg_database WHERE datname = '${DB_NAME}'\"")" || {
  log_error "qm guest exec failed on VM ${PG_VMID}"
  exit 1
}
if printf '%s' "$exists" | grep -Eq '"out-data"[[:space:]]*:[[:space:]]*"(MQ|MQo|MQow|1)'; then
  log_success "Database ${DB_NAME} already exists"
else
  log_info "Creating database ${DB_NAME}"
  created="$(pg_guest "sudo -u postgres psql -v ON_ERROR_STOP=1 -c \"CREATE DATABASE ${DB_NAME}\"")"
  printf '%s\n' "$created"
  if ! printf '%s' "$created" | grep -Eq '"exitcode"[[:space:]]*:[[:space:]]*0'; then
    log_error "CREATE DATABASE ${DB_NAME} failed"
    exit 1
  fi
  log_success "Database ${DB_NAME} is ready on pg18"
fi

log_info "Ensuring PgBouncer maps ${DB_NAME}"
pg_guest "python3 - <<'PY'
from pathlib import Path
p = Path('/etc/pgbouncer/pgbouncer.ini')
text = p.read_text() if p.exists() else ''
line = 'careerfolio = host=127.0.0.1 port=5432 dbname=careerfolio'
if 'careerfolio' not in text:
    if '[databases]' in text:
        text = text.replace('[databases]', '[databases]\\n' + line, 1)
        p.write_text(text)
        print('mapped')
    else:
        print('no-pgbouncer-ini')
else:
    print('already-mapped')
PY
sudo systemctl reload pgbouncer 2>/dev/null || sudo systemctl restart pgbouncer 2>/dev/null || true"

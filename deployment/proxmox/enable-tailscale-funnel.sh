#!/usr/bin/env bash
# Publish the CareerFolio app LXC (nginx :443) to the public internet via Tailscale Funnel.
# Funnel and Serve cannot share the same port; this replaces tailnet-only Serve on 443.
#
# Usage (from repo root, WSL / Git Bash):
#   ./deployment/proxmox/enable-tailscale-funnel.sh [VMID]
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

FLAG_ARGS=()
VMID=""
for arg in "$@"; do
  if [[ "$arg" =~ ^[0-9]+$ ]]; then
    VMID="$arg"
  else
    FLAG_ARGS+=("$arg")
  fi
done

careerfolio_parse_flags "${FLAG_ARGS[@]}"
flag_rc=$?
if [[ $flag_rc -eq 2 ]]; then
  echo "Usage: $0 [--accept-defaults] [VMID]"
  exit 0
fi
if [[ $flag_rc -ne 0 ]]; then
  echo "Usage: $0 [--accept-defaults] [VMID]"
  exit 1
fi

careerfolio_load_config "$SCRIPT_DIR" "$ROOT_DIR"
careerfolio_init_proxmox "$SCRIPT_DIR" || exit 1

VMID="${VMID:-${APP_VMID:-7502}}"

log_info "Enabling Tailscale Funnel on LXC ${VMID}"
proxmox_exec_in_container "$VMID" "tailscale funnel reset >/dev/null 2>&1 || true"
if proxmox_exec_in_container "$VMID" "tailscale funnel --bg --yes https+insecure://127.0.0.1:443"; then
  log_success "Funnel is serving https://careerfolio.tailce422e.ts.net"
else
  log_error "tailscale funnel failed. Confirm Funnel is allowed for this node in the Tailscale ACL."
  exit 1
fi

proxmox_exec_in_container "$VMID" "grep -q 'tailscale funnel --bg --yes https+insecure://127.0.0.1:443' /usr/local/bin/tailscale-autojoin.sh 2>/dev/null || printf '\nsleep 2\ntailscale funnel --bg --yes https+insecure://127.0.0.1:443 >/dev/null 2>&1 || true\n' >> /usr/local/bin/tailscale-autojoin.sh"
proxmox_exec_in_container "$VMID" "tailscale funnel status || true"

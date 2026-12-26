# CareerFolio Proxmox deployment

Two LXC containers on the local Proxmox host, cloned from the existing MoneyTree profile templates Ideate uses. A marketing-site LXC can follow the same pattern as Ideate 7203 when a site exists. Secrets stay in the repo-root `.env`.

Confirm VMIDs **7501**, **7502**, and **7503** are free before the first recreate. Do not reuse Ideate 7201–7203, BizMod 7211–7213, JurisFolio 7301–7306, Campaign Orbit 7401–7402, or templates 9001/9002.

| Role | VMID | Hostname | Clone from | Runtime |
| --- | --- | --- | --- | --- |
| API | 7501 | `careerfolio-api.tailce422e.ts.net` | `moneytree-lxc-base` (9001, Java 25) | systemd `careerfolio-api` on `:8080` |
| App | 7502 | `careerfolio.tailce422e.ts.net` | `moneytree-lxc-frontend-base` (9002, nginx) | nginx `:80`/`:443`, proxies `/v1` to the API |
| Website | 7503 | `careerfolio-web.tailce422e.ts.net` | `moneytree-lxc-frontend-base` (9002, nginx) | static nginx, when a marketing site exists |

Network: unprivileged LXC, `vmbr0` DHCP, Tailscale MagicDNS, HTTPS via `tailscale cert` on the app LXC, and Tailscale Funnel on the app LXC so `https://careerfolio.tailce422e.ts.net` is reachable from the public internet. Postgres remains `pg18.tailce422e.ts.net`, database `careerfolio`. Use the same Postgres port Ideate’s deploy uses (`6432` through PgBouncer) unless a later inventory note changes it.

Uploads and generated files live on the API LXC under `CAREERFOLIO_STORAGE_ROOT` in the lab.

## Prerequisites

- WSL Ubuntu (scripts re-exec from Git Bash). Install `sshpass`: `sudo apt-get install -y sshpass`
- Templates **9001** and **9002** already on Proxmox `192.168.29.231` (built by MoneyTree)
- Tailscale HTTPS certificates enabled: https://login.tailscale.com/admin/dns
- Repo `.env` with at least:

```
PROXMOX_PASSWORD=...
CONTAINER_PASSWORD=...
TS_AUTHKEY=tskey-auth-...
DB_PASSWORD=...
```

Optional: `TAILSCALE_API_KEY=tskey-api-...` so `--recreate` can free MagicDNS names. Optional `OLLAMA_BASE_URL` if inference is on another tailnet host (Ollama is not installed in the API LXC).

Do **not** set Spring profile `prod`. Auth is on (`CAREERFOLIO_AUTH_ENABLED=true`). Google and Microsoft client secrets and the JWT signing key stay in `.env`. See [authentication.md](./authentication.md).

## Build artifacts

When the deploy scripts exist, they follow Ideate:

```bash
./deployment/prepare-artifacts.sh
```

Writes `deployment/artifacts/careerfolio-api.jar`, `database-migrations/`, and `careerfolio-app.zip`.

## Deploy

From the repo root in WSL. First time (create LXCs):

```bash
./deploy.sh --all --build --recreate --accept-defaults
```

Later updates omit `--recreate`:

```bash
./deploy.sh --all --build --accept-defaults
```

`--all` includes the marketing website only after that container and artifact exist. Until then, deploy API and app.

## URLs

- App (Funnel / public): https://careerfolio.tailce422e.ts.net
- Website (tailnet, later): https://careerfolio-web.tailce422e.ts.net
- API health (direct): http://careerfolio-api.tailce422e.ts.net:8080/actuator/health
- API via nginx: https://careerfolio.tailce422e.ts.net/v1/

Agent conversations build and deploy to these hosts once the containers exist. Do not treat a laptop Angular server as the acceptance environment. CORS and OAuth client origins accept `https://careerfolio.tailce422e.ts.net`. Local `http://localhost:4200` is allowed only while scaffolding, with matching OAuth redirect URIs.

## SSH / debug

On the Proxmox host:

```bash
pct enter 7501
journalctl -u careerfolio-api -n 80 --no-pager
pct enter 7502
journalctl -u nginx -n 40 --no-pager
```

Inventory will live in `deployment/proxmox/deployment.conf` when the scripts are copied from Ideate.

## Copy source

Copy Ideate’s `deployment/` tree and rename hosts, VMIDs, cookie names, and artifact names. Do not copy Ideate’s OAuth clients, JWT key, or database name.

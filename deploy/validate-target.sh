#!/usr/bin/env bash
set -euo pipefail

for name in GCP_PROJECT_ID GCP_ZONE GCP_VM_NAME GCP_VM_INSTANCE_ID GCP_VM_EXTERNAL_IP GCP_VM_SSH_HOST_KEY; do
    if [[ -z "${!name:-}" ]]; then
        echo "Set $name in the production environment" >&2
        exit 1
    fi
done

invalid() {
    echo "Invalid $1 in the production environment" >&2
    exit 1
}

[[ $GCP_PROJECT_ID =~ ^[a-z][a-z0-9-]{4,28}[a-z0-9]$ ]] || invalid GCP_PROJECT_ID
for name in DB_URL DB_USERNAME DB_PASSWORD; do
    value=${!name:-}
    [[ -n $value && $value != *$'\n'* && $value != *$'\r'* ]] || invalid "$name"
done
[[ $DB_URL == jdbc:postgresql://* ]] || invalid DB_URL
[[ $GCP_ZONE =~ ^[a-z]+-[a-z]+[0-9]+-[a-z]$ ]] || invalid GCP_ZONE
[[ $GCP_VM_NAME =~ ^[a-z]([-a-z0-9]{0,61}[a-z0-9])?$ ]] || invalid GCP_VM_NAME
[[ $GCP_VM_INSTANCE_ID =~ ^[1-9][0-9]{0,19}$ ]] || invalid GCP_VM_INSTANCE_ID
python3 -c 'import ipaddress, sys; ipaddress.IPv4Address(sys.argv[1])' "$GCP_VM_EXTERNAL_IP" 2>/dev/null || invalid GCP_VM_EXTERNAL_IP
[[ $GCP_VM_SSH_HOST_KEY =~ ^ssh-ed25519\ [A-Za-z0-9+/]{68}$ ]] || invalid GCP_VM_SSH_HOST_KEY
ssh-keygen -lf - <<< "$GCP_VM_SSH_HOST_KEY" >/dev/null || invalid GCP_VM_SSH_HOST_KEY

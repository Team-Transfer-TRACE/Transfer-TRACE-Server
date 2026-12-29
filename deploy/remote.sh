#!/usr/bin/env bash
set -euo pipefail

vm=$GCP_VM_NAME
url="https://$GCP_VM_EXTERNAL_IP"
mkdir -p ~/.ssh
printf 'compute.%s %s\n' "$GCP_VM_INSTANCE_ID" "$GCP_VM_SSH_HOST_KEY" >> ~/.ssh/google_compute_known_hosts
options=(--project="$GCP_PROJECT_ID" --zone="$GCP_ZONE" --quiet --tunnel-through-iap
         --strict-host-key-checking=yes --ssh-key-expire-after=15m)
remote() {
    gcloud compute ssh "$vm" "${options[@]}" --command="$1" -- -T
}

[[ "$ORIGINS" != *$'\n'* && "$ORIGINS" != *$'\r'* ]]
printf 'TRACE_IMAGE=%s@%s\nTRACE_CORS_ALLOWED_ORIGINS=%s\n' "$IMAGE" "$DIGEST" "$ORIGINS" > .env
printf 'GCP_VM_EXTERNAL_IP=%s\n' "$GCP_VM_EXTERNAL_IP" >> .env
tar -cf "$RELEASE.tar" compose.yaml compose.prod.yaml nginx .env
gcloud compute scp "${options[@]}" "$RELEASE.tar" deploy/release.sh "$vm:~/"

run="sudo -n bash release.sh $RELEASE"
trap 'remote "$run rollback"' ERR
# The first three lines are consumed by release.sh; Docker reads the remaining token.
printf '%s\n' "$DB_URL" "$DB_USERNAME" "$DB_PASSWORD" "$GH_TOKEN" |
    remote "$run start \"\$HOME/$RELEASE.tar\" '$GITHUB_ACTOR'"
curl -fsS --retry 6 --retry-all-errors "$url/api/health" | jq -e '.data.status == "UP"'
curl -fsS "$url/v3/api-docs" | jq -e '.paths["/api/health"].get'
curl -fsS "$url/swagger-ui/index.html" > /dev/null
[[ $(curl -fsS -o /dev/null -w '%{redirect_url}' "http://$GCP_VM_EXTERNAL_IP/api/health") == "$url/api/health" ]]
remote "$run confirm"
trap - ERR

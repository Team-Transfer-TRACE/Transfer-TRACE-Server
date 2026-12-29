#!/usr/bin/env bash
set -euo pipefail

# Run via sudo on the VM. Each Actions attempt owns one release directory.
release=$1
[[ "$release" =~ ^[0-9]+-[0-9]+$ ]]
mkdir -p /opt/trace
cd /opt/trace
exec 9>/run/lock/trace-release.lock
flock -x 9

compose() {
    docker compose -p trace -f compose.yaml -f compose.prod.yaml "$@"
}

remove_release() {
    local dir=$1
    [[ "$dir" =~ ^[0-9]+-[0-9]+$ && ! -L "$dir" && -f "$dir/.trace-release" ]] || return 0
    [[ ! "$dir" -ef current ]] || return 0
    rm -rf -- "$dir"
}

case "$2" in
    start)
        [[ ! -e pending ]] || { echo "Resolve the pending release first" >&2; exit 1; }
        test -s /etc/letsencrypt/live/trace/fullchain.pem
        test -s /etc/letsencrypt/live/trace/privkey.pem
        test -d /var/www/acme
        mkdir -m 700 "$release"
        cd "$release"
        touch .trace-release
        # Read stdin before invoking Docker, which may consume the input stream.
        install -d -m 0750 -g 10001 db-secrets
        for key in DB_URL DB_USERNAME DB_PASSWORD; do
            IFS= read -r value
            test -n "$value"
            install -m 0440 -g 10001 /dev/null "db-secrets/$key"
            printf '%s' "$value" > "db-secrets/$key"
        done
        unset value
        IFS= read -r token
        test -n "$token"
        tar -xf "$3" compose.yaml compose.prod.yaml nginx .env
        [[ "$3" == */"$release.tar" ]] && rm -f -- "$3"
        compose config -q
        export DOCKER_CONFIG
        DOCKER_CONFIG=$(mktemp -d)
        trap 'rm -f "$DOCKER_CONFIG/config.json"; rmdir "$DOCKER_CONFIG"' EXIT
        printf '%s' "$token" | docker login ghcr.io -u "$4" --password-stdin
        unset token
        compose pull
        echo "$release" > ../pending
        compose up -d --wait --wait-timeout 120
        compose exec -T nginx nginx -t
        ;;
    confirm)
        [[ $(cat pending) == "$release" ]]
        previous=$(readlink current || true)
        ln -s "$PWD/$release" "$release.link"
        mv -Tf "$release.link" current
        rm pending
        for marker in */.trace-release; do
            dir=${marker%/*}
            if [[ "$dir" != "$release" && "$dir" != "${previous##*/}" ]]; then
                remove_release "$dir" || echo "Could not clean up $dir" >&2
            fi
        done
        ;;
    rollback)
        if [[ ! -f pending || $(cat pending) != "$release" ]]; then
            remove_release "$release"
            exit 0
        fi
        if [[ -L current ]]; then
            (cd current && compose up -d --wait --wait-timeout 120)
        else
            (cd "$release" && compose down)
        fi
        rm pending
        remove_release "$release"
        ;;
    *) exit 2 ;;
esac

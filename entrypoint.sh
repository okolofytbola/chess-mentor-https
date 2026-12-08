#!/bin/sh
set -e

PGDATA="/data/pgdata"
if [ ! -d "/data" ] || [ ! -w "/data" ]; then
    PGDATA="/tmp/pgdata"
fi

mkdir -p "$PGDATA" /run/postgresql
chown -R postgres:postgres "$PGDATA" /run/postgresql
chmod 700 "$PGDATA"

if [ ! -f "$PGDATA/PG_VERSION" ]; then
    su-exec postgres initdb -D "$PGDATA" -U postgres --encoding=UTF8 --locale=C
    echo "listen_addresses='127.0.0.1'" >> "$PGDATA/postgresql.conf"
    echo "port=5432" >> "$PGDATA/postgresql.conf"
    echo "shared_buffers=32MB" >> "$PGDATA/postgresql.conf"
    echo "max_connections=20" >> "$PGDATA/postgresql.conf"
fi

su-exec postgres pg_ctl -D "$PGDATA" -l /tmp/postgres.log start

for i in $(seq 1 30); do
    if su-exec postgres pg_isready -h 127.0.0.1 -p 5432 >/dev/null 2>&1; then
        break
    fi
    sleep 1
done

su-exec postgres psql -h 127.0.0.1 -p 5432 -U postgres -tc "SELECT 1 FROM pg_database WHERE datname = 'spring'" | grep -q 1 || \
    su-exec postgres psql -h 127.0.0.1 -p 5432 -U postgres -c "CREATE DATABASE spring;"
su-exec postgres psql -h 127.0.0.1 -p 5432 -U postgres -c "ALTER USER postgres WITH PASSWORD 'postgres';"

exec java -Xmx256m -XX:MaxMetaspaceSize=128m -jar /app/app.jar

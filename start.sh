#!/usr/bin/env bash
# start.sh
# Starts Postgres (Docker) and then all services in the background.
# Run from the project root:  ./start.sh
# Press Ctrl+C to stop the services. Logs are written to the logs/ folder.

ROOT="$(cd "$(dirname "$0")" && pwd)"
LOG_DIR="$ROOT/logs"
mkdir -p "$LOG_DIR"
PIDS=()

# Folder name, display name and port.
SERVICES=(
  "User-Service:user-service:8081"
  "transaction-service:transaction-service:8082"
  "game-service:game-service:8083"
)

wait_for_port() {
  local port=$1
  for _ in $(seq 1 60); do
    if (echo > "/dev/tcp/127.0.0.1/$port") 2>/dev/null; then
      return 0
    fi
    sleep 2
  done
  return 1
}

cleanup() {
  echo
  echo "Stopping the services..."
  for pid in "${PIDS[@]}"; do
    kill "$pid" 2>/dev/null
  done
  wait 2>/dev/null
  echo "Done. Stop the database with:  docker compose down"
  exit 0
}
trap cleanup INT TERM

# 1. Database (Docker)
if ! command -v docker >/dev/null 2>&1; then
  echo "Docker is not installed. Install Docker and try again."
  exit 1
fi

if ! docker info >/dev/null 2>&1; then
  echo "Docker is not running. Start Docker, wait until it is ready and try again."
  exit 1
fi

echo "Starting the database..."
if ! docker compose -f "$ROOT/docker-compose.yml" up -d --wait; then
  echo "The database could not be started. Check that port 5432 is free."
  exit 1
fi

# 2. Services, user-service first
for entry in "${SERVICES[@]}"; do
  IFS=":" read -r dir name port <<< "$entry"
  svc_dir="$ROOT/$dir"

  if [ ! -d "$svc_dir" ]; then
    echo "Cannot find the folder $dir, skipping $name."
    continue
  fi

  [ -x "$svc_dir/mvnw" ] || chmod +x "$svc_dir/mvnw"

  echo "Starting $name on port $port (log: logs/$name.log)..."
  (cd "$svc_dir" && exec ./mvnw spring-boot:run > "$LOG_DIR/$name.log" 2>&1) &
  PIDS+=($!)

  if wait_for_port "$port"; then
    echo "$name is responding on port $port."
  else
    echo "$name did not respond within 2 minutes. Check logs/$name.log for errors."
  fi
done

echo
echo "All services are started. Press Ctrl+C to stop them."
wait
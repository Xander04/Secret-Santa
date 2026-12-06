#!/usr/bin/env bash

CONFIG="config.json"

# Read one key from config.json: get_config <key> <default>
get_config() {
    local key="$1" default="$2" value=""
    if [ -f "$CONFIG" ]; then
        if command -v jq > /dev/null 2>&1; then
            value=$(jq -r --arg k "$key" '.[$k] // empty' "$CONFIG" 2>/dev/null)
        else
            # Fallback for flat JSON like { "http_port" : 8080, ... }
            value=$(grep -o "\"$key\"[[:space:]]*:[[:space:]]*[^,}]*" "$CONFIG" \
                | head -n 1 \
                | sed -E 's/^[^:]*:[[:space:]]*//; s/^"//; s/"[[:space:]]*$//; s/[[:space:]]+$//')
        fi
    fi
    echo "${value:-$default}"
}

if [ ! -f "$CONFIG" ]; then
    echo "config.json not found, using default ports."
fi

HTTP_PORT=$(get_config http_port 8080)
SSL_PORT=$(get_config ssl_port 4430)
SSL_ENABLED=$(get_config ssl_enabled false)

jars=( secret-santa*.jar )

if [ -e "${jars[0]}" ]; then
    nohup java -jar "${jars[0]}" > server.log 2>&1 &
    echo "Server Started (PID $!)."
    echo "HTTP port:  $HTTP_PORT"
    if [ "$SSL_ENABLED" = "true" ]; then
        echo "HTTPS port: $SSL_PORT"
    else
        echo "HTTPS:      disabled"
    fi
    sleep 3
    if kill -0 $! 2>/dev/null; then
        echo "Server is running."
    else
        echo "Server failed to start. Check the output above."
    fi
else
    echo "No jar file found. Please run setup.sh to build the project first."
fi
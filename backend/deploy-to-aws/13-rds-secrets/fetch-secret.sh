#!/bin/sh
# What order-api does at startup: get the JSON from Secrets Manager, connect to the database, print the connected user.
SECRET=$(aws secretsmanager get-secret-value --secret-id order-api/db --query SecretString --output text)
export PGHOST=$(echo "$SECRET" | jq -r .host) PGPORT=$(echo "$SECRET" | jq -r .port) \
       PGDATABASE=$(echo "$SECRET" | jq -r .dbname) PGUSER=$(echo "$SECRET" | jq -r .username) \
       PGPASSWORD=$(echo "$SECRET" | jq -r .password)
echo "fetched secret order-api/db, connecting to $PGHOST:$PGPORT/$PGDATABASE as user $PGUSER"
psql -tA -c "SELECT 'connected: current_user=' || current_user"

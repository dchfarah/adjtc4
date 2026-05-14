#!/bin/bash

# --- CONFIGURATION ---
GCP_PROJECT_ID=$(gcloud config get-value project)
GCP_REGION="us-central1"
PUBSUB_TOPIC="critical-feedback-topic"

# --- DEFENSIVE SECRET & ENV VAR MAPPING ---
# Fetches the actual key from Secret Manager or defaults to an instructional placeholder
SENDGRID_KEY=$(gcloud secrets versions access latest --secret="sendgrid-api-key" 2>/dev/null || echo "SG.your_actual_key_here")

# Defensive mapping for emails with descriptive fail-fast defaults
SENDER_EMAIL="${MAIL_SENDER:-MISSING_MAIL_SENDER_ENV_VAR_FROM_GCP_ENV}"
RECEIVER_EMAIL="${MAIL_RECEIVER:-MISSING_MAIL_RECEIVER_ENV_VAR_FROM_GCP_ENV}"

# Loading Secret Manager credentials or using fallback
DB_USER=$(gcloud secrets versions access latest --secret="database-user" 2>/dev/null || echo "database_username")
DB_PASS=$(gcloud secrets versions access latest --secret="database-pass" 2>/dev/null || echo "database_password")

echo -e "\033[0;34m🚀 Starting Secure Deployment with Direct Secret Access...\033[0m"

# Validation Check (Warning if using placeholder)
if [[ "$SENDGRID_KEY" == "SG.your_actual_key_here" ]]; then
    echo -e "\033[0;33m⚠️  Warning: Could not access GCP Secret 'sendgrid-api-key'.\033[0m"
    echo -e "\033[0;33mUsing default placeholder. SendGrid authentication will fail.\033[0m"
fi

# Project Build
./mvnw clean package -DskipTests

# --- 1. DEPLOY: CRITICAL ALERT HANDLER (Pub/Sub) ---
echo -e "\033[0;32m🔔 Deploying: critical-alert-handler...\033[0m"
gcloud functions deploy critical-alert-handler \
  --gen2 \
  --runtime=java21 \
  --region="${GCP_REGION}" \
  --source=. \
  --entry-point=io.quarkus.gcp.functions.QuarkusCloudEventsFunction \
  --trigger-topic="${PUBSUB_TOPIC}" \
  --set-env-vars "GOOGLE_CLOUD_PROJECT=${GCP_PROJECT_ID}" \
  --set-env-vars "QUARKUS_PROFILE=pubsub" \
  --set-env-vars="QUARKUS_GOOGLE_CLOUD_FUNCTIONS_FUNCTION=criticalAlertHandler" \
  --set-env-vars "QUARKUS_DATASOURCE_USERNAME=${DB_USER}" \
  --set-env-vars "QUARKUS_DATASOURCE_PASSWORD=${DB_PASS}" \
  --set-env-vars "SENDGRID_API_KEY=${SENDGRID_KEY}" \
  --set-env-vars "MAIL_SENDER=${SENDER_EMAIL}" \
  --set-env-vars "MAIL_RECEIVER=${RECEIVER_EMAIL}" \
  --set-secrets "DATABASE_URL=database-url:latest" \
  --memory=1Gi \
  --cpu=1 \
  --quiet

# --- 2. DEPLOY: WEEKLY REPORT HANDLER (HTTP) ---
echo -e "\033[0;32m📊 Deploying: weekly-report-handler...\033[0m"
gcloud functions deploy weekly-report-handler \
  --gen2 \
  --runtime=java21 \
  --region="${GCP_REGION}" \
  --source=. \
  --entry-point=io.quarkus.gcp.functions.http.QuarkusHttpFunction \
  --trigger-http \
  --allow-unauthenticated \
  --set-env-vars "GOOGLE_CLOUD_PROJECT=${GCP_PROJECT_ID}" \
  --set-env-vars "QUARKUS_PROFILE=prod" \
  --set-env-vars "QUARKUS_DATASOURCE_USERNAME=${DB_USER}" \
  --set-env-vars "QUARKUS_DATASOURCE_PASSWORD=${DB_PASS}" \
  --set-env-vars "SENDGRID_API_KEY=${SENDGRID_KEY}" \
  --set-env-vars "MAIL_SENDER=${SENDER_EMAIL}" \
  --set-env-vars "MAIL_RECEIVER=${RECEIVER_EMAIL}" \
  --memory=1Gi \
  --cpu=1 \
  --quiet

echo -e "\033[0;32m✅ Deployment process completed.\033[0m"
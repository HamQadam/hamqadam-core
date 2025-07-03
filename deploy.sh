#!/bin/bash

APP_NAME=hamqadam-core
IMAGE_NAME=hamqadam-core
CONTAINER_NAME=hamqadam-core
PORT=8080

echo "[`date`] 🚀 Starting deploy for $APP_NAME"

cd /root/projects/hamqadam-core || exit 1

# Pull latest code
echo "[`date`] 📥 Pulling latest changes from Git"
git pull origin main || exit 1

# Build the JAR (skip tests)
echo "[`date`] 🛠️ Building the Spring Boot project"
./mvnw clean package -DskipTests || exit 1

# Stop and remove old container
echo "[`date`] 🧹 Stopping old container"
docker stop $CONTAINER_NAME 2>/dev/null || true
docker rm $CONTAINER_NAME 2>/dev/null || true

# Remove old image
docker rmi $IMAGE_NAME 2>/dev/null || true

# Build new Docker image
echo "[`date`] 📦 Building new Docker image"
docker build -t $IMAGE_NAME . || exit 1

# Run container
echo "[`date`] 🐳 Running new Docker container"
docker run -d \
  --name $CONTAINER_NAME \
  -p $PORT:8080 \
  --network hamqadam-network \
  --restart unless-stopped \
  -e SPRING_DATA_MONGODB_URI=mongodb://admin:secret@mongo:27017/admin \
  $IMAGE_NAME || exit 1

echo "[`date`] ✅ Deployment complete"
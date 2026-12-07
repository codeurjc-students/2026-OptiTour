# ==========================================
# STEP 1: Compile Frontend
# ==========================================

FROM node:20-alpine AS frontend-build
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build


# ==========================================
# STEP 2: Pack backend + frontend in a JAR file
# ==========================================

FROM maven:3-eclipse-temurin-25 AS backend-build
WORKDIR /app/backend

COPY backend/optitour/pom.xml ./
RUN mvn dependency:go-offline -B

COPY backend/optitour/src ./src

# Now, we copy here the frontend build we did in step 1:
COPY --from=frontend-build /app/frontend/build/client ./src/main/resources/static

RUN mvn clean package -DskipTests


# ==========================================
# STEP 3: Final image
# ==========================================

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=backend-build /app/backend/target/*.jar app.jar

EXPOSE 443

ENTRYPOINT [ "java", "-jar", "app.jar" ]
# syntax=docker/dockerfile:1.7

# ============================================================
# STAGE 1 - BUILD
# ============================================================

FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /app

# Copy Maven wrapper files first for better Docker cache reuse.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Convert Windows line endings and make Maven wrapper executable.
RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw

# Download Maven dependencies.
# BuildKit cache avoids downloading the same dependencies repeatedly
# during layers within a cached Docker build.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw --batch-mode --no-transfer-progress dependency:go-offline

# Copy application source only after dependencies are prepared.
COPY src/ src/

# Build application JAR.
# Exclude auxiliary JAR files and copy the actual application JAR
# to a predictable location for the runtime stage.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw --batch-mode --no-transfer-progress clean package -DskipTests \
    && JAR_FILE="$(find target -maxdepth 1 -type f -name '*.jar' \
       ! -name 'original-*.jar' \
       ! -name '*-sources.jar' \
       ! -name '*-javadoc.jar' | head -1)" \
    && test -n "$JAR_FILE" \
    && cp "$JAR_FILE" /app/app.jar


# ============================================================
# STAGE 2 - RUNTIME
# ============================================================

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Dedicated non-root application user.
RUN useradd --system --uid 10001 --no-create-home appuser

# Copy only the final application JAR from the build stage.
COPY --from=build --chown=10001:10001 /app/app.jar /app/app.jar

# Run the application without root privileges.
USER 10001

# InventoryService
EXPOSE 8081

ENTRYPOINT ["java","-Duser.timezone=UTC","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]
# YAFVA.JAR Docker Deployment

This directory contains the Docker configuration for deploying YAFVA.JAR (Yet Another FHIR Validator Java Wrapper) as a containerized application suitable for Kubernetes deployment.

## Architecture Changes

The architecture has been updated to:
- Remove HAProxy dependency
- Create a standalone, production-ready Docker image
- Add Spring Boot Actuator for health checks
- Optimize for Kubernetes deployment
- Include proper security practices (non-root user)

## Building the Image

### Windows
```cmd
docker\build-image.bat
```

### Linux/macOS
```bash
chmod +x docker/build-image.sh
./docker/build-image.sh
```

### Manual Build
```bash
docker build -f docker/Dockerfile -t yafva-jar:latest .
```

## Running Locally

### With Docker Compose
```bash
cd docker
docker-compose up
```

### With Docker Run
```bash
docker run -p 8080:8080 yafva-jar:latest
```

## Baking FHIR packages into the image (offline use)

By default, the validator downloads the FHIR packages on the first start. To run without network access (air-gapped), bake the packages into a derived image. Set `validator.warm-up=true`: the validator then loads the core package and all IGs into the package cache (`/home/app/.fhir/packages`), and exits. The build fails if a package cannot be loaded.

`application.yaml`:
```yaml
validator:
  sv: '4.0.1'
  ig:
    - 'il.core.fhir.r4#0.17.5'   # always pin a version
  tx-server: ''                  # no terminology server when offline
```

`Dockerfile`:
```dockerfile
FROM outburnltd/yafva.jar:latest
COPY --chown=10001:10001 application.yaml /app/application.yaml
RUN java -jar /app/yafva.jar --validator.warm-up=true
```

Rules for an offline image:
- **Pin all IG versions.** With no version, `#current` or `#dev`, the validator asks the package servers for the newest version at each start. With network access, it downloads a newer package than the baked one. Without network, it uses the newest cached copy.
- **Bake with the same image version that you run.** A different validator version can use a different cache format, and then it deletes or re-indexes the cache at startup.
- **Do not mount a volume over `/home/app/.fhir`.** The volume hides the baked cache.
- **Set `tx-server` to empty.** Code validation against a terminology server (LOINC, SNOMED CT and others) is then not available.
- **Optional:** to stop all network calls (and their timeouts), use a FHIR settings file with `"prohibitNetworkAccess": true` (see `validator.settings-file-path` in [CONFIGURATION.md](../docs/CONFIGURATION.md)). Give it only at runtime, not during the warm-up.

## Kubernetes Deployment

The application is now optimized for Kubernetes deployment with:
- Health checks (liveness and readiness probes)
- Resource limits and requests
- ConfigMap for configuration
- Service for network access

### Deploy to Kubernetes
```bash
kubectl apply -f docker/k8s-deployment.yaml
```

### Verify Deployment
```bash
kubectl get pods -l app=yafva-jar
kubectl get svc yafva-jar-service
```

### Port Forward for Testing
```bash
kubectl port-forward svc/yafva-jar-service 8080:8080
```

## Health Checks

The application exposes the following health endpoints:
- `/actuator/health` - General health status
- `/actuator/health/liveness` - Liveness probe
- `/actuator/health/readiness` - Readiness probe
- `/actuator/info` - Application information
- `/actuator/metrics` - Application metrics

## Configuration

Configuration can be customized through:
1. Environment variables
2. ConfigMap (in Kubernetes)
3. Volume-mounted configuration files

### Key Environment Variables
- `JAVA_TOOL_OPTIONS` - JVM options (memory, proxy, ...), e.g. `-Xmx2g -Xms512m -Dhttps.proxyHost=proxy -Dhttps.proxyPort=8080`. See [JVM Options](../docs/CONFIGURATION.md#jvm-options).

## Security Features

- Non-root user execution
- Minimal base image (JRE instead of JDK)
- Resource limits in Kubernetes
- Health check endpoints for monitoring

## Image Details

- Base Image: `openjdk:21-jre-slim`
- Exposed Port: 8080
- Working Directory: `/app`
- User: `yafva` (non-root)
- Health Check: Built-in via Spring Boot Actuator

## Monitoring

The application includes metrics endpoints that can be scraped by Prometheus:
- `/actuator/metrics`
- `/actuator/prometheus` (if Micrometer Prometheus is added)

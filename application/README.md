# Enterprise Analytics Demo Application

A small Java 11 / Spring Boot application created to exercise the existing Automated Enterprise Deployment Platform.

## Components
- `analytics-api`: REST API for listing and adding in-memory employees.
- `analytics-web`: static employee dashboard served by Nginx; proxies `/api` to the API service.
- `analytics-data-processor`: same executable Spring Boot artifact, run with `--processor.enabled=true` for a simple batch-processing demonstration.

The employee list is in memory. It resets when the API container restarts; this is intentional for a basic CI/CD demo and is not production persistence.

## Build
Requirements: JDK 11 and Maven 3.8+.

```bash
mvn clean package
```

This creates:
- `target/analytics-api-1.0.0.jar`
- `target/analytics-data-processor-1.0.0.jar`

## Local API test
```bash
java -jar target/analytics-api-1.0.0.jar
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/employees
curl -X POST http://localhost:8080/api/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"Gukan","role":"DevOps Learner","department":"Platform"}'
```

Run the processor:
```bash
java -jar target/analytics-data-processor-1.0.0.jar --processor.enabled=true
```

## Prepare the existing Docker build context
From the root of your infrastructure repository, after extracting this application into an `application/` directory:

```bash
cd application
mvn clean package
cd ..
cp application/target/analytics-api-1.0.0.jar product-docker/target/
cp application/target/analytics-data-processor-1.0.0.jar product-docker/target/
cp application/web/dist/index.html product-docker/dist/
cp application/product-docker-integration/nginx.conf product-docker/nginx.conf
cp application/product-docker-integration/application-prod.yml product-docker/application-prod.yml
```

Ensure `product-docker/target/` and `product-docker/dist/` exist first (`mkdir -p product-docker/target product-docker/dist`).

## Important integration note
The repository's current Dockerfile copies the processor JAR but starts it without `--processor.enabled=true`. Update the `data-processor` target entrypoint to:

```dockerfile
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "app.jar", "--processor.enabled=true"]
```

The existing API target expects the external `application-prod.yml`; the file above supplies it. The Nginx config listens on port 8080 and proxies `/api/` to the Kubernetes Service named `analytics-api`.

The existing Jenkinsfile currently checks out a separate application repository and assumes its Maven artifacts are copied into the infrastructure checkout. Once this source is committed into your infrastructure repository under `application/`, the Jenkins checkout/build/copy steps must be adjusted to use that path instead of the placeholder external repository. Do not run the existing Jenkins pipeline unchanged yet.

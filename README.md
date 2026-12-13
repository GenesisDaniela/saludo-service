# saludo-service

Trabajo K8S de Arquitectura de Software, Universidad de La Sabana. Un microservicio básico con su imagen Docker, su chart de Helm y el pipeline que lo despliega en Kubernetes con ArgoCD.

**Integrantes:** Genesis Daniela Vargas Jauregui y Daniela Juliana Sanchez Bayona.

## El microservicio

Una API en Java 21 y Spring Boot:

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/hola` | Saludo con la versión, el entorno y el pod que responde |
| GET | `/chao` | Despedida con los mismos datos |
| GET | `/actuator/health/liveness` | Sonda de vida |
| GET | `/actuator/health/readiness` | Sonda de disponibilidad |

```json
{"mensaje":"Hola","version":"1.0.1","entorno":"dev","pod":"saludo-dev-5b8c489985-dlxng"}
```

## Correrlo localmente

Con Java 21:

```bash
./gradlew test
./gradlew bootRun
```

Con Docker:

```bash
docker build -t saludo-service .
docker run --rm -p 8080:8080 saludo-service
```

## Flujo CI/CD

```mermaid
flowchart LR
    dev([Commit en main]) --> ci[GitHub Actions]
    ci -->|imagen y chart 1.0.N| ghcr[(GHCR)]
    ci -->|actualiza la versión| git[(saludo-gitops)]
    subgraph k8s [Clúster de Kubernetes]
        argo[ArgoCD] --> pods[Pods]
    end
    argo -->|revisa cada minuto| git
    argo -->|descarga el chart| ghcr
    pods -->|descargan la imagen| ghcr
```

El pipeline no tiene acceso al clúster. Solo cambia la versión en [saludo-gitops](https://github.com/GenesisDaniela/saludo-gitops), y ArgoCD aplica ese cambio desde adentro. Hay dos repositorios porque el código y la configuración de los ambientes cambian en momentos distintos.

El pipeline está en [ci-cd.yml](.github/workflows/ci-cd.yml):

| Job | Cuándo corre | Qué hace |
|---|---|---|
| Test and scan | Pull request y commit en `main` | Pruebas, validación del chart, prueba de humo del contenedor y escaneo con Trivy |
| Publish image and chart | Commit en `main` | Publica la imagen para amd64 y arm64 con su SBOM, la firma con cosign y publica el chart |
| Deploy to dev | Commit en `main` | Escribe la nueva versión en `envs/dev` de saludo-gitops |

La imagen y el chart comparten la versión `1.0.N`, donde N es el número de ejecución del pipeline. Si un job falla, los siguientes no corren y el ambiente se queda en la versión anterior.

El único secreto es `GITOPS_DEPLOY_KEY`, una llave SSH que solo puede escribir en saludo-gitops.

## Chart de Helm

El [chart](chart) incluye Deployment, Service, ConfigMap, HorizontalPodAutoscaler y PodDisruptionBudget. Los valores por defecto están en [values.yaml](chart/values.yaml) y cada ambiente sobrescribe los suyos en saludo-gitops.

Decisiones principales:

- **Escalar por CPU al 78 %.** La JVM reserva memoria al arrancar y no la devuelve, así que escalar por memoria crearía pods sin necesidad.
- **Límite de memoria, pero no de CPU.** Sin memoria el pod se cae; sin CPU solo responde más lento.
- **Despliegue sin cortes.** Un pod viejo solo se retira cuando el nuevo está listo, y espera 5 segundos antes de apagarse.
- **Contenedor restringido.** Corre sin root, con el disco en solo lectura y sin acceso a la API de Kubernetes.

## Prueba de carga

[load.js](k6/load.js) simula 40 usuarios durante dos minutos y medio. Exige menos del 0.5 % de errores y un p95 menor a 500 ms:

```bash
kubectl -n saludo-prod run k6 --image=grafana/k6:2.4.0 --restart=Never --rm -i --env=BASE_URL=http://saludo-prod -- run --quiet - < k6/load.js
```

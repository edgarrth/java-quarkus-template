
# Quarkus Payment Processing Template

Template de microservicio **full Quarkus** para una PoC de procesamiento de pagos. Implementa autorización de pagos con arquitectura hexagonal, DDD, REST API, PostgreSQL, Flyway, Panache, REST Client, Fault Tolerance, Kafka, Health, OpenAPI y Docker Compose.

# Funcionalidad

El caso de uso principal es autorizar un pago:

1. El cliente envía una solicitud REST a `/v1/payments/authorizations`.
2. El microservicio crea el aggregate `Payment`.
3. Llama a un mock de adquirente mediante REST Client Quarkus.
4. Persiste el pago en PostgreSQL usando Hibernate ORM con Panache.
5. Si el pago fue autorizado, publica `PaymentAuthorizedEvent` en Kafka.
6. Devuelve una respuesta `AUTHORIZED` o `DECLINED`.

# Stack técnico

- Java 25
- Quarkus 3.36.3
- Maven
- RESTEasy Reactive / Quarkus REST
- Hibernate ORM con Panache
- PostgreSQL 17
- Flyway
- Quarkus REST Client Jackson
- SmallRye Reactive Messaging Kafka
- MicroProfile Fault Tolerance
- SmallRye Health
- SmallRye OpenAPI / Swagger UI
- Micrometer Prometheus
- Docker Compose

# Arquitectura

```mermaid
flowchart LR
    Client[Postman / curl] --> API[PaymentAuthorizationResource]
    API --> UC[AuthorizePaymentService]
    UC --> Domain[Payment Aggregate]
    UC --> RepoPort[PaymentRepository Port]
    RepoPort --> RepoAdapter[PanachePaymentRepository]
    RepoAdapter --> DB[(PostgreSQL)]
    UC --> AcquirerPort[AcquirerGateway Port]
    AcquirerPort --> RestAdapter[RestAcquirerGateway]
    RestAdapter --> Mock[MockAcquirerResource]
    UC --> EventPort[PaymentEventPublisher Port]
    EventPort --> KafkaAdapter[KafkaPaymentEventPublisher]
    KafkaAdapter --> Kafka[(Kafka payment-events)]
```

# Estructura del proyecto

```text
.
├── pom.xml
├── README.md
├── src
│   ├── main
│   │   ├── java/com/axiz/template/payments
│   │   │   ├── domain                # Modelo de dominio puro
│   │   │   ├── application           # Casos de uso y puertos
│   │   │   └── adapter               # REST, persistence, clients, messaging
│   │   └── resources
│   │       ├── application.yml
│   │       └── db/migration          # Flyway migrations
│   └── test
└── infraestructura
    ├── docker-compose.yml
    ├── docker
    │   ├── Dockerfile.jvm
    │   └── Dockerfile.native
    ├── datasets
    └── request-response
```

# Código principal

## `PaymentAuthorizationResource`

Adapter inbound REST. Recibe el request HTTP, valida el JSON y delega al caso de uso.

## `AuthorizePaymentService`

Caso de uso principal. Coordina el flujo de autorización, llama al adquirente, persiste el pago y publica eventos.

## `Payment`

Aggregate del dominio. Contiene las reglas básicas para recibir, autorizar y declinar pagos.

## `RestAcquirerGateway`

Adapter outbound hacia el adquirente. Usa Quarkus REST Client y MicroProfile Fault Tolerance.

## `PanachePaymentRepository`

Adapter outbound de persistencia. Traduce entre `Payment` de dominio y `PaymentEntity` JPA/Panache.

## `KafkaPaymentEventPublisher`

Adapter outbound de mensajería. Publica eventos a Kafka usando `MutinyEmitter`.

# Levantar infraestructura

Desde la raíz del proyecto:

```bash
cd infraestructura
docker compose up -d
```
exportar java jdk

```bash
export JAVA_HOME=/usr/lib/jvm/jdk-25.0.3-oracle-x64
export PATH=$JAVA_HOME/bin:$PATH
```

Esto levanta:

- PostgreSQL en `localhost:5432`
- Kafka en `localhost:9092`
- Topic `payment-events`

Para apagar y borrar datos:

```bash
docker compose down -v
```

# Ejecutar el proyecto en dev mode

Desde la raíz del proyecto:

```bash
mvn clean quarkus:dev
```

La API queda en:

```text
http://localhost:8093
```

Dev UI:

```text
http://localhost:8093/q/dev-ui
```

Swagger UI:

```text
http://localhost:8093/q/swagger-ui
```

# Probar autorización de pago

```bash
curl -X POST http://localhost:8092/v1/payments/authorizations \
  -H "Content-Type: application/json" \
  -d '{
    "merchantId":"11111111-1111-1111-1111-111111111111",
    "paymentMethodId":"22222222-2222-2222-2222-222222222222",
    "amount":125.50,
    "currency":"PEN"
  }'
```

Respuesta esperada:

```json
{
  "paymentId": "<uuid>",
  "status": "AUTHORIZED",
  "amount": 125.50,
  "currency": "PEN",
  "authorizationCode": "AUTH-XXXXXXXX",
  "reason": null
}
```

# Consultar base de datos

```bash
docker exec -it payments-postgres psql -U payments -d paymentsdb
```

```sql
SELECT id, amount, currency, status, authorization_code, created_at
FROM payments
ORDER BY created_at DESC;
```

# Consumir eventos Kafka

```bash
docker exec -it payments-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic payment-events \
  --from-beginning
```

# Build JVM

```bash
mvn clean package
java -jar target/quarkus-app/quarkus-run.jar
```

# Build nativo

Requiere GraalVM o Mandrel con `native-image` instalado.

```bash
mvn clean package -Dnative
```

# Empaquetar imagen Docker JVM

```bash
mvn clean package
docker build -f infraestructura/docker/Dockerfile.jvm -t quarkus-payment-processing-template:jvm .
```

# Notas Quarkus importantes

- El modo `mvn quarkus:dev` abre una consola interactiva normal de Quarkus.
- Se detiene con `Ctrl + C`.
- En WSL puede aparecer `xdg-open` no encontrado; no afecta la ejecución.
- Este template evita Lombok y MapStruct para ser más idiomático con Java moderno: records, constructores explícitos y adapters simples.

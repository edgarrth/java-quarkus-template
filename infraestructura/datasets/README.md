# Datasets de la PoC

Esta carpeta contiene datos semilla para probar el flujo de autorización de pagos.

## Datos incluidos

- `seed.sql`: merchant y método de pago demo.
- `sample-payment-authorized-event.json`: ejemplo del evento Kafka esperado.

## Cómo precargar datos

La PoC usa Flyway, por lo que los datos principales ya se cargan con:

```bash
mvn quarkus:dev
```

Si quieres ejecutar el script manualmente:

```bash
docker exec -i payments-postgres psql -U payments -d paymentsdb < infraestructura/datasets/seed.sql
```

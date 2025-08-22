# Ecom SaaS (Backend) — Base Multi-Módulo

Stack: **Java 21**, **Spring Boot 3.4.x**, **PostgreSQL**, **Flyway**, **Lombok**, **JWT**, **OpenAPI**.

## Rodando localmente

1. Suba dependências:
```bash
docker compose up -d
```

2. Execute a aplicação:
```bash
./mvnw spring-boot:run -pl ecom-api -am
```

OpenAPI/Swagger UI: http://localhost:8080/swagger-ui/index.html

## Módulos

- `ecom-common`: utilidades compartilhadas
- `ecom-auth`: usuários, roles, JWT service
- `ecom-tenancy`: tenant, plano, assinatura, filtro de tenant
- `ecom-billing`: abstrações de pagamento
- `ecom-catalog`: categorias, produtos, variantes
- `ecom-orders`: pedidos
- `ecom-payments`: pagamentos (entidade)
- `ecom-integrations-bling`: stub do cliente Bling
- `ecom-api`: app final (controllers e configs)

# Arquitectura — LaSuperLista

## 1. Visión general

LaSuperLista está compuesta por un frontend, un API Gateway y dos microservicios de negocio, cada uno con su propia base de datos PostgreSQL. No hay comunicación directa entre bases de datos ni entidades compartidas entre servicios: toda comunicación entre servicios ocurre vía HTTP/REST.

## 2. Diagrama de servicios

```mermaid
flowchart TD
    subgraph Client["Cliente"]
        FE["Frontend Web<br/>Next.js + TypeScript + Tailwind + shadcn/ui<br/>puerto 3000"]
    end

    subgraph Gateway["API Gateway"]
        GW["Spring Cloud Gateway<br/>puerto 8080"]
    end

    subgraph Services["Microservicios de negocio"]
        CS["Catalog Service<br/>Spring Boot<br/>puerto 8081"]
        SS["Shopping Service<br/>Spring Boot<br/>puerto 8082"]
    end

    subgraph Data["Persistencia"]
        CDB[("catalog_db<br/>PostgreSQL<br/>puerto 5433")]
        SDB[("shopping_db<br/>PostgreSQL<br/>puerto 5434")]
    end

    FE -->|"HTTP/REST"| GW
    GW -->|"/api/catalog/**"| CS
    GW -->|"/api/shopping/**"| SS
    SS -->|"HTTP/REST<br/>(valida productos)"| CS
    CS --> CDB
    SS --> SDB
```

> Si tu visor no renderiza Mermaid (por ejemplo un editor sin plugin), en GitHub este diagrama se ve automáticamente. Alternativa en texto plano más abajo.

### Diagrama alternativo (texto plano)

```text
Frontend Web
Next.js + TypeScript + Tailwind + shadcn/ui  (puerto 3000)
              |
              v
API Gateway
Spring Cloud Gateway  (puerto 8080)
       |                              |
       v                              v
Catalog Service                Shopping Service
(puerto 8081)                  (puerto 8082)
Productos                      Pendientes
Categorías                     Compras
Sugerencias                    Stock
       ^                       Historial
       |                              |
       +------ valida productos ------+
       |                              |
       v                              v
catalog_db                     shopping_db
PostgreSQL (5433)              PostgreSQL (5434)
```

## 3. Responsabilidades por componente

### Frontend (Next.js)
- Única puerta de entrada visual para el usuario.
- Se comunica exclusivamente con el API Gateway (nunca directo a los microservicios).
- No contiene lógica de negocio: valida formularios y formatea datos para mostrar (ej. fechas relativas).

### API Gateway (Spring Cloud Gateway)
- Único punto de entrada HTTP para el frontend.
- Enruta requests a Catalog Service y Shopping Service según el path (`/api/catalog/**`, `/api/shopping/**`).
- Gestiona CORS, logging y correlation ID.
- **No contiene reglas de negocio.**

### Catalog Service
- Dueño del dominio de **productos** y **categorías**.
- Responsable de normalización de nombres y prevención de duplicados.
- Expone búsqueda y sugerencias para el autocomplete del frontend.
- No sabe nada sobre pendientes, stock, compras ni historial.

### Shopping Service
- Dueño del dominio de **pendientes**, **stock** e **historial de movimientos**.
- Guarda `productId` como referencia al catálogo, más un snapshot de nombre/categoría para lectura rápida e historial (evita un round-trip a Catalog Service en cada lectura).
- Valida contra Catalog Service (vía REST) que un producto exista antes de agregarlo a pendientes.

## 4. Comunicación entre servicios

Para el MVP toda la comunicación es **REST síncrona**, sin mensajería asíncrona (Kafka/RabbitMQ quedan fuera del MVP, ver `docs/adr/0001-arquitectura-microservicios.md`).

```text
Frontend → API Gateway → Shopping Service → Catalog Service
```

Ejemplo de flujo: agregar un producto nuevo a pendientes.

1. El frontend llama `POST /api/catalog/products` a través del Gateway → Catalog Service crea (o reutiliza) el producto.
2. El frontend llama `POST /api/shopping/pending` con el `productId` obtenido → Shopping Service llama internamente a Catalog Service para validar que el producto existe.
3. Shopping Service persiste el ítem pendiente con snapshot de nombre y categoría.

## 5. Bases de datos

| Base de datos | Dueño | Contiene |
| --- | --- | --- |
| `catalog_db` | Catalog Service | `products`, `categories` |
| `shopping_db` | Shopping Service | `shopping_list_items`, `stock_items`, `stock_movements` |

Cada base corre en su propio contenedor Postgres (ver `docs/adr/0001-arquitectura-microservicios.md` y la US-02 del plan de acción). No existen foreign keys ni joins entre `catalog_db` y `shopping_db`: la relación entre un `stock_item` y su producto se resuelve por `product_id` + snapshot, no por join cruzado.

## 6. Fuera de alcance del MVP

No forman parte de esta arquitectura inicial (ver sección 15 de la definición del proyecto y el backlog del plan de acción):

- Mensajería asíncrona (Kafka, RabbitMQ).
- Caché distribuido (Redis).
- Búsqueda avanzada (Elasticsearch).
- Service discovery (Eureka) — las rutas del Gateway son estáticas.
- Autenticación/autorización real (Keycloak, OAuth2/OIDC, JWT).

## 7. Referencias

- Contratos de API: [`docs/api-contracts/`](./api-contracts/)
- Decisiones de arquitectura: [`docs/adr/`](./adr/)
- Definición completa del proyecto y roadmap: `README.md` / plan de acción

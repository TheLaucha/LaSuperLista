# Contratos de API

Contratos tentativos (pre-implementación) de los endpoints de cada microservicio, en formato OpenAPI 3.0.

- [`catalog-service.yaml`](./catalog-service.yaml) — Productos y categorías.
- [`shopping-service.yaml`](./shopping-service.yaml) — Pendientes, stock e historial.

## Estado

Estos archivos son un **contrato de referencia** para guiar la implementación de la Fase 2 y Fase 3 del plan de acción. No están generados desde código.

Una vez implementado cada servicio con `springdoc-openapi` (US-13 y US-25), el contrato "real" y siempre actualizado queda disponible en:

```text
http://localhost:8081/v3/api-docs        # Catalog Service (JSON)
http://localhost:8081/swagger-ui.html    # Catalog Service (UI)

http://localhost:8082/v3/api-docs        # Shopping Service (JSON)
http://localhost:8082/swagger-ui.html    # Shopping Service (UI)
```

Cuando eso ocurra, estos archivos pueden actualizarse manualmente para que sigan sirviendo como referencia rápida sin tener que levantar los servicios, o reemplazarse por un export del `api-docs` real.

## Cómo visualizar estos archivos

- **VS Code**: extensión "OpenAPI (Swagger) Editor".
- **Online**: pegar el contenido en [editor.swagger.io](https://editor.swagger.io).
- **CLI rápido** (con Docker, sin instalar nada):
  ```bash
  docker run -p 8090:8080 -e SWAGGER_JSON=/foo/catalog-service.yaml \
    -v $(pwd)/docs/api-contracts:/foo swaggerapi/swagger-ui
  # abrir http://localhost:8090
  ```

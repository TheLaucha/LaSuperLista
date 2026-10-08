# ADR-0001: Adoptar una arquitectura de microservicios (Catalog Service + Shopping Service + API Gateway)

## Estado

Aceptado — 2026-09-14

## Contexto

LaSuperLista es una aplicación para gestionar la lista de supermercado y el stock del hogar. El dominio se puede dividir claramente en dos responsabilidades:

1. **Catálogo**: qué productos y categorías existen, cómo se llaman, cómo se evitan duplicados y cómo se buscan.
2. **Compras/Stock**: qué hay que comprar, qué se compró, cuándo, y qué hay disponible en casa.

Además de resolver el problema del usuario, el proyecto tiene un objetivo explícito de aprendizaje: practicar una arquitectura de microservicios realista con Java, Spring Boot, Next.js, PostgreSQL, Docker y, más adelante, Kubernetes/OpenShift, de cara a un portfolio profesional.

Para una app de este tamaño y para un solo desarrollador, un monolito modular sería perfectamente viable y más rápido de construir. La decisión de ir por microservicios no está motivada por necesidad de escala, sino por el objetivo de aprendizaje del proyecto.

## Decisión

Se adopta una arquitectura de microservicios compuesta por:

- **Catalog Service** (Spring Boot): dueño exclusivo de productos y categorías.
- **Shopping Service** (Spring Boot): dueño exclusivo de pendientes, stock e historial de movimientos.
- **API Gateway** (Spring Cloud Gateway): único punto de entrada HTTP para el frontend; enruta, gestiona CORS y correlation ID, sin lógica de negocio.
- **Frontend** (Next.js): consume exclusivamente al API Gateway.

Reglas de diseño:

- Cada microservicio tiene su propia base de datos PostgreSQL (`catalog_db`, `shopping_db`), en contenedores separados. No hay queries cruzadas entre bases ni entidades JPA compartidas entre servicios (ver ADR relacionado sobre bases de datos separadas en Docker Compose, historia US-02 del plan de acción).
- Toda comunicación entre servicios es **REST síncrona** para el MVP (`Shopping Service` valida productos llamando a `Catalog Service`). No se incorpora mensajería asíncrona (Kafka/RabbitMQ) en esta etapa.
- No se incorpora service discovery (Eureka): las rutas del Gateway son estáticas, ya que la topología de servicios es fija y conocida.
- `Shopping Service` guarda un snapshot de nombre y categoría del producto (además del `productId`) para evitar dependencia de lectura constante hacia `Catalog Service` y para preservar el historial aunque un producto cambie de nombre en el futuro.

## Alternativas consideradas

### Monolito modular
Un único proyecto Spring Boot con paquetes bien separados (`catalog`, `shopping`) y una sola base de datos.

- **Ventajas**: mucho más simple y rápido de construir; sin latencia de red entre módulos; transacciones ACID naturales entre dominios.
- **Por qué no se eligió**: no cumple el objetivo de aprendizaje del proyecto (practicar arquitectura de microservicios realista, comunicación entre servicios, despliegue independiente en Kubernetes/OpenShift). Queda como alternativa válida si en algún momento el mantenimiento de dos servicios resulta desproporcionado para el valor que aportan.

### Microservicios con mensajería asíncrona desde el inicio (Kafka/RabbitMQ)
Comunicación por eventos entre `Shopping Service` y `Catalog Service` desde el MVP.

- **Ventajas**: mejor desacoplamiento, mejor tolerancia a fallos del otro servicio, patrón más realista para sistemas de alta escala.
- **Por qué no se eligió (todavía)**: agrega complejidad operativa (broker, consumidores, manejo de eventos duplicados/fuera de orden) que no aporta valor de aprendizaje incremental en el MVP. REST síncrono es suficiente para validar el flujo de negocio primero. Queda documentado como evolución futura (ver sección "Fuera del MVP" del plan de acción).

## Consecuencias

**Positivas**
- Cada servicio se puede desarrollar, testear y desplegar de forma independiente.
- El límite de dominio (catálogo vs. compras/stock) queda forzado por la arquitectura, no solo por convención de código.
- Prepara el terreno para practicar Docker, Kubernetes/OpenShift, CI/CD y observabilidad de forma realista en las fases posteriores del roadmap.

**Negativas / trade-offs asumidos**
- Mayor complejidad operativa que un monolito: más proyectos, más contenedores, más configuración.
- No hay transacciones distribuidas: si `Catalog Service` no responde, `Shopping Service` debe manejar ese error explícitamente (por ejemplo, al validar un producto antes de agregarlo a pendientes).
- Acoplamiento temporal por dependencia síncrona: si `Catalog Service` está caído, ciertas operaciones de `Shopping Service` (como agregar un pendiente nuevo) fallarán. Se acepta este trade-off para el MVP; una evolución futura con eventos asíncronos podría mitigarlo.

## Referencias

- Plan de acción del proyecto — Fases 1 a 4.
- `docs/architecture.md` — diagrama y detalle de componentes.
- `docs/api-contracts/` — contratos REST entre Gateway, Catalog Service y Shopping Service.

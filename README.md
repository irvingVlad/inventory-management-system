# Inventory Management System

API REST de gestión de inventario con autenticación JWT, control de acceso por roles y auditoría de cada movimiento de stock.

[![CI](https://github.com/irvingVlad/inventory-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/irvingVlad/inventory-management-system/actions/workflows/ci.yml)

## Stack
- Java 21, Spring Boot 4, Spring Security, Spring Data JPA
- PostgreSQL 16 (Docker Compose)
- JWT (jjwt) + BCrypt
- Maven, Lombok

## Funcionalidades
- Login con JWT (sesiones stateless); el alta de usuarios la hace un ADMIN
- Roles `ADMIN` y `EMPLEADO`
- CRUD de categorías y productos
- Movimientos de inventario (ENTRADA / SALIDA) con historial: stock anterior, stock resultante, motivo, usuario y fecha
- Manejo global de errores con respuestas JSON consistentes

## Frontend
Interfaz en React + TypeScript que consume esta API: [inventory-frontend](https://github.com/irvingVlad/inventory-frontend).

## Cómo ejecutarlo
```bash
docker compose up -d
cp .env.example .env        # y completa JWT_SECRET y ADMIN_PASSWORD
                            # opcional: SWAGGER_ENABLED=true para activar la documentación OpenAPI
./mvnw spring-boot:run
```
La API corre en `http://localhost:8081`. Al arrancar se crea el usuario `admin` con la contraseña de `ADMIN_PASSWORD`.

## Endpoints principales
| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register` | ADMIN |
| POST | `/api/auth/login` | Público (con límite de intentos fallidos) |
| GET/POST/PUT/DELETE | `/api/categorias`, `/api/productos` | Según rol |
| POST | `/api/productos/{id}/movimientos` | ADMIN, EMPLEADO |
| GET | `/api/productos/{id}/movimientos` | Autenticado |

## Decisiones de seguridad (OWASP Top 10)
- **A01 Broken Access Control:** reglas por rol en `SecurityConfig`; un EMPLEADO no puede borrar productos (responde 403).
- **A02 Cryptographic Failures:** contraseñas con BCrypt; el secreto JWT y la contraseña del admin vienen de variables de entorno, nunca del repositorio.
- **A03 Injection:** acceso a datos solo con JPA/consultas parametrizadas; entradas validadas con Bean Validation en los DTO.
- **A07 Authentication Failures:** JWT firmado con HMAC, sin sesiones en servidor; límite de intentos fallidos de login por IP.
- **Integridad de datos:** las salidas de stock usan bloqueo pesimista (`SELECT ... FOR UPDATE`) dentro de una transacción, para que dos peticiones simultáneas no dejen el stock en negativo.

## Auditoría de seguridad
Revisé la API con **OWASP ZAP** (escaneo activo con token de admin, contra la especificación OpenAPI) y con una **revisión manual del código**. ZAP encontró solo 1 aviso de riesgo bajo, así que los hallazgos más importantes salieron de la revisión manual: cada uno se demostró con una prueba, se corrigió y se repitió la prueba.

| # | Hallazgo | Riesgo | Antes | Después |
|---|---|---|---|---|
| 1 | **Registro público** (A01): `/api/auth/register` permitía a cualquiera crear una cuenta EMPLEADO | Alto | Un desconocido creó `intruso1` y registró un movimiento de stock (17 → 18) | Sin token responde 401; con rol EMPLEADO, 403. Solo ADMIN crea usuarios |
| 2 | **Login sin límite de intentos** (A07) | Medio | 30 contraseñas incorrectas seguidas: 30 respuestas 401, sin freno | 5 respuestas 401 y 25 respuestas 429; el usuario legítimo entra pasado un minuto |
| 3 | **Documentación pública** (A05): Swagger y `/v3/api-docs` abiertos | Medio | Visibles para cualquiera | Apagados por defecto (404); se activan solo con `SWAGGER_ENABLED=true` |
| 4 | **Sobrescritura por `id`** (A01/A04): `POST /api/productos` aceptaba el `id` del cliente | Medio | Un POST con `id=1` pisó el producto 1 y subió su stock a 999 sin dejar movimiento en la auditoría | El servidor ignora el `id` del cliente; el producto existente no cambia |
| 5 | **Falta `Cross-Origin-Resource-Policy`** (aviso de ZAP 90004) | Bajo | 1 advertencia | Cabecera `same-origin` en todas las respuestas; sin advertencias |

**Resultado de ZAP:** antes, 1 advertencia y 119 reglas aprobadas; después, 0 advertencias y 120 aprobadas (14 URLs importadas de la especificación OpenAPI en el segundo escaneo). Los reportes crudos no se publican porque contienen el token de la prueba.

**Lo que esta auditoría no cubre:** ZAP no detecta fallos de lógica ni de permisos, por eso la revisión manual. Quedan pendientes conocidos: el token dura 24 horas y no se puede revocar; el límite de intentos vive en memoria (se reinicia con el servidor y no se comparte entre instancias; en producción iría en Redis o en un gateway); no hay HTTPS en local.

## Limitaciones conocidas
- Los errores 403/404 de rutas usan el formato por defecto de Spring, no el de `ApiError`.
- Los formularios para crear y editar productos y categorías aún no existen en el frontend (solo vía API).
- Las pruebas requieren PostgreSQL (en CI se usa un contenedor; en local, `docker compose up -d`).

## Autor
Irving Vladimir Pérez Javier, [LinkedIn](https://www.linkedin.com/in/irving-vladimir-perez-javier-593a3972) · [GitHub](https://github.com/irvingVlad)


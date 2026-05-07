# Inventario Microservicio

[![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen?logo=spring)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9+-red?logo=apache-maven)](https://maven.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue?logo=docker)](https://www.docker.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

Microservicio REST para la gestión integral de inventarios: bodegas, proveedores, movimientos de stock (entradas, salidas, transferencias), kardex y control de stock en tiempo real.

---

## Tabla de Contenidos

- [Arquitectura](#arquitectura)
- [Tecnologías](#tecnologías)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Requisitos Previos](#requisitos-previos)
- [Configuración](#configuración)
- [Ejecución](#ejecución)
  - [Local](#local)
  - [Docker](#docker)
- [API Reference](#api-reference)
  - [Bodegas](#bodegas)
  - [Proveedores](#proveedores)
  - [Movimientos](#movimientos)
- [Base de Datos](#base-de-datos)
- [Tests](#tests)
- [Variables de Entorno](#variables-de-entorno)
- [Modelo de Datos](#modelo-de-datos)
- [Contribuir](#contribuir)

---

## Arquitectura

```
┌──────────────────────────────────────────────────────┐
│                   API Gateway / LB                    │
└────────────────────────┬─────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────┐
│              Inventario Microservicio                 │
│  ┌──────────┐  ┌──────────┐  ┌───────────────────┐  │
│  │ Bodega   │  │Proveedor │  │  Movimiento       │  │
│  │Controller│  │Controller│  │  Controller       │  │
│  └────┬─────┘  └────┬─────┘  └────────┬──────────┘  │
│       │              │                │              │
│  ┌────▼─────┐  ┌────▼─────┐  ┌───────▼──────────┐  │
│  │ Bodega   │  │Proveedor │  │  Movimiento      │  │
│  │ Service  │  │ Service  │  │  Service         │  │
│  └────┬─────┘  └────┬─────┘  └───────┬──────────┘  │
│       │              │                │              │
│  ┌────▼──────────────▼────────────────▼──────────┐  │
│  │              JPA Repositories                  │  │
│  └────────────────────┬──────────────────────────┘  │
└───────────────────────┼─────────────────────────────┘
                        ▼
              ┌──────────────────┐
              │    MySQL 8.0     │
              │  (bodegas, etc.) │
              └──────────────────┘
```

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 25 (Eclipse Temurin) |
| Spring Boot | 4.0.6 |
| Spring Data JPA | Hibernate ORM |
| Spring Web MVC | REST Controllers |
| Bean Validation | Jakarta Validation |
| Lombok | Auto-generación de boilerplate |
| MySQL | 8.0+ Connector |
| Maven | 3.9+ |
| JUnit 5 + Mockito | Testing |
| Docker | Containerización |

## Estructura del Proyecto

```
src/
├── main/java/com/inventario/inventario/
│   ├── config/
│   │   └── CorsConfig.java          # Configuración CORS
│   ├── controller/
│   │   ├── BodegaController.java    # API REST /api/v1/bodegas
│   │   ├── MovimientoController.java# API REST /api/v1/movimientos
│   │   └── ProveedorController.java # API REST /api/v1/proveedores
│   ├── dto/
│   │   ├── BodegaRequestDTO.java    # DTOs de entrada con validaciones
│   │   ├── BodegaResponseDTO.java   # DTOs de salida
│   │   ├── MovimientoRequestDTO.java
│   │   ├── MovimientoResponseDTO.java
│   │   ├── ProveedorRequestDTO.java
│   │   ├── ProveedorResponseDto.java
│   │   ├── TransferenciaRequestDTO.java
│   │   └── ErrorResponseDTO.java    # Respuestas de error estandarizadas
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java # Manejo centralizado de errores
│   │   ├── BodegaNotFoundException.java
│   │   ├── ProveedorNotFoundException.java
│   │   ├── StockInsuficienteException.java
│   │   └── TransferenciaInvalidaException.java
│   ├── model/
│   │   ├── Bodega.java              # Entidad JPA → tabla bodegas
│   │   ├── MovimientoInventario.java# Entidad JPA → movimientos_inventario
│   │   ├── Proveedor.java           # Entidad JPA → tabla proveedores
│   │   └── enums/
│   │       └── TipoMovimiento.java  # ENUM: ENTRADA, SALIDA, AJUSTE, TRASLADO
│   ├── repository/
│   │   ├── BodegaRepository.java
│   │   ├── MovimientoInventarioRepository.java
│   │   └── ProveedorRepository.java
│   ├── service/
│   │   ├── BodegaService.java       # Lógica CRUD bodegas (soft-delete)
│   │   ├── MovimientoService.java   # Entradas, salidas, transferencias, kardex
│   │   └── ProveedorService.java    # Lógica CRUD proveedores
│   └── InventarioApplication.java   # Entry point
└── test/java/com/inventario/inventario/
    ├── service/
    │   ├── BodegaServiceTest.java
    │   ├── MovimientoServiceTest.java
    │   └── ProveedorServiceTest.java
    └── exception/
        └── GlobalExceptionHandlerTest.java
```

---

## Requisitos Previos

- **Java 25+** (Eclipse Temurin recomendado)
- **Maven 3.9+**
- **MySQL 8.0+** corriendo local o en servidor
- **Docker** (opcional, para containerización)

## Configuración

1. **Clona el repositorio:**
   ```bash
   git clone <url-del-repo>
   cd inventario
   ```

2. **Configura la base de datos** en `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/inventario_db?useSSL=false&serverTimezone=UTC
   spring.datasource.username=tu_usuario
   spring.datasource.password=tu_password
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   ```

3. **Crea la base de datos:**
   ```sql
   CREATE DATABASE inventario_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

---

## Ejecución

### Local

```bash
# Compilar
./mvnw clean package -DskipTests

# Ejecutar
./mvnw spring-boot:run
```

El servicio estará disponible en: **`http://localhost:8080`**

### Docker

```bash
# Construir imagen
docker build -t inventario-service .

# Ejecutar contenedor
docker run -d \
  --name inventario \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/inventario_db?useSSL=false&serverTimezone=UTC \
  -e SPRING_DATASOURCE_USERNAME=tu_usuario \
  -e SPRING_DATASOURCE_PASSWORD=tu_password \
  inventario-service
```

> **Nota:** Usa `host.docker.internal` para conectar al MySQL de tu máquina host desde el contenedor.

### Docker Compose (Recomendado)

```yaml
services:
  inventario:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/inventario_db?useSSL=false&serverTimezone=UTC
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: secret
    depends_on:
      db:
        condition: service_healthy

  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: secret
      MYSQL_DATABASE: inventario_db
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      retries: 5
```

```bash
docker compose up -d
```

---

## API Reference

Base URL: **`/api/v1`**

Todas las respuestas de error siguen este formato:
```json
{
  "mensaje": "Descripción del error",
  "codigoError": "CODIGO_ERROR",
  "fecha": "2026-05-07 23:00:00"
}
```

### Bodegas

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/v1/bodegas` | Crear nueva bodega |
| `GET` | `/api/v1/bodegas/{id}` | Obtener bodega por ID |
| `GET` | `/api/v1/bodegas` | Listar todas las bodegas |
| `PUT` | `/api/v1/bodegas/{id}` | Actualizar bodega |
| `DELETE` | `/api/v1/bodegas/{id}` | Eliminar bodega (soft-delete) |

#### Crear Bodega

```bash
POST /api/v1/bodegas
Content-Type: application/json
```
```json
{
  "name": "Bodega Central",
  "location": "Zona Norte",
  "address": "Av. Principal #123",
  "tel": "555-1234"
}
```

**Respuesta** `201 Created`:
```json
{
  "id": 1,
  "name": "Bodega Central",
  "location": "Zona Norte",
  "address": "Av. Principal #123",
  "tel": "555-1234",
  "isActivo": true
}
```

#### Validaciones

| Campo | Reglas |
|---|---|
| `name` | Requerido, 3-100 caracteres |
| `location` | Requerido, 3-200 caracteres |
| `address` | Requerido |
| `tel` | Requerido |

---

### Proveedores

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/v1/proveedores` | Crear nuevo proveedor |
| `GET` | `/api/v1/proveedores/{id}` | Obtener proveedor por ID |
| `GET` | `/api/v1/proveedores` | Listar todos los proveedores |
| `PUT` | `/api/v1/proveedores/{id}` | Actualizar proveedor |
| `DELETE` | `/api/v1/proveedores/{id}` | Eliminar proveedor |

#### Crear Proveedor

```bash
POST /api/v1/proveedores
Content-Type: application/json
```
```json
{
  "name": "Proveedor ABC S.A.",
  "contactInfo": "Juan Pérez",
  "nit": "1234567890",
  "telephone": "555-1111",
  "email": "contacto@abc.com"
}
```

**Respuesta** `201 Created`:
```json
{
  "id": 1,
  "name": "Proveedor ABC S.A.",
  "contactInfo": "Juan Pérez",
  "nit": "1234567890",
  "telephone": "555-1111",
  "email": "contacto@abc.com"
}
```

#### Validaciones

| Campo | Reglas |
|---|---|
| `name` | Requerido, máx 255 caracteres |
| `contactInfo` | Requerido, máx 255 caracteres |
| `nit` | Opcional |
| `telephone` | Requerido, máx 20 caracteres |
| `email` | Requerido, formato email válido |

---

### Movimientos

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/v1/movimientos/entrada` | Registrar entrada de stock |
| `POST` | `/api/v1/movimientos/salida` | Registrar salida de stock |
| `POST` | `/api/v1/movimientos/transferencia` | Transferir stock entre bodegas |
| `GET` | `/api/v1/movimientos/bodega/{idBodega}` | Movimientos de una bodega |
| `GET` | `/api/v1/movimientos/kardex` | Kardex de un producto en bodega |
| `GET` | `/api/v1/movimientos/fecha` | Movimientos por rango de fechas |
| `GET` | `/api/v1/movimientos/paginado` | Movimientos paginados |
| `GET` | `/api/v1/movimientos/stock` | Stock actual de un producto |

#### Registrar Entrada

```bash
POST /api/v1/movimientos/entrada
Content-Type: application/json
```
```json
{
  "productId": 10,
  "type": "ENTRADA",
  "quantity": 50,
  "bodegaId": 1,
  "reference": "ORD-001"
}
```

**Respuesta** `201 Created`:
```json
{
  "fecha": "2026-05-07 10:30:00",
  "quantity": 50,
  "productId": 10,
  "bodegaId": 1,
  "type": "ENTRADA",
  "reference": "ORD-001"
}
```

#### Registrar Salida

```bash
POST /api/v1/movimientos/salida
Content-Type: application/json
```
```json
{
  "productId": 10,
  "type": "SALIDA",
  "quantity": 20,
  "bodegaId": 1,
  "reference": "ORD-002"
}
```

> Si el stock es insuficiente, retorna `409 Conflict`:
> ```json
> {
>   "mensaje": "Stock insuficiente para el producto: 10 en la bodega: 1",
>   "codigoError": "STOCK_INSUFICIENTE",
>   "fecha": "2026-05-07 11:00:00"
> }
> ```

#### Transferir Stock entre Bodegas

```bash
POST /api/v1/movimientos/transferencia
Content-Type: application/json
```
```json
{
  "productId": 10,
  "quantity": 15,
  "bodegaOrigenId": 1,
  "bodegaDestinoId": 2,
  "reference": "TRANS-001"
}
```

> Si `bodegaOrigenId == bodegaDestinoId`, retorna `400 Bad Request`.

#### Kardex de Producto

```bash
GET /api/v1/movimientos/kardex?idProducto=10&idBodega=1
```

**Respuesta** `200 OK`:
```json
[
  {
    "fecha": "2026-05-01 10:00:00",
    "quantity": 50,
    "productId": 10,
    "bodegaId": 1,
    "type": "ENTRADA",
    "reference": "ORD-001"
  },
  {
    "fecha": "2026-05-02 14:00:00",
    "quantity": 20,
    "productId": 10,
    "bodegaId": 1,
    "type": "SALIDA",
    "reference": "ORD-002"
  }
]
```

#### Stock Actual

```bash
GET /api/v1/movimientos/stock?productId=10&bodegaId=1
```

**Respuesta** `200 OK`:
```
30
```

#### Movimientos Paginados

```bash
GET /api/v1/movimientos/paginado?idBodega=1&page=0&size=10
```

#### Movimientos por Rango de Fechas

```bash
GET /api/v1/movimientos/fecha?idProducto=10&idBodega=1&start=2026-05-01T00:00:00&end=2026-05-31T23:59:59
```

---

## Base de Datos

Las tablas se generan automáticamente con `spring.jpa.hibernate.ddl-auto=update`.

### Tabla `bodegas`

| Columna | Tipo | Restricción |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `name` | VARCHAR(255) | NOT NULL |
| `location` | VARCHAR(255) | NOT NULL |
| `address` | VARCHAR(255) | NOT NULL |
| `tel` | VARCHAR(255) | NOT NULL |
| `activo` | BOOLEAN | NOT NULL, DEFAULT TRUE |

### Tabla `proveedores`

| Columna | Tipo | Restricción |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `name` | VARCHAR(255) | NOT NULL |
| `contactInfo` | VARCHAR(255) | NOT NULL |
| `nit` | VARCHAR(255) | NULL |
| `telephone` | VARCHAR(255) | NULL |
| `email` | VARCHAR(255) | NOT NULL, UNIQUE |
| `activo` | BOOLEAN | NOT NULL, DEFAULT TRUE |

### Tabla `movimientos_inventario`

| Columna | Tipo | Restricción |
|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT |
| `productId` | BIGINT | NOT NULL |
| `quantity` | BIGINT | NOT NULL |
| `bodega_id` | BIGINT | FK → bodegas(id), NOT NULL |
| `type` | ENUM | NOT NULL (ENTRADA, SALIDA, AJUSTE, TRASLADO) |
| `fecha_movimiento` | DATETIME | NOT NULL, AUTO |
| `reference` | VARCHAR(255) | NOT NULL |

---

## Tests

```bash
# Ejecutar todos los tests
./mvnw test

# Ejecutar tests de un módulo específico
./mvnw test -Dtest=BodegaServiceTest
./mvnw test -Dtest=MovimientoServiceTest
./mvnw test -Dtest=ProveedorServiceTest
./mvnw test -Dtest=GlobalExceptionHandlerTest

# Ver reporte de cobertura (requiere plugin JaCoCo)
./mvnw test jacoco:report
```

### Cobertura de Tests

| Test Class | Tests | Cubre |
|---|---|---|
| `BodegaServiceTest` | 9 | CRUD, soft-delete, no encontrado |
| `ProveedorServiceTest` | 9 | CRUD, hard-delete, no encontrado |
| `MovimientoServiceTest` | 17 | Entradas, salidas, transferencias, kardex, stock, paginación |
| `GlobalExceptionHandlerTest` | 7 | Todos los handlers de errores |

---

## Variables de Entorno

| Variable | Descripción | Default |
|---|---|---|
| `SPRING_DATASOURCE_URL` | URL de conexión JDBC | `jdbc:mysql://localhost:3306/inventario_db` |
| `SPRING_DATASOURCE_USERNAME` | Usuario de BD | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña de BD | *(vacío)* |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | Estrategia DDL | `update` |
| `SPRING_JPA_SHOW_SQL` | Mostrar SQL en consola | `true` |
| `SERVER_PORT` | Puerto del servidor | `8080` |

---

## Modelo de Datos (ER)

```
┌─────────────────┐       ┌────────────────────────────┐
│    bodegas      │       │  movimientos_inventario    │
├─────────────────┤       ├────────────────────────────┤
│ id (PK)         │◄──────┤ bodega_id (FK)             │
│ name            │       │ id (PK)                    │
│ location        │       │ productId                  │
│ address         │       │ quantity                   │
│ tel             │       │ type (ENUM)                │
│ activo          │       │ fecha_movimiento           │
└─────────────────┘       │ reference                  │
                          └────────────────────────────┘
```

---

## Códigos de Error

| HTTP | CodigoError | Descripción |
|---|---|---|
| `400` | `VALIDACION_FALLIDA` | Errores de validación en request body |
| `400` | `PARAMETRO_INVALIDO` | Parámetros de URL inválidos (ej. texto donde va número) |
| `400` | `TRANSFERENCIA_INVALIDA` | Transferencia entre la misma bodega |
| `404` | `BODEGA_NO_ENCONTRADA` | Bodega con ID no existe |
| `404` | `PROVEEDOR_NO_ENCONTRADO` | Proveedor con ID no existe |
| `409` | `STOCK_INSUFICIENTE` | Stock insuficiente para la salida |
| `500` | `ERROR_INTERNO` | Error interno no manejado |

---

## Contribuir

1. Fork el repositorio
2. Crea tu feature branch (`git checkout -b feature/amazing-feature`)
3. Commit tus cambios (`git commit -m 'feat: add amazing feature'`)
4. Push al branch (`git push origin feature/amazing-feature`)
5. Abre un Pull Request

### Convenciones de Commit

| Prefijo | Descripción |
|---|---|
| `feat:` | Nueva funcionalidad |
| `fix:` | Corrección de bug |
| `docs:` | Cambios en documentación |
| `test:` | Agregar o modificar tests |
| `refactor:` | Refactorización de código |
| `chore:` | Tareas de mantenimiento |

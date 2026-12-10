# Microservicio API REST - Gestión de Productos

API REST construida con **Spring Boot**, conectada mediante **Spring JDBC** (`JdbcTemplate`) a **MySQL**. Permite la **consulta paginada** y la **eliminación** de productos con soporte para peticiones externas (**CORS**), respuestas estandarizadas con control de errores (**HTTP 400 y 500**), captura de excepciones mediante bloques **try-catch**, y persistencia de trazas en **archivos de log del sistema**.

---

## 📋 Tabla de Contenido
- [Arquitectura y Tecnologías](#-arquitectura-y-tecnologías)
- [Requisitos Previos](#-requisitos-previos)
- [Base de Datos](#-base-de-datos)
  - [Estructura de la Tabla `producto`](#estructura-de-la-tabla-producto)
  - [Script SQL de Inicialización](#script-sql-de-inicialización)
- [Configuración de la Aplicación](#-configuración-de-la-aplicación)
- [Sistema de Logs](#-sistema-de-logs)
- [Configuración de CORS](#-configuración-de-cors)
- [Documentación de Endpoints](#-documentación-de-endpoints)
  - [1. Consultar Productos (Paginado)](#1-consultar-productos-paginado)
  - [2. Eliminar Producto por ID](#2-eliminar-producto-por-id)
- [Códigos de Estado y Manejo de Errores](#-códigos-de-estado-y-manejo-de-errores)
- [Cómo Ejecutar el Proyecto](#-cómo-ejecutar-el-proyecto)

---

## 🏛 Arquitectura y Tecnologías

El proyecto sigue una arquitectura en capas desacoplada:

```
com.microservicioHSest.api/
├── ApiApplication.java               # Punto de entrada de la aplicación Spring Boot
├── config/
│   └── CorsConfig.java               # Configuración global de CORS para peticiones externas
├── controller/
│   └── ProductoController.java       # Controlador REST (@RestController)
├── dto/
│   ├── ApiResponse.java              # Envoltorio estándar de respuesta (timestamp, status, message, data)
│   └── PageResponse.java             # Estructura de respuesta paginada
├── exception/
│   ├── BadRequestException.java      # Excepción personalizada para solicitudes inválidas (400)
│   ├── ResourceNotFoundException.java# Excepción para recursos no encontrados
│   └── GlobalExceptionHandler.java   # Manejador global centralizado (@RestControllerAdvice)
├── model/
│   └── Producto.java                 # Modelo POJO de la entidad Producto
├── repository/
│   ├── ProductoRepository.java       # Interfaz de acceso a datos JDBC
│   └── ProductoRepositoryImpl.java   # Implementación con JdbcTemplate y RowMapper
└── service/
    ├── ProductoService.java          # Interfaz de lógica de negocio
    └── ProductoServiceImpl.java      # Implementación con validaciones, try-catch y logging
```

- **Lenguaje:** Java 21
- **Framework:** Spring Boot 4.2 / Spring 7
- **Acceso a Datos:** Spring JDBC (`spring-boot-starter-jdbc` con `JdbcTemplate`)
- **Driver de BD:** `mysql-connector-j`
- **Gestor de Dependencias:** Apache Maven Wrapper (`./mvnw`)
- **Base de Datos:** MySQL 8.x / MariaDB

---

## ⚙️ Requisitos Previos

1. **Java JDK 21** o superior instalado y configurado en el `PATH` o `JAVA_HOME`.
2. **MySQL Server** en ejecución en el puerto `3306`.
3. Usuario `root` sin contraseña (o ajustado en `application.properties`).

---

## 🗄 Base de Datos

### Estructura de la Tabla `producto`

Diseñada con base en el modelo Java `Producto.java`:

| Campo | Tipo de Dato en Java | Tipo en MySQL | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `int` | `INT AUTO_INCREMENT PRIMARY KEY` | Identificador único del producto |
| `nombre` | `String` | `VARCHAR(150) NOT NULL` | Nombre comercial del producto |
| `descripcion` | `String` | `VARCHAR(255)` | Descripción o detalle del producto |
| `precio` | `double` | `DECIMAL(10, 2) NOT NULL` | Precio de venta con 2 decimales |
| `cantidad` | `double` | `DOUBLE NOT NULL` | Cantidad en inventario |
| `estado` | `boolean` | `BOOLEAN NOT NULL DEFAULT TRUE` | Estado activo (true) o inactivo (false) |

### Script SQL de Inicialización

El archivo SQL completo se encuentra disponible en `database.sql` y en `src/main/resources/schema.sql`:

```sql
-- 1. Crear base de datos
CREATE DATABASE IF NOT EXISTS microservicio_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE microservicio_db;

-- 2. Crear tabla producto
CREATE TABLE IF NOT EXISTS producto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(255) NULL,
    precio DECIMAL(10, 2) NOT NULL,
    cantidad DOUBLE NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Datos de prueba iniciales
INSERT INTO producto (nombre, descripcion, precio, cantidad, estado) VALUES
('Laptop Gamer Asus ROG', 'Intel Core i7 16GB RAM 512GB SSD RTX 4060', 1250.00, 15.0, TRUE),
('Monitor Samsung 27 Curvo', 'Resolución Full HD 144Hz panel VA', 220.50, 30.0, TRUE),
('Teclado Mecánico RGB', 'Switches Red conexión USB-C inalámbrico', 65.00, 50.0, TRUE),
('Mouse Inalámbrico Logitech', 'Sensor óptico 16000 DPI 6 botones programables', 45.90, 40.0, TRUE),
('Auriculares HyperX Cloud II', 'Sonido envolvente 7.1 micrófono con cancelación de ruido', 89.99, 25.0, TRUE),
('Disco Sólido SSD 1TB Kingston', 'NVMe PCIe 4.0 velocidad hasta 3500MB/s', 75.00, 60.0, TRUE);
```

Para ejecutarlo en MySQL vía consola:
```bash
mysql -u root -p < database.sql
```
*(Al no tener contraseña, simplemente presiona `Enter` cuando solicite password).*

---

## 🔧 Configuración de la Aplicación

El archivo [`application.properties`](file:///c:/Users/Aprendiz/Downloads/api/api/src/main/resources/application.properties) contiene la configuración de conexión y logging:

```properties
spring.application.name=api
server.port=8080

# Conexión MySQL por JDBC
spring.datasource.url=jdbc:mysql://localhost:3306/microservicio_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Configuración del Pool de Conexiones
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000

# Archivos de Log del Sistema
logging.file.name=logs/api-productos.log
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=30
logging.level.root=INFO
logging.level.com.microservicioHSest.api=DEBUG
```

---

## 🪵 Sistema de Logs

La aplicación utiliza la abstracción **SLF4J** con **Logback** para persistir los registros:
- **Destino en disco:** Se crea automáticamente la carpeta `logs/` con el archivo `api-productos.log`.
- **Rotación:** Se rotan archivos al alcanzar `10MB`, conservando un historial de hasta 30 días.
- **Trazabilidad:** Cada capa registra eventos clave con niveles apropiados:
  - `INFO`: Inicio de operaciones, resultados satisfactorios y peticiones recibidas.
  - `WARN`: Peticiones erróneas de clientes (argumentos inválidos, IDs negativos, productos inexistentes).
  - `ERROR`: Fallos críticos de servidor, errores de SQL (`DataAccessException`) y excepciones imprevistas con su traza de error completa.
  - `DEBUG`: Consultas SQL generadas con sus parámetros de paginación (`LIMIT` y `OFFSET`).

---

## 🌐 Configuración de CORS

Las peticiones externas de navegadores (clientes React, Angular, Vue, Flutter web, etc.) están autorizadas mediante dos mecanismos complementarios:
1. **Configuración Global (`CorsConfig.java`):** Aplica a todas las rutas `/**`, permitiendo cualquier origen (`*`), todos los métodos HTTP (`GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`, `PATCH`, `HEAD`) y cualquier encabezado.
2. **Anotación de Controlador (`@CrossOrigin`):** Declara explícitamente el soporte CORS a nivel de `@RestController` en `ProductoController`.

---

## 🚀 Documentación de Endpoints

Base URL: `http://localhost:8080/api/productos`

### 1. Consultar Productos (Paginado)

Obtiene una lista paginada de productos ordenada por orden de inserción.

- **Método:** `GET`
- **Ruta:** `/api/productos`
- **Query Params:**
  - `page` *(opcional, default: `0`)*: Número de página (base 0).
  - `size` *(opcional, default: `10`)*: Cantidad de elementos por página.

#### Ejemplo de Petición cURL:
```bash
curl -X GET "http://localhost:8080/api/productos?page=0&size=5" \
     -H "Accept: application/json"
```

#### Respuesta Exitosa (200 OK):
```json
{
  "timestamp": "2026-11-23T16:00:00",
  "status": 200,
  "message": "Consulta de productos realizada exitosamente",
  "data": {
    "content": [
      {
        "id": 1,
        "nombre": "Laptop Gamer Asus ROG",
        "descripcion": "Intel Core i7 16GB RAM 512GB SSD RTX 4060",
        "precio": 1250.0,
        "cantidad": 15.0,
        "estado": true
      },
      {
        "id": 2,
        "nombre": "Monitor Samsung 27 Curvo",
        "descripcion": "Resolución Full HD 144Hz panel VA",
        "precio": 220.5,
        "cantidad": 30.0,
        "estado": true
      }
    ],
    "page": 0,
    "size": 5,
    "totalElements": 12,
    "totalPages": 3,
    "first": true,
    "last": false
  }
}
```

#### Respuesta de Error (400 Bad Request):
Ocurre cuando se envía un valor de página negativo o tamaño menor o igual a cero:
```json
{
  "timestamp": "2026-11-23T16:00:05",
  "status": 400,
  "message": "El número de página no puede ser menor a 0.",
  "data": null
}
```

---

### 2. Eliminar Producto por ID

Elimina un producto existente en la base de datos a través de su identificador.

- **Método:** `DELETE`
- **Ruta:** `/api/productos/{id}`
- **Parámetros de Ruta:**
  - `id` *(obligatorio, entero positivo)*: ID del producto a eliminar.

#### Ejemplo de Petición cURL:
```bash
curl -X DELETE "http://localhost:8080/api/productos/1" \
     -H "Accept: application/json"
```

#### Respuesta Exitosa (200 OK):
```json
{
  "timestamp": "2026-11-23T16:00:10",
  "status": 200,
  "message": "Producto con ID 1 eliminado exitosamente",
  "data": null
}
```

#### Respuesta de Error (400 Bad Request):
Ocurre cuando el ID es inválido o no existe en la base de datos:
```json
{
  "timestamp": "2026-11-23T16:00:15",
  "status": 400,
  "message": "No se puede eliminar el producto: No existe ningún producto con el ID 999.",
  "data": null
}
```

#### Respuesta de Error (500 Internal Server Error):
Ocurre si hay un problema en la base de datos (por ejemplo, servidor MySQL apagado):
```json
{
  "timestamp": "2026-11-23T16:00:20",
  "status": 500,
  "message": "Error interno al eliminar el producto con ID 1: Error en la base de datos: Communications link failure",
  "data": null
}
```

---

## 🚦 Códigos de Estado y Manejo de Errores

| Código HTTP | Nombre | Cuándo se Genera |
| :--- | :--- | :--- |
| **200** | `OK` | Consulta o eliminación completada de forma exitosa. |
| **400** | `Bad Request` | Parámetros de paginación inválidos (`page < 0`, `size <= 0`), ID inválido (`id <= 0`), tipos de datos erróneos (ej. enviar letras en `id`), o producto inexistente. |
| **500** | `Internal Server Error` | Fallos de conectividad con MySQL, errores de sintaxis SQL o excepciones inesperadas del servidor. |

---

## 💻 Cómo Ejecutar el Proyecto

```powershell
# Configurar JAVA_HOME si es necesario
$env:JAVA_HOME="C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.3\jbr"

# Compilar
.\mvnw.cmd clean compile

# Ejecutar pruebas unitarias
.\mvnw.cmd test

# Iniciar la aplicación
.\mvnw.cmd spring-boot:run
```

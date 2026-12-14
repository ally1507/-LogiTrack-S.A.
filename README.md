# LogiTrack S.A. – Sistema de gestión y auditoría de bodegas

Backend REST en **Spring Boot** para controlar bodegas distribuidas en varias ciudades, sus productos,
los movimientos de inventario (entradas, salidas y transferencias) y la **auditoría automática** de
cada cambio, con seguridad **JWT** y roles.

> Este repositorio contiene **solo el backend**. El frontend (HTML/CSS/JS) está en un proyecto aparte.

---

## Tecnologías

| | |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security) |
| Base de datos | MySQL 8 |
| Seguridad | Spring Security + JWT (jjwt 0.11.5) + BCrypt |
| Documentación | springdoc-openapi (Swagger / OpenAPI 3) |
| JSON | Jackson (respuestas y valores de la auditoría) |
| Otros | Lombok, Maven |

---

## Cómo ejecutarlo

### 1. Base de datos
Con un usuario administrador de MySQL (por ejemplo en Workbench):

```sql
CREATE DATABASE IF NOT EXISTS logitrack_db;
CREATE USER IF NOT EXISTS 'logitrack'@'localhost' IDENTIFIED BY '1234';
GRANT ALL ON logitrack_db.* TO 'logitrack'@'localhost';
```

No hay que ejecutar scripts a mano: al arrancar, Spring ejecuta `schema.sql` (crea las tablas con
`CREATE TABLE IF NOT EXISTS`) y `data.sql` (carga datos de prueba con `INSERT IGNORE`).
Se pueden ejecutar en cada arranque sin borrar la información existente.

Los datos de conexión se pueden cambiar con variables de entorno: `DB_HOST`, `DB_PORT`, `DB_NAME`,
`DB_USER`, `DB_PASSWORD` y `JWT_SECRETO`.

### 2. Arrancar
- **IntelliJ IDEA:** abrir la carpeta del proyecto y ejecutar `LogitrackApplication`.
- **Consola:** `./mvnw spring-boot:run` (en Windows `mvnw.cmd spring-boot:run`).

Usa **Tomcat embebido** en `http://localhost:8080`.

### 3. Probar
- Swagger: **http://localhost:8080/swagger-ui.html**
- Hacer `POST /auth/login`, copiar el `token` y pegarlo en el botón **Authorize**.

### Usuarios de prueba (contraseña `1234` para todos)

| Usuario | Rol | Estado | Sede |
|---|---|---|---|
| `admin` | ADMIN | ACTIVO | Bogotá |
| `asesor` | ASESOR | ACTIVO | Bucaramanga |
| `jperez` | EMPLEADO | ACTIVO | Bucaramanga (encargado de 2 bodegas) |
| `mgomez`, `lrodriguez`, `crojas`, `aortiz`, `ptorres` | EMPLEADO | ACTIVO | Santa Marta, Bogotá, Medellín, Cali, Barranquilla |
| `dmora` | EMPLEADO | **PENDIENTE** | Bucaramanga |
| `svargas` | ASESOR | **PENDIENTE** | Santa Marta |
| `rcastro` | EMPLEADO | **INACTIVO** (despedido) | Medellín |

---

## Roles: qué puede hacer cada uno

| Acción | ADMIN | ASESOR | EMPLEADO |
|---|:---:|:---:|:---:|
| Aprobar / denegar / inactivar / reactivar cuentas de EMPLEADO | ✅ todas | ✅ solo su sede | ❌ |
| Gestionar cuentas de ASESOR y ADMIN | ✅ | ❌ | ❌ |
| Crear, editar, eliminar ciudades, categorías, bodegas y productos | ✅ | ❌ | ❌ |
| Consultar productos, categorías y ciudades | ✅ | ✅ | ✅ |
| Ver bodegas e inventario | todas | su sede | solo sus bodegas |
| Registrar movimientos | ✅ cualquier bodega | ❌ | ✅ desde sus bodegas |
| Reportes y dashboard | global | su sede | sus bodegas |
| Auditoría | ✅ | ❌ | ❌ |

El rol se controla en dos niveles: reglas por ruta en `SecurityConfig` y `@PreAuthorize` en los
controladores. El filtro por sede lo aplica `AlcanceBodegas` en los servicios.

---

## Reglas del negocio

### Registro y estados de la cuenta
1. **Registro** (`POST /auth/register`, público): se crea la **persona** (tabla `persona`) y su
   **usuario** (tabla `usuario`) en estado **PENDIENTE**.
2. Un **asesor** de la misma sede (o un administrador) la revisa:
   - **Acepta** → `ACTIVO`.
   - **Deniega** → se **eliminan** la persona y el usuario (los datos borrados quedan en la auditoría).
3. **Despido** → `INACTIVO` (no se borra, para conservar su historial). Sus bodegas quedan sin encargado.
4. **Inactividad:** si pasan **120 días** sin iniciar sesión, en el siguiente intento la cuenta pasa a `INACTIVO`.
5. **Reactivar:** un asesor o administrador puede devolver una cuenta `INACTIVO` a `ACTIVO`.

Cada aprobación o inactivación guarda **quién la hizo** (`gestionado_por`) y cuándo (`fecha_gestion`).

### Validaciones del login, en orden
1. Usuario y contraseña correctos → si no: **401**.
2. Cuenta PENDIENTE → **403**.
3. Cuenta INACTIVA → **403**.
4. Más de 120 días sin entrar → se inactiva y responde **403**.
5. Todo bien → se actualiza `ultimo_acceso` y se entrega el **JWT** (con el rol, válido por 2 horas).

En cada petición el filtro JWT vuelve a revisar que el usuario siga **ACTIVO**: si lo despiden, su
token deja de servir aunque no haya vencido.

### Movimientos de inventario
| Tipo | Bodegas | Efecto | Validaciones |
|---|---|---|---|
| ENTRADA | solo destino | suma | capacidad del destino |
| SALIDA | solo origen | resta | stock suficiente |
| TRANSFERENCIA | origen ≠ destino | resta en origen y suma en destino | stock y capacidad |

- El **usuario responsable** se toma del token, no del JSON.
- Cada detalle guarda el **stock anterior y el nuevo** de cada bodega (historial).
- Todo ocurre en **una transacción**: si un producto falla, no se guarda nada.
- Las filas de inventario se bloquean durante el movimiento (`PESSIMISTIC_WRITE`) para que dos
  usuarios simultáneos no dejen el stock mal calculado.
- Los movimientos **no se editan ni se eliminan**: un error se corrige con un movimiento contrario.
- El stock **no se edita desde productos**: solo cambia con movimientos.

### Eliminaciones protegidas
No se puede eliminar una bodega con stock o con movimientos, un producto con stock o con historial,
una categoría con productos ni una ciudad con bodegas o personas.

---

## Modelo de datos (normalizado)

```
ciudad ──< persona ──1:1── usuario ──< movimiento >── bodega (origen / destino)
   │                          │                           │
   └──────────< bodega >──────┘ (encargado)               │
                  │                                       │
categoria ──< producto ──< inventario >── bodega          │
                  └──────< detalle_movimiento >── movimiento
auditoria (independiente: guarda el usuario como texto)
```

- **inventario** es la relación **N:M** entre bodega y producto con la cantidad. Por eso el stock
  no está en `producto`: depende de la bodega.
- `ciudad` y `categoria` van en tablas propias para no repetir texto.
- `persona` (datos del formulario) y `usuario` (acceso) van separados.

---

## Auditoría automática

- Todas las entidades heredan de `EntidadAuditable`, que tiene `@EntityListeners(AuditoriaListener.class)`.
- El listener escucha los eventos de JPA:
  - `@PostLoad`: guarda una "foto" de los valores leídos de la base.
  - `@PostPersist` → **INSERT** con todos los valores nuevos.
  - `@PostUpdate` → **UPDATE** con **solo los campos que cambiaron** (antes → después).
  - `@PostRemove` → **DELETE** con todos los valores que tenía.
- Los valores se guardan como **JSON** (Jackson) en columnas `JSON` de MySQL.
- El usuario se toma del token. La contraseña nunca se guarda: solo se marca si cambió.
- La auditoría se guarda **después del commit**: si la operación falla, no queda registro de algo
  que no pasó.

Ejemplo de una aprobación:
```json
{ "operacion": "UPDATE", "usuario": "asesor", "entidad": "Usuario", "entidadId": 9,
  "valoresAnteriores": { "estado": "PENDIENTE", "gestionadoPorId": null },
  "valoresNuevos":     { "estado": "ACTIVO",    "gestionadoPorId": 2 } }
```

---

## Endpoints

Todos requieren token excepto `POST /auth/login`, `POST /auth/register` y `GET /auth/ciudades`.

| Módulo | Endpoints |
|---|---|
| Autenticación | `POST /auth/login`, `POST /auth/register`, `GET /auth/ciudades`, `GET /auth/me` |
| Usuarios | `GET /api/usuarios?estado=&ciudadId=`, `GET /api/usuarios/pendientes`, `GET /api/usuarios/{id}`, `PATCH /{id}/aprobar`, `DELETE /{id}/denegar`, `PATCH /{id}/inactivar`, `PATCH /{id}/reactivar` |
| Ciudades / Categorías | CRUD en `/api/ciudades` y `/api/categorias` |
| Bodegas | CRUD en `/api/bodegas`, `GET /api/bodegas/ciudad/{id}`, `GET /api/bodegas/destinos` |
| Productos | CRUD en `/api/productos?categoriaId=&nombre=` |
| Inventario | `GET /api/inventario?bodegaId=&ciudadId=`, `/bodega/{id}`, `/ciudad/{id}`, `/consulta?bodegaId=&productoId=`, `/stock-bajo?bodegaId=&limite=` |
| Movimientos | `POST /api/movimientos`, `GET /api/movimientos?tipo=&bodegaId=&ciudadId=&desde=&hasta=`, `GET /rango?desde=&hasta=` (BETWEEN), `GET /{id}` |
| Reportes | `GET /api/reportes/dashboard`, `/resumen`, `/stock-bodegas`, `/stock-ciudades`, `/productos-mas-movidos`, `/movimientos-por-tipo`, `/movimientos-por-dia` |
| Auditoría | `GET /api/auditorias?usuario=&operacion=&entidad=&desde=&hasta=&limite=`, `/usuario/{u}`, `/operacion/{op}`, `/entidad/{entidad}/{id}`, `/resumen`, `/{id}` |

Fechas en formato ISO: `2026-12-01T00:00:00`.

---

## Manejo de errores

Todas las respuestas de error tienen el mismo formato JSON (`GlobalExceptionHandler` con
`@RestControllerAdvice`, más `RestAuthenticationEntryPoint` y `RestAccessDeniedHandler` para los
errores que ocurren en el filtro de seguridad):

```json
{ "timestamp": "2026-12-05T22:46:51", "status": 400, "errorCode": "VALIDATION_FAILED",
  "message": "Hay campos con errores", "path": "/auth/register",
  "errores": { "correo": "El correo no tiene un formato valido" } }
```

| Código | Cuándo |
|---|---|
| 400 | Validaciones (`@NotNull`, `@Size`, `@Min`...), JSON mal formado, reglas del negocio |
| 401 | Credenciales incorrectas, sin token, token inválido o vencido |
| 403 | Rol sin permiso, bodega fuera de su alcance, cuenta pendiente o inactiva |
| 404 | Recurso o ruta inexistente |
| 409 | Conflicto con datos existentes |
| 500 | Error no controlado |

---

## Estructura

```
src/main/java/com/k4/logitrack
 ├─ audit/        AuditoriaListener (eventos JPA) y AuditoriaRegistrador (JSON + guardado)
 ├─ config/       SecurityConfig, OpenApiConfig
 ├─ controller/   endpoints REST documentados con Swagger
 ├─ dto/          request (con validaciones) y response (records)
 ├─ exception/    ErrorResponse y GlobalExceptionHandler
 ├─ mapper/       conversion entidad <-> DTO
 ├─ model/        entidades JPA y enums
 ├─ repository/   Spring Data JPA (consultas derivadas y JPQL)
 ├─ security/     JWT, filtro, manejo 401/403, usuario actual y alcance por sede
 └─ service/      interfaces e implementaciones con las reglas del negocio
src/main/resources
 ├─ application.properties
 ├─ schema.sql
 └─ data.sql
```

Ver también el [manual de usuario](MANUAL_USUARIO.md).

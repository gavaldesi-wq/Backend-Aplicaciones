# MPAZ PRO — Backend

Microservicios Spring Boot + **Spring Cloud Gateway MVC** + MySQL 8, orquestados con **Docker Compose**.

El cliente Android consume únicamente el **API Gateway**. El puerto externo predeterminado es `18080`.

## Servicios

| Servicio | Puerto interno Docker | Puerto del PC | Responsabilidad |
|---|---:|---:|---|
| `gateway` | 8080 | 18080 | Enrutamiento `/api/v1/**` |
| `ms-admin` | 8081 | — | Auth JWT, registro, recuperación de clave, perfil, usuarios, cursos, matrículas, historial UTP |
| `ms-contenidos` | 8082 | — | Asignaturas, unidades, OA, materiales, recursos |
| `ms-actividades-evaluaciones` | 8083 | — | Prácticas, preguntas, prueba final |
| `ms-progreso` | 8084 | — | Asignaciones, envíos, intentos, informes |
| `mysql` | 3306 | 13307 | Bases de datos de los cuatro microservicios |

Los microservicios se comunican mediante la red interna de Docker. Solo se publican el Gateway y MySQL, en la interfaz local del PC. Docker Compose asigna automáticamente los nombres de los contenedores.

## Requisitos

- Git y Docker Desktop con Docker Compose.
- En Windows, PowerShell. No es necesario instalar Java o MySQL en el PC si se usa Docker para todo el backend.
- Usar la rama `main`.

## Iniciar en Windows

1. Abrir Docker Desktop y esperar a que esté operativo.
2. Abrir PowerShell en la raíz del repositorio (donde están `docker-compose.yml` e `iniciar.ps1`).
3. Ejecutar:

```powershell
powershell -ExecutionPolicy Bypass -File .\iniciar.ps1
```

El script crea `.env` a partir de `.env.example` si no existe, construye las imágenes y espera que los servicios estén saludables. No sobrescribe el `.env` existente.

Comprobar el arranque:

```powershell
docker compose ps
Invoke-RestMethod http://127.0.0.1:18080/actuator/health
```

Respuesta esperada: `status: UP`.

### Arranque manual (Linux, macOS o Codespaces)

Desde la raíz del backend:

```bash
[ -f .env ] || cp .env.example .env
docker compose up --build -d --wait --wait-timeout 300
docker compose ps
curl http://127.0.0.1:18080/actuator/health
```

En Codespaces, reenviar el puerto `18080` si se necesita acceder desde fuera del entorno; configurar el acceso y la URL del frontend según corresponda. No publicar secretos ni exponer el entorno demo como servicio de producción.

## Configuración

El archivo `.env` no se versiona. `.env.example` contiene valores demo para desarrollo/defensa local:

- `MPAZ_MYSQL_ROOT_PASSWORD`
- `MPAZ_MYSQL_PASSWORD`
- `MPAZ_ADMIN_MYSQL_PASSWORD`
- `MPAZ_ACTIVIDADES_MYSQL_PASSWORD`
- `MPAZ_PROGRESO_MYSQL_PASSWORD`
- `MPAZ_JWT_SECRET`
- `MPAZ_GATEWAY_PORT=18080`
- `MPAZ_MYSQL_PORT=13307`

Si un puerto externo está ocupado, cambiar su valor en `.env` y volver a levantar Compose. Si se cambia el puerto del Gateway, ajustar también `mpazHostPort` en la configuración de Gradle del frontend local (sin editar Kotlin).

Si se ejecutan los microservicios mediante Maven fuera de Docker, iniciar únicamente MySQL con `docker compose up -d mysql` y usar los puertos nativos 18081–18084 y Gateway 18080. Esta modalidad no se ha verificado de extremo a extremo; el arranque recomendado es con Docker Compose.

## Detener y reiniciar

```bash
docker compose down
```

Los volúmenes conservan los datos de MySQL y los recursos subidos. No usar `docker compose down -v` salvo que se quiera eliminar deliberadamente los datos. Una instalación en otro directorio/proyecto de Compose puede usar volúmenes distintos.

Para consultar errores:

```bash
docker compose ps -a
docker compose logs --tail=100
```

## Demostración de persistencia y API REST (defensa)

### 1. Consultar MySQL antes y después de crear una unidad

Desde la raíz del backend, con Docker funcionando:

```powershell
docker compose exec mysql mysql -u root -p
```

Ingresar la contraseña de MySQL indicada por `MPAZ_MYSQL_ROOT_PASSWORD` en `.env`.

```sql
USE mpaz_contenidos;
SELECT id, asignatura_id, titulo, orden, estado FROM unidad ORDER BY id DESC LIMIT 10;
```

Desde Android, ingresar como UTP01 y crear una unidad con el título `Unidad demostracion`. Repetir la consulta SQL y comprobar el ID y el estado `BORRADOR` del nuevo registro. También se puede buscar por título:

```sql
SELECT id, asignatura_id, titulo, orden, estado
FROM unidad WHERE titulo = 'Unidad demostracion';
```

Para comprobar otros contenidos, las tablas son `objetivo_aprendizaje` y `contenido_didactico`:

```sql
SELECT * FROM objetivo_aprendizaje ORDER BY id DESC LIMIT 5;
SELECT * FROM contenido_didactico ORDER BY id DESC LIMIT 5;
```

Salir de MySQL con `exit;`. Si se prefiere una interfaz gráfica, conectar MySQL Workbench a `127.0.0.1:13307` con usuario `root` y la contraseña local, y consultar las mismas tablas.

### 2. Consultar la API en Postman

Primero obtener el JWT de UTP mediante `POST http://127.0.0.1:18080/api/v1/auth/demo-login`, Body → raw → JSON:

```json
{"codigoUsuario":"UTP01","clave":"demo1234"}
```

Copiar el valor de `token` de la respuesta. Crear una solicitud GET a:

```http
GET http://127.0.0.1:18080/api/v1/utp/unidades?pagina=0&tamano=100
```

En Authorization, seleccionar Bearer Token y pegar el token. La respuesta contiene `items`, `total`, `pagina` y `tamano`. Repetir el GET después de crear la unidad desde Android y buscarla en `items` (si hay más de 100 registros, consultar la página correspondiente). Si se conoce su ID, consultar directamente `GET /api/v1/utp/unidades/{id}`. La ruta UTP requiere el rol UTP.

Postman demuestra que la API devuelve el registro; la consulta directa a MySQL demuestra su persistencia. Comparar el mismo ID en ambas herramientas.

## Login demo

```http
POST /api/v1/auth/demo-login
Content-Type: application/json

{"codigoUsuario":"UTP01","clave":"demo1234"}
```

Usuarios: `UTP01`, `DOC01`, `EST01`, `ADM01` — clave `demo1234`.
Respuesta de seguridad de los usuarios demo: `firulais`.

| Rol | Rutas exclusivas |
|---|---|
| ADMIN | `/api/v1/usuarios/**`, `/api/v1/admin/cursos/**`, `/api/v1/admin/matriculas/**` |
| UTP | `/api/v1/utp/**` |
| DOCENTE | `/api/v1/docente/**` |
| ESTUDIANTE | `/api/v1/estudiante/**` |

## Cuenta de usuario

| Método y ruta | Acceso | Descripción |
|---|---|---|
| `POST /api/v1/auth/registro` | público | Crea una cuenta **ESTUDIANTE** con pregunta de seguridad |
| `POST /api/v1/auth/recuperacion/pregunta` | público | Devuelve la pregunta de seguridad del usuario |
| `POST /api/v1/auth/recuperacion` | público | Cambia la clave si la respuesta es correcta |
| `PUT /api/v1/auth/perfil` | con sesión | Edita nombre, clave o pregunta (lo sensible exige la clave actual) |

Si la cuenta está desactivada, `demo-login` responde **403** solo cuando la clave es correcta. En cualquier otro caso responde 401, para no revelar qué cuentas existen.

## Semilla relevante

- Curso `1` *2° Básico A* + matrícula EST01 (`ms-admin` V5).
- Usuario `ADM01` (V6) y preguntas de seguridad demo (V7).
- Unidad `10` + OA **`31`** + material publicados (`ms-contenidos` V3).
- Asignación demo OA 31 (`ms-progreso`).
- Actividad/prueba del OA 31 (`ms-actividades-evaluaciones`).

## Notas de integración

- `ms-contenidos` usa `MPAZ_ADMIN_URL=http://ms-admin:8081` para registrar el historial en transiciones UTP (si apunta a `127.0.0.1` dentro de Docker → **503**).
- El gateway define las rutas en `gateway/src/main/resources/application.yml`.
- Contrato compartido del equipo: ver `CONTRATO_COMPARTIDO_MPAZ_PRO_2_0.md` en el workspace EA3.

## App Android

Ver el README del [frontend Android](https://github.com/jimm-volition/mpaz-pro): funcionalidades, endpoints, APK firmado y pruebas.

Planificación del equipo: [tablero Trello](https://trello.com/b/eZ90zVyF/mpaz-pro).

# API REST de gestión de productos

API Java con Spring Boot y arquitectura hexagonal. Implementa el CRUD de productos, validación de datos e imágenes almacenadas fuera de la base relacional. En local usa H2 y almacenamiento de archivos; mediante configuración puede conectarse a PostgreSQL y Azure Blob Storage.

## Requisitos

- Java 21
- Maven (opcional: se incluye `demo/mvnw`)
- PostgreSQL si se ejecuta con el perfil `postgres`

## Ejecutar en local

Desde la raíz del repositorio:

```bash
cd demo
./mvnw spring-boot:run
```

El perfil local es el predeterminado; H2 persiste en `demo/data/` y las imágenes se guardan en `demo/uploads/`. Esos archivos no deben subirse al repositorio.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## API

| Método | Ruta | Acción |
|---|---|---|
| `POST` | `/api/productos` | Crear producto |
| `GET` | `/api/productos` | Listar productos |
| `GET` | `/api/productos/{id}` | Consultar producto |
| `PUT` | `/api/productos/{id}` | Actualizar sus datos |
| `PUT` | `/api/productos/{id}/estado` | Cambiar estado a `ACTIVO` o `INACTIVO` |
| `DELETE` | `/api/productos/{id}` | Eliminar producto y su imagen |
| `POST` | `/api/productos/{id}/imagen` | Cargar o reemplazar imagen (`multipart/form-data`, campo `archivo`) |
| `GET` | `/api/productos/{id}/imagen` | Consultar imagen |
| `DELETE` | `/api/productos/{id}/imagen` | Eliminar imagen |

Ejemplo de creación:

```bash
curl -i -X POST http://localhost:8080/api/productos \
  -H 'Content-Type: application/json' \
  -d '{"nombre":"Teclado","descripcion":"Mecánico","precio":59.90,"stock":12}'
```

Subir una imagen:

```bash
curl -i -X POST http://localhost:8080/api/productos/ID/imagen \
  -F 'archivo=@./teclado.webp'
```

Solo se aceptan archivos JPEG/JPG, PNG o WebP de hasta 5 MB. Se valida el contenido del archivo y no solo la extensión o el `Content-Type` enviado por el cliente. El nombre es obligatorio, el precio debe ser mayor que cero y el stock no puede ser negativo.

## Configuración de PostgreSQL

Activa el perfil `postgres` y configura la conexión por variables de entorno:

```bash
SPRING_PROFILES_ACTIVE=postgres \
DATABASE_URL='jdbc:postgresql://localhost:5432/productos' \
DATABASE_USERNAME=postgres \
DATABASE_PASSWORD='tu-clave' \
./mvnw spring-boot:run
```

En Azure Database for PostgreSQL, configura `DATABASE_URL`, `DATABASE_USERNAME` y `DATABASE_PASSWORD` como app settings. Para producción, reemplaza `spring.jpa.hibernate.ddl-auto=update` por migraciones versionadas (por ejemplo, Flyway) antes de publicar cambios de esquema.

## Azure Blob Storage

El contenedor configurado (`producto-imagenes` por defecto) debe ser privado. Configura la cadena como secreto/variable de entorno y habilita el adaptador:

```bash
AZURE_STORAGE_ENABLED=true
AZURE_STORAGE_CONNECTION_STRING='cadena-de-conexion'
AZURE_STORAGE_CONTAINER=producto-imagenes
```

Azure crea el contenedor si no existe; no habilita acceso público. Las imágenes se guardan bajo claves aleatorias y PostgreSQL conserva únicamente la clave. En Azure App Service agrega estas variables en **Configuration > Application settings**; no guardes credenciales en el código ni en Git.

## Arquitectura hexagonal

```mermaid
flowchart LR
  Cliente --> Web["Adaptador entrante<br/>REST / DTO / validación"]
  Web --> Caso["Puerto de entrada<br/>ProductoUseCase"]
  Caso --> Servicio["Aplicación<br/>ProductoService"]
  Servicio --> Dominio["Dominio<br/>Producto / reglas"]
  Servicio --> RepoPort["Puerto de salida<br/>ProductoRepositoryPort"]
  Servicio --> ImagenPort["Puerto de salida<br/>ImagenStoragePort"]
  RepoPort --> Jpa["Adaptador JPA"]
  Jpa --> DB[(H2 / PostgreSQL)]
  ImagenPort --> Local["Adaptador local"]
  ImagenPort --> Blob["Adaptador Azure Blob"]
```

Las dependencias apuntan hacia el dominio: los casos de uso dependen de puertos, y los adaptadores implementan esos puertos. El proveedor de almacenamiento se selecciona con `AZURE_STORAGE_ENABLED`.

## Pruebas y compilación

```bash
cd demo
./mvnw test
./mvnw verify
```

## CI/CD en GitHub Actions

El workflow de `.github/workflows/ci-cd.yml` ejecuta pruebas en cada push y pull request. Para desplegar al hacer push a `main`, configura los secretos `AZURE_WEBAPP_NAME` y `AZURE_WEBAPP_PUBLISH_PROFILE` en el repositorio y crea un App Service Linux con Java 21. El despliegue no ocurrirá hasta que se configure ese perfil de publicación. Configura también en App Service la base de datos y Blob Storage.

## Material de estudio

Consulta [`README_ESTUDIO.md`](README_ESTUDIO.md) para una guía separada sobre arquitectura hexagonal, puertos y adaptadores, flujo de solicitudes, decisiones del dominio y ruta de estudio.

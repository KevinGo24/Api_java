# Guía de estudio: arquitectura hexagonal con Spring Boot

Este documento acompaña al proyecto de productos y explica cómo estudiar su diseño. La arquitectura hexagonal (también llamada Ports and Adapters) mantiene las reglas de negocio independientes de Spring, HTTP, JPA y los proveedores de nube.

## 1. La idea central

El dominio no debería necesitar saber si la API se expone por HTTP, si los datos se guardan en PostgreSQL o si las imágenes viven en Azure. Las tecnologías externas se conectan mediante **puertos** (interfaces) y **adaptadores** (implementaciones).

La regla de dependencias es:

```text
adaptadores -> aplicación/puertos -> dominio
```

El dominio no importa clases de Spring, JPA, Azure ni controladores web. Esta inversión permite sustituir una tecnología o probar los casos de uso sin arrancar todos los servicios.

## 2. Cómo se organiza este proyecto

| Paquete | Responsabilidad | Ejemplo |
|---|---|---|
| `domain/model` | Entidades y reglas que siempre deben cumplirse | `Producto`, `EstadoProducto` |
| `domain/port/in` | Operaciones que la aplicación ofrece a sus adaptadores | `ProductoUseCase` |
| `domain/port/out` | Capacidades externas que necesita la aplicación | `ProductoRepositoryPort`, `ImagenStoragePort` |
| `application` | Orquesta los casos de uso | `ProductoService` |
| `infrastructure/adapter/in/web` | Traduce HTTP/JSON a llamadas de aplicación | `ProductoController`, DTOs, manejador de errores |
| `infrastructure/adapter/out/persistence` | Implementa persistencia relacional mediante JPA | `ProductoPersistenceAdapter` |
| `infrastructure/adapter/out/storage` | Implementa almacenamiento de imágenes local o Azure | `AlmacenamientoLocalAdapter`, `AzureBlobStorageAdapter` |

Los DTO pertenecen al adaptador web: no son entidades de dominio ni entidades JPA. La entidad JPA tampoco es el modelo de dominio; el adaptador de persistencia realiza la conversión entre ambos.

## 3. Sigue una solicitud de extremo a extremo

Al crear un producto:

1. `POST /api/productos` recibe JSON en `ProductoController`.
2. Bean Validation valida el contrato HTTP.
3. El controlador llama a `ProductoUseCase`, el puerto de entrada.
4. `ProductoService` invoca `Producto.crear`, donde el dominio aplica sus invariantes.
5. El servicio llama a `ProductoRepositoryPort`, sin conocer JPA.
6. `ProductoPersistenceAdapter` convierte el dominio a `ProductoJpaEntity` y usa Spring Data.
7. El adaptador devuelve el resultado, y el controlador produce el DTO HTTP.

Una carga de imagen sigue el mismo principio. El controlador inspecciona el formato real del archivo; la aplicación usa el puerto `ImagenStoragePort`; el adaptador activo almacena bytes localmente o en Blob. La base relacional conserva únicamente la clave de la imagen.

## 4. Reglas de negocio frente a validación HTTP

La validación de entrada evita peticiones mal formadas: por ejemplo, `@NotBlank` en el nombre. El dominio vuelve a proteger invariantes fundamentales (nombre, precio positivo y stock no negativo), incluso si mañana existe otro adaptador que no sea HTTP.

Una buena prueba para decidir dónde colocar una regla: **¿debe cumplirse aunque el producto se cree desde una tarea programada, un mensaje o una prueba?** Si sí, pertenece al dominio.

## 5. Inversión de dependencias

`ProductoService` recibe interfaces en el constructor; no construye `ProductoPersistenceAdapter` ni un cliente Azure. Spring conecta las implementaciones durante el arranque. Esto facilita:

- Sustituir almacenamiento local por Blob sin cambiar el caso de uso.
- Probar el dominio directamente y simular puertos en pruebas de aplicación.
- Mantener frameworks y detalles de infraestructura fuera de las reglas.

No toda interfaz es automáticamente un buen puerto: debe representar una necesidad del caso de uso, no reflejar mecánicamente cada clase del framework.

## 6. Manejo de errores

`ApiExceptionHandler` transforma errores conocidos en respuestas HTTP coherentes: recurso ausente (`404`), entrada inválida (`400`) y archivo demasiado grande (`413`). Las reglas de dominio lanzan excepciones de argumentos; la aplicación usa una excepción específica para recursos que no existen.

Al añadir una excepción nueva, define qué significa en términos del caso de uso y qué estado HTTP debe recibir. Evita capturar cualquier excepción y devolver una respuesta exitosa: eso oculta fallos reales.

## 7. Persistencia e imágenes

- `ProductoJpaEntity` define el esquema persistente; no contiene reglas de negocio.
- `ProductoPersistenceAdapter` implementa el puerto relacional.
- `ImagenStoragePort` separa las imágenes de la base de datos.
- El adaptador Azure usa un contenedor privado; la API sirve la imagen al usuario autenticado/autorizado por la propia API cuando se agregue autenticación.

La escritura en una base SQL y en Blob no forma una transacción distribuida. Si una operación de nube falla después de confirmar la base de datos, puede requerirse reintento o limpieza. Para un sistema de producción con garantía fuerte, estudia el patrón **Outbox**, tareas de reconciliación e idempotencia.

## 8. Ruta de estudio práctica

1. Lee `Producto` y enumera qué estados inválidos impide.
2. Sigue `ProductoController -> ProductoUseCase -> ProductoService`.
3. Dibuja la dirección de cada llamada y clasifica cada elemento como puerto o adaptador.
4. Compara `ProductoRepositoryPort` con su adaptador JPA.
5. Compara ambos adaptadores de `ImagenStoragePort`; observa que el caso de uso no cambia.
6. Ejecuta las pruebas y agrega una prueba por regla de dominio.
7. Prueba los endpoints con Swagger/cURL: caso válido, nombre vacío, precio cero, stock negativo, producto inexistente y carga de formatos inválidos.
8. Cambia el proveedor de almacenamiento desde configuración, sin modificar dominio o aplicación.

## 9. Comandos de trabajo

Desde `demo/`:

```bash
./mvnw test
./mvnw verify
./mvnw spring-boot:run
```

Para entender dependencias Maven y perfiles, revisa `pom.xml` y `src/main/resources/application.properties`. El README principal explica cómo conectar PostgreSQL, configurar Blob privado y preparar el despliegue.

## Glosario breve

- **Dominio:** conceptos y reglas del problema.
- **Caso de uso:** una acción concreta que la aplicación ofrece.
- **Puerto:** interfaz que expresa una entrada o una dependencia externa.
- **Adaptador:** implementación que conecta un puerto con una tecnología.
- **DTO:** objeto de transferencia que define el formato de entrada/salida de una API.
- **ORM:** herramienta que relaciona objetos con tablas; aquí se usa JPA/Hibernate.

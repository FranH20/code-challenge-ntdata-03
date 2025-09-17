# code-challenge-nttdata-03

Microservice para la toma y exposición de posturas de compra y venta de divisas.

## Stack
- Quarkus
- Vertx
- Kafka
- REST API
- SSE (Server-Sent Events)
- JUnit 5
- RestAssured
- Testcontainers
- Docker
- Docker Compose
- OpenAPI
- Swagger UI
- Mutiny
- Java 17

## Funcionamiento
Diagrama de actividad sobre el endpoint `GET /exchange/realtime`:

![Diagrama de actividad](./docs/images/activity-diagram.png)

## Endpoints del microservicio

La aplicación expone los siguientes endpoints en `http://localhost:8080`:

### `POST /exchange`
- **Descripción:** Crea una nueva postura de compra o venta de divisas.
- **Producción:** `application/json`

### `GET /exchange/{profile}`
- **Descripción:** Obtiene las posturas asociadas a un perfil específico.
- **Producción:** application/json

### `GET /exchange/all`
- **Descripción:** Lista todas las posturas registradas.
- **Producción:** application/json

### `GET /exchange/realtime`
- **Descripción:** Recibe actualizaciones en tiempo real de las posturas mediante SSE (Server-Sent Events).
- **Producción:** text/event-stream

## `GET /q/swagger-ui/`
- **Descripción:** Interfaz de usuario de Swagger para explorar y probar los endpoints de la API.
- **Producción:** text/html

## `/web/index.html`
- **Descripción:** Interfaz web para interactuar con el microservicio de posturas de divisas.
- **Producción:** text/html

![Interfaz web](./docs/images/web-interface.png)

## Pregunta del desafío
**Pregunta:** ¿Que solucion darias en un esquema donde tienes múltiples réplicas de MS y seguir ofreciendo la capacidad de realtime view?.

**Respuesta:** Implementaría un sistema de mensajería distribuida, como Apache Kafka, para manejar la comunicación entre las réplicas del microservicio.
Cada réplica podría publicar y suscribirse a eventos de actualización de posturas en tiempo real. 
De esta manera, cuando una postura se actualiza en una réplica, el cambio se propaga a todas las demás réplicas a través de Kafka, asegurando que todas las instancias tengan la información más reciente y que podamos ofrecer ver en tiempo real a los usuarios.

## Correr la aplicación con docker-compose

1. Corre el siguiente comando en tu terminal: 
``mvn package -DskipTests=true``
2. Asegúrate de tener Docker y Docker Compose instalados en tu máquina.
2. Navega al directorio donde se encuentra el archivo `docker-compose.yml`.
3. Ejecuta el siguiente comando para iniciar los servicios definidos en el archivo `docker-compose.yml
```shell script
   docker-compose up -d --build
   ```
# TaskMania - Backend

Backend de **TaskMania**, una aplicación desarrollada en **Spring Boot** que gestiona usuarios y tareas.  
Este módulo expone una API REST para realizar operaciones CRUD sobre las entidades principales: **User** y **Task**.  

## 🚀 Tecnologías utilizadas
- Java 22  
- Spring Boot  
- Spring Data JPA  
- H2 Database (en memoria)  
- Maven  
- Lombok  
- Swagger UI (OpenAPI 3)

## 📂 Estructura del proyecto

src/main/java/com/example/demo/
├── controller
│ ├── TaskController.java
│ └── UserController.java
│
├── dto
│ ├── TaskRequest.java
│ ├── TaskResponse.java
│ ├── UserRequest.java
│ └── UserResponse.java
│
├── model
│ ├── Task.java
│ └── User.java
│
├── repository
│ ├── TaskRepository.java
│ └── UserRepository.java
│
└── service
├── TaskService.java
└── UserService.java


## ⚙️ Configuración

En `application.properties` está configurada la base de datos en memoria **H2**:

```properties
spring.application.name=demo

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

spring.datasource.url=jdbc:h2:mem:taskmania;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update

Consola H2: http://localhost:8080/h2-console

Driver: org.h2.Driver

URL: jdbc:h2:mem:taskmania

User: sa

Password: (vacío)

📌 Endpoints disponibles
🔹 Usuarios (/user)

POST /user → Crear usuario

{
  "nombre": "Celeste",
  "email": "celeste@example.com",
  "telefono": "3108250516"
}

GET /user → Listar todos los usuarios

GET /user/{id} → Obtener usuario por id

PUT /user/{id} → Actualizar usuario

DELETE /user/{id} → Eliminar usuario

Tareas (/task)

POST /task → Crear tarea

{
  "nombre": "Estudiar Spring",
  "descripcion": "Repasar controladores y servicios",
  "estado": true
}

GET /task → Listar todas las tareas

GET /task/{id} → Obtener tarea por id

PUT /task/{id} → Actualizar tarea

DELETE /task/{id} → Eliminar tarea

Ejecución

Clonar el repositorio

git clone <url-del-repo>
cd TaskMania/Backend

Compilar y ejecutar con Maven

mvn spring-boot:run

El servidor correrá en:

http://localhost:8080

## ⚙️ Documentación de Instalación e Implementación de Swagger UI (OpenAPI 3)

Esta documentación detalla los pasos seguidos para **instalar e implementar Swagger UI** (usando la implementación `springdoc-openapi`) en su proyecto Spring Boot, enfocándose en el controlador `TaskController`.

---

### 1.  Adición de Dependencia Maven (o Gradle)

Se añadió la siguiente dependencia al archivo de configuración de su proyecto (`pom.xml` si usa Maven, o `build.gradle` si usa Gradle). Esta dependencia integra la generación de documentación OpenAPI 3 y la interfaz de usuario de Swagger.

* **Dependencia utilizada:**

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.8</version>
</dependency>
```

## 2 Creación y Configuración de OpenAPI

Se creó el archivo de configuración **`OpenAPIConfig.java`** dentro del paquete `com.example.demo.config` para definir la información básica de la documentación de la API. Este archivo es fundamental para configurar los metadatos globales que se mostrarán en la interfaz de **Swagger UI**.

---

### Detalles del Archivo

* **Ubicación:** `src/main/java/com/example/demo/config/OpenAPIConfig.java`
* **Propósito:** Este `@Bean` configura el objeto `OpenAPI` con el título, versión y descripción de la API.

### Contenido

```java
package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Documentación de mi API")
                        .version("1.0.0")
                        .description("Documentación generada automáticamente con OpenAPI 3 y Swagger UI"));
    }
}
```

## 3  Anotaciones en TaskController.java

Se implementaron las anotaciones de OpenAPI 3 (del paquete `io.swagger.v3.oas.annotations.*`) directamente en el controlador `TaskController` para documentar los _endpoints_ y los modelos.

---

### 3.1. Anotaciones a Nivel de Clase

Se utilizó la anotación **`@Tag`** para **agrupar y describir** el conjunto de _endpoints_ de este controlador. Esta etiqueta define el nombre del grupo y una descripción que aparecerá en la interfaz de Swagger UI.

### Implementación

```java
import io.swagger.v3.oas.annotations.tags.Tag;
// ... otras importaciones

@RestController
@RequestMapping("/task")
@Tag(name = "Task Controller", description = "CRUD y exportación de tareas") 
public class TaskController {
// ...
}
```

## 3.2. Anotaciones a Nivel de Método (Endpoints) 📌

Cada método del controlador `TaskController` fue anotado individualmente con **`@Operation`** (para el resumen y la descripción) y **`@ApiResponse`** o **`@Parameter`** cuando fue necesario.

Estas anotaciones proporcionan la documentación detallada de cada operación (endpoint) que será visible en Swagger UI.

---

### Tabla de Documentación de Endpoints

| Endpoint | Anotaciones Clave | Propósito |
| :--- | :--- | :--- |
| **`POST /task`** | `@Operation`, `@ApiResponse` | Documenta la creación de la tarea y el código de respuesta esperado (ej. 200). |
| **`GET /task`** | `@Operation` | Documenta la recuperación y listado de todas las tareas. |
| **`GET /task/id/{id}`** | `@Operation`, `@Parameter` | Documenta la búsqueda por ID y describe el parámetro de la ruta (`id`). |
| **`PUT /task/id/{id}`** | `@Operation`, `@Parameter` | Documenta la actualización de una tarea existente y su parámetro. |
| **`DELETE /task/id/{id}`** | `@Operation`, `@ApiResponse` | Documenta la eliminación de una tarea y el código de respuesta. |

## 4.  Acceso a la Documentación (Swagger UI)

Una vez que la aplicación **Spring Boot** se inicia y se ejecuta correctamente, la documentación interactiva generada por **Swagger UI** (a través de la librería `springdoc-openapi`) estará automáticamente disponible.

No se requiere configuración adicional en archivos como `application.properties` o `application.yml`, ya que la dependencia proporciona una configuración automática por defecto.

---

### Cómo Acceder

La interfaz de usuario de Swagger se encuentra accesible a través de la siguiente ruta:

* **URL de Acceso General:** `http://<host>:<puerto>/swagger-ui/index.html`

* **Ejemplo Común (Ejecución Local):** `http://localhost:8080/swagger-ui/index.html`

Simplemente navegue a esta URL en su navegador web para ver la documentación de su **`Task Controller`** y probar sus _endpoints_.
# Especificación OpenAPI - Guía de Estándares

Este documento establece las directrices y estándares para documentar APIs REST utilizando OpenAPI 3.0 en microservicios.

## Propósito

Servir como referencia para desarrolladores al generar endpoints utilizando GitHub Copilot, asegurando consistencia en todos los microservicios de la organización.

---

## 1. Estructura Estándar de Respuestas

### 1.1 Response Envelope

Todas las respuestas deben estar envueltas en `ApiResponseEnvelope<T>`:

```java
public class ApiResponseEnvelope<T> {
    private T data;              // Payload de datos (null en error)
    private Meta meta;           // Metadatos de la respuesta
    private ErrorResponse error; // Detalles del error (null en éxito)
}
```

### 1.2 Respuesta Exitosa

```json
{
  "data": {
    "id": "123",
    "name": "Ejemplo"
  },
  "meta": {
    "version": "1.0",
    "correlationId": "550e8400-e29b-41d4-a716-446655440000"
  },
  "error": null
}
```

### 1.3 Respuesta de Error

```json
{
  "data": null,
  "meta": {
    "version": "1.0",
    "correlationId": "550e8400-e29b-41d4-a716-446655440000"
  },
  "error": {
    "errorCode": "VALIDATION_ERROR",
    "message": "El campo 'email' es requerido",
    "correlationId": "550e8400-e29b-41d4-a716-446655440000",
    "timestamp": "2024-01-15T10:30:00Z"
  }
}
```

---

## 2. Headers Estándar

| Header | Tipo | Requerido | Descripción |
|--------|------|-----------|-------------|
| `X-Correlation-Id` | string (UUID) | Recomendado | Identificador único para trazabilidad |
| `Content-Type` | string | Sí | `application/json` |
| `Authorization` | string | Condicional | `Bearer {token}` para endpoints protegidos |
| `Accept-Language` | string | No | Idioma preferido para mensajes |

---

## 3. Códigos de Estado HTTP

### 3.1 Respuestas Exitosas

| Código | Uso |
|--------|-----|
| 200 | Operación exitosa (GET, PUT, PATCH) |
| 201 | Recurso creado exitosamente (POST) |
| 204 | Operación exitosa sin contenido (DELETE) |

### 3.2 Errores del Cliente

| Código | ErrorCode | Uso |
|--------|-----------|-----|
| 400 | `VALIDATION_ERROR` | Datos de entrada inválidos |
| 401 | `AUTHENTICATION_FAILED` | Credenciales incorrectas |
| 401 | `TOKEN_INVALID` | Token malformado |
| 401 | `TOKEN_EXPIRED` | Token expirado |
| 403 | `FORBIDDEN` | Sin permisos para el recurso |
| 404 | `NOT_FOUND` | Recurso no encontrado |
| 409 | `CONFLICT` | Conflicto con estado actual |
| 422 | `UNPROCESSABLE_ENTITY` | Entidad no procesable |

### 3.3 Errores del Servidor

| Código | ErrorCode | Uso |
|--------|-----------|-----|
| 500 | `INTERNAL_ERROR` | Error interno no esperado |
| 502 | `BAD_GATEWAY` | Error en servicio upstream |
| 503 | `SERVICE_UNAVAILABLE` | Servicio no disponible |
| 504 | `GATEWAY_TIMEOUT` | Timeout en servicio upstream |

---

## 4. Convenciones de Nomenclatura

### 4.1 Endpoints

```
/{version}/{dominio}/{recurso}
```

- **version**: `v1`, `v2`, etc.
- **dominio**: Área funcional (`auth`, `users`, `orders`)
- **recurso**: Sustantivo en plural (`users`, `products`)

**Ejemplos:**
```
POST   /api/v1/auth/login
GET    /api/v1/users
GET    /api/v1/users/{id}
POST   /api/v1/orders
DELETE /api/v1/orders/{id}
```

### 4.2 Schemas

| Tipo | Convención | Ejemplo |
|------|------------|---------|
| Request | `{Entidad}{Acción}Request` | `UserCreateRequest` |
| Response | `{Entidad}{Acción}Response` | `UserCreateResponse` |
| DTO | `{Entidad}Dto` | `UserDto` |
| Envelope | `{Response}Envelope` | `UserResponseEnvelope` |

### 4.3 Operaciones

| Método | operationId | Ejemplo |
|--------|-------------|---------|
| GET (lista) | `list{Recursos}` | `listUsers` |
| GET (uno) | `get{Recurso}` | `getUser` |
| POST | `create{Recurso}` | `createUser` |
| PUT | `update{Recurso}` | `updateUser` |
| PATCH | `patch{Recurso}` | `patchUser` |
| DELETE | `delete{Recurso}` | `deleteUser` |

---

## 5. Anotaciones OpenAPI (Spring Boot)

### 5.1 Controlador

```java
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Gestión de usuarios")
public class UserController {

    @Operation(
        summary = "Obtener usuario por ID",
        description = "Retorna los datos de un usuario específico"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Usuario encontrado",
            content = @Content(schema = @Schema(implementation = UserResponseEnvelope.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Usuario no encontrado",
            content = @Content(schema = @Schema(implementation = ErrorEnvelope.class))
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseEnvelope<UserDto>> getUser(
        @Parameter(description = "ID del usuario") @PathVariable Long id,
        @Parameter(description = "ID de correlación")
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        // implementación
    }
}
```

### 5.2 Schemas

```java
@Schema(description = "Datos para crear un usuario")
public class UserCreateRequest {

    @Schema(
        description = "Correo electrónico del usuario",
        example = "usuario@ejemplo.com",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    @Email
    private String email;

    @Schema(
        description = "Nombre completo",
        example = "Juan Pérez",
        maxLength = 100
    )
    @Size(max = 100)
    private String name;
}
```

---

## 6. Configuración springdoc-openapi

### 6.1 Dependencia Maven

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### 6.2 Configuración application.yml

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    operations-sorter: method
    tags-sorter: alpha
  info:
    title: ${spring.application.name} API
    version: 1.0.0
    description: API REST del microservicio
```

### 6.3 Configuración Java

```java
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Nombre del Servicio API")
                .version("1.0.0")
                .description("Descripción del microservicio")
                .contact(new Contact()
                    .name("Equipo de Desarrollo")
                    .email("desarrollo@empresa.com")))
            .components(new Components()
                .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
```

---

## 7. Validaciones

### 7.1 Documentar Validaciones

```yaml
properties:
  email:
    type: string
    format: email
    minLength: 5
    maxLength: 255
    description: Correo electrónico (requerido, formato válido)
    example: "usuario@ejemplo.com"
  age:
    type: integer
    minimum: 0
    maximum: 150
    description: Edad del usuario
  status:
    type: string
    enum: [ACTIVE, INACTIVE, PENDING]
    description: Estado del registro
```

### 7.2 Anotaciones de Validación

```java
@NotBlank(message = "El email es requerido")
@Email(message = "Formato de email inválido")
@Size(max = 255, message = "Máximo 255 caracteres")
private String email;
```

---

## 8. Documentación de Seguridad

```yaml
security:
  - bearer-jwt: []

components:
  securitySchemes:
    bearer-jwt:
      type: http
      scheme: bearer
      bearerFormat: JWT
      description: Token JWT obtenido del endpoint /auth/login
```

---

## 9. Ejemplos en Documentación

Siempre incluir ejemplos realistas:

```yaml
examples:
  UsuarioActivo:
    summary: Usuario activo
    value:
      id: "123"
      email: "juan@ejemplo.com"
      name: "Juan Pérez"
      status: "ACTIVE"
  UsuarioInactivo:
    summary: Usuario inactivo
    value:
      id: "456"
      email: "maria@ejemplo.com"
      name: "María García"
      status: "INACTIVE"
```

---

## 10. Checklist de Revisión

Antes de aprobar documentación OpenAPI, verificar:

- [ ] Todos los endpoints tienen `summary` y `description`
- [ ] Todos los parámetros están documentados
- [ ] Todas las respuestas posibles están definidas
- [ ] Los schemas tienen ejemplos
- [ ] Los códigos de error siguen el catálogo estándar
- [ ] Se usa `ApiResponseEnvelope` para todas las respuestas
- [ ] El header `X-Correlation-Id` está documentado
- [ ] Las validaciones están reflejadas en el schema

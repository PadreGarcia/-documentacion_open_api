# Guía de Esquemas de Datos

Este documento define los esquemas estándar y plantillas para documentar modelos de datos en APIs REST.

---

## 1. Esquemas Base (Obligatorios)

Todos los microservicios deben implementar estos esquemas base.

### 1.1 ApiResponseEnvelope\<T>

Wrapper genérico obligatorio para todas las respuestas de la API.

```java
public class ApiResponseEnvelope<T> {
    private T data;              // Payload de datos (null en error)
    private Meta meta;           // Metadatos de la respuesta
    private ErrorResponse error; // Detalles del error (null en éxito)

    public static <T> ApiResponseEnvelope<T> success(T data) {
        return new ApiResponseEnvelope<>(data, new Meta("1.0", null), null);
    }

    public static <T> ApiResponseEnvelope<T> error(ErrorResponse error) {
        return new ApiResponseEnvelope<>(null, new Meta("1.0", null), error);
    }
}
```

**OpenAPI Schema:**
```yaml
ApiResponseEnvelope:
  type: object
  properties:
    data:
      description: Datos de respuesta (null en caso de error)
    meta:
      $ref: '#/components/schemas/Meta'
    error:
      $ref: '#/components/schemas/ErrorResponse'
```

---

### 1.2 Meta

Metadatos incluidos en cada respuesta.

```java
public class Meta {
    private String version;        // Versión de la API
    private String correlationId;  // UUID para trazabilidad
}
```

**OpenAPI Schema:**
```yaml
Meta:
  type: object
  properties:
    version:
      type: string
      description: Versión de la API
      example: "1.0"
    correlationId:
      type: string
      format: uuid
      description: Identificador único para trazabilidad
      example: "550e8400-e29b-41d4-a716-446655440000"
```

---

### 1.3 ErrorResponse

Estructura estándar para respuestas de error.

```java
public class ErrorResponse {
    private String errorCode;      // Código de error estandarizado
    private String message;        // Mensaje descriptivo
    private String correlationId;  // UUID de correlación
    private Instant timestamp;     // Momento del error
}
```

**OpenAPI Schema:**
```yaml
ErrorResponse:
  type: object
  required:
    - errorCode
    - message
    - timestamp
  properties:
    errorCode:
      type: string
      description: Código de error del catálogo estándar
      enum:
        - VALIDATION_ERROR
        - AUTHENTICATION_FAILED
        - TOKEN_INVALID
        - TOKEN_EXPIRED
        - FORBIDDEN
        - NOT_FOUND
        - CONFLICT
        - INTERNAL_ERROR
      example: "VALIDATION_ERROR"
    message:
      type: string
      description: Mensaje descriptivo del error
      example: "El campo 'email' es requerido"
    correlationId:
      type: string
      format: uuid
      description: ID de correlación para trazabilidad
      example: "550e8400-e29b-41d4-a716-446655440000"
    timestamp:
      type: string
      format: date-time
      description: Momento en que ocurrió el error
      example: "2024-01-15T10:30:00Z"
```

---

## 2. Plantillas de Request

### 2.1 Request Simple

```yaml
{Entidad}CreateRequest:
  type: object
  required:
    - campo_requerido
  properties:
    campo_requerido:
      type: string
      minLength: 1
      maxLength: 100
      description: Descripción del campo
      example: "valor_ejemplo"
    campo_opcional:
      type: string
      description: Campo opcional
      example: "valor_opcional"
```

**Ejemplo Java:**
```java
@Schema(description = "Datos para crear un usuario")
public class UserCreateRequest {

    @Schema(description = "Email del usuario", example = "user@example.com", requiredMode = RequiredMode.REQUIRED)
    @NotBlank
    @Email
    private String email;

    @Schema(description = "Nombre completo", example = "Juan Pérez", maxLength = 100)
    @Size(max = 100)
    private String name;
}
```

---

### 2.2 Request con Validaciones

```yaml
{Entidad}Request:
  type: object
  required:
    - email
    - age
    - status
  properties:
    email:
      type: string
      format: email
      minLength: 5
      maxLength: 255
      description: Correo electrónico válido
      example: "usuario@ejemplo.com"
    age:
      type: integer
      minimum: 0
      maximum: 150
      description: Edad del usuario
      example: 25
    status:
      type: string
      enum: [ACTIVE, INACTIVE, PENDING]
      description: Estado del registro
      example: "ACTIVE"
    tags:
      type: array
      items:
        type: string
      minItems: 1
      maxItems: 10
      description: Etiquetas asociadas
      example: ["vip", "premium"]
```

---

## 3. Plantillas de Response

### 3.1 Response Simple

```yaml
{Entidad}Response:
  type: object
  properties:
    id:
      type: string
      description: Identificador único
      example: "123"
    campo1:
      type: string
      description: Descripción del campo
      example: "valor"
    createdAt:
      type: string
      format: date-time
      description: Fecha de creación
      example: "2024-01-15T10:30:00Z"
```

---

### 3.2 Response Paginado

```yaml
{Entidad}PageResponse:
  type: object
  properties:
    content:
      type: array
      items:
        $ref: '#/components/schemas/{Entidad}Response'
      description: Lista de elementos
    page:
      type: integer
      description: Número de página actual
      example: 0
    size:
      type: integer
      description: Elementos por página
      example: 20
    totalElements:
      type: integer
      format: int64
      description: Total de elementos
      example: 100
    totalPages:
      type: integer
      description: Total de páginas
      example: 5
```

---

## 4. Tipos de Datos Estándar

### 4.1 Tipos Primitivos

| Tipo Java | OpenAPI type | format | Ejemplo |
|-----------|--------------|--------|---------|
| String | string | - | "texto" |
| Integer | integer | int32 | 42 |
| Long | integer | int64 | 9223372036854775807 |
| Double | number | double | 3.14159 |
| BigDecimal | number | - | 99.99 |
| Boolean | boolean | - | true |

### 4.2 Tipos de Fecha/Hora

| Tipo Java | OpenAPI type | format | Ejemplo |
|-----------|--------------|--------|---------|
| LocalDate | string | date | "2024-01-15" |
| LocalDateTime | string | date-time | "2024-01-15T10:30:00" |
| Instant | string | date-time | "2024-01-15T10:30:00Z" |
| ZonedDateTime | string | date-time | "2024-01-15T10:30:00+00:00" |

### 4.3 Tipos Especiales

| Uso | OpenAPI type | format | Ejemplo |
|-----|--------------|--------|---------|
| UUID | string | uuid | "550e8400-e29b-41d4-a716-446655440000" |
| Email | string | email | "user@example.com" |
| URL | string | uri | "https://example.com" |
| Password | string | password | "********" |
| Binario | string | binary | - |
| Base64 | string | byte | "SGVsbG8gV29ybGQ=" |

---

## 5. Validaciones Comunes

### 5.1 Anotaciones Java y OpenAPI

| Validación | Java | OpenAPI |
|------------|------|---------|
| Requerido | @NotNull, @NotBlank | required: [campo] |
| Longitud mín | @Size(min=X) | minLength: X |
| Longitud máx | @Size(max=X) | maxLength: X |
| Valor mínimo | @Min(X) | minimum: X |
| Valor máximo | @Max(X) | maximum: X |
| Patrón regex | @Pattern(regexp="X") | pattern: "X" |
| Email | @Email | format: email |
| Enum | Enum class | enum: [A, B, C] |

### 5.2 Ejemplo Completo

```java
@Schema(description = "Datos del producto")
public class ProductRequest {

    @Schema(description = "Nombre del producto", minLength = 1, maxLength = 100)
    @NotBlank
    @Size(min = 1, max = 100)
    private String name;

    @Schema(description = "Precio", minimum = "0.01")
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    @Schema(description = "SKU", pattern = "^[A-Z]{3}-\\d{6}$")
    @Pattern(regexp = "^[A-Z]{3}-\\d{6}$")
    private String sku;
}
```

```yaml
ProductRequest:
  type: object
  required:
    - name
    - price
  properties:
    name:
      type: string
      minLength: 1
      maxLength: 100
      description: Nombre del producto
      example: "Laptop Pro"
    price:
      type: number
      minimum: 0.01
      description: Precio del producto
      example: 999.99
    sku:
      type: string
      pattern: "^[A-Z]{3}-\\d{6}$"
      description: SKU del producto
      example: "LAP-000123"
```

---

## 6. Estructura de Paquetes Recomendada

```
com.empresa.{servicio}
├── api.model
│   ├── ApiResponseEnvelope.java
│   ├── Meta.java
│   ├── ErrorResponse.java
│   ├── {Entidad}Request.java
│   └── {Entidad}Response.java
├── domain
│   └── {Entidad}Entity.java
└── dto
    └── {Entidad}Dto.java
```

---

## 7. Checklist de Schemas

- [ ] Usar `ApiResponseEnvelope` para todas las respuestas
- [ ] Incluir `Meta` con version y correlationId
- [ ] Definir `ErrorResponse` con códigos estándar
- [ ] Documentar todos los campos con description
- [ ] Incluir ejemplos realistas
- [ ] Especificar validaciones (required, min, max, pattern)
- [ ] Usar formatos apropiados (email, uuid, date-time)
- [ ] Mapear correctamente tipos Java a OpenAPI

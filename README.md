# Documentación OpenAPI - Estándar para Microservicios

Repositorio de estándares y guías para documentar APIs REST utilizando OpenAPI 3.0. Diseñado para integrarse con GitHub Copilot Workspace y servir como referencia para el desarrollo de microservicios.

## Propósito

Este repositorio establece las convenciones y mejores prácticas para:
- Documentar endpoints REST con OpenAPI 3.0
- Estructurar respuestas de API de forma consistente
- Configurar springdoc-openapi en proyectos Spring Boot
- Mantener catálogos de esquemas y códigos de error

## Estructura

```
documentacion_open_api/
├── docs/                           # Guías y estándares
│   ├── OPENAPI_SPEC.md             # Especificación y convenciones OpenAPI
│   ├── ENDPOINTS_CATALOG.md        # Guía para documentar endpoints
│   └── SCHEMAS.md                  # Estándares para esquemas de datos
├── schemas/                        # Plantillas y esquemas JSON
│   ├── response-envelope.schema.json
│   └── error-response.schema.json
└── examples/                       # Ejemplos de implementación
    ├── spring-boot/                # Configuración para Spring Boot
    └── templates/                  # Plantillas reutilizables
```

## Uso con GitHub Copilot

Al generar endpoints o configurar OpenAPI en un microservicio, referencia:

```
Referencia: documentacion_open_api/docs/OPENAPI_SPEC.md
```

### Ejemplo de Prompt

```markdown
Configura springdoc-openapi en este proyecto Spring Boot siguiendo
los estándares definidos en documentacion_open_api/docs/OPENAPI_SPEC.md

Incluye:
- Dependencia en pom.xml
- Anotaciones @Operation en controladores
- Estructura ApiResponseEnvelope para respuestas
```

## Estándares Principales

### 1. Estructura de Respuesta

Todas las APIs deben usar un envelope estándar:

```json
{
  "data": { },
  "meta": {
    "version": "1.0",
    "correlationId": "uuid"
  },
  "error": null
}
```

### 2. Códigos de Error Estándar

| Código | HTTP | Uso |
|--------|------|-----|
| `VALIDATION_ERROR` | 400 | Datos de entrada inválidos |
| `AUTHENTICATION_FAILED` | 401 | Credenciales incorrectas |
| `UNAUTHORIZED` | 401 | Token inválido o expirado |
| `FORBIDDEN` | 403 | Sin permisos suficientes |
| `NOT_FOUND` | 404 | Recurso no encontrado |
| `INTERNAL_ERROR` | 500 | Error interno del servidor |

### 3. Headers Requeridos

| Header | Descripción |
|--------|-------------|
| `X-Correlation-Id` | UUID para trazabilidad entre servicios |
| `Content-Type` | `application/json` |

## Configuración Spring Boot

### Dependencia Maven

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### URLs Generadas

| URL | Descripción |
|-----|-------------|
| `/v3/api-docs` | Especificación OpenAPI JSON |
| `/v3/api-docs.yaml` | Especificación OpenAPI YAML |
| `/swagger-ui.html` | Interfaz Swagger UI |

## Archivos Relacionados

| Documento | Propósito |
|-----------|-----------|
| [OPENAPI_SPEC.md](docs/OPENAPI_SPEC.md) | Convenciones y estándares detallados |
| [ENDPOINTS_CATALOG.md](docs/ENDPOINTS_CATALOG.md) | Guía para documentar endpoints |
| [SCHEMAS.md](docs/SCHEMAS.md) | Definición de esquemas estándar |

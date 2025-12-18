# Guía para Documentar Endpoints

Este documento establece el formato estándar para documentar endpoints en catálogos de API.

---

## 1. Estructura del Catálogo

Cada catálogo de endpoints debe contener:

1. **Resumen de Endpoints** - Tabla con visión general
2. **Detalle por Endpoint** - Documentación completa
3. **Catálogo de Códigos de Error** - Errores específicos del dominio
4. **Ejemplos con cURL** - Pruebas rápidas

---

## 2. Plantilla de Resumen

```markdown
## Resumen de Endpoints

| Método | Endpoint | Descripción | Autenticación |
|--------|----------|-------------|---------------|
| GET | `/api/v1/{dominio}` | Listar recursos | Bearer Token |
| GET | `/api/v1/{dominio}/{id}` | Obtener recurso | Bearer Token |
| POST | `/api/v1/{dominio}` | Crear recurso | Bearer Token |
| PUT | `/api/v1/{dominio}/{id}` | Actualizar recurso | Bearer Token |
| DELETE | `/api/v1/{dominio}/{id}` | Eliminar recurso | Bearer Token |
```

---

## 3. Plantilla de Endpoint

### 3.1 Estructura Completa

```markdown
## {MÉTODO} {PATH}

### Descripción
Breve descripción de qué hace el endpoint y cuándo usarlo.

### Request

**Headers:**
| Header | Requerido | Descripción |
|--------|-----------|-------------|
| `Content-Type` | Sí | `application/json` |
| `Authorization` | Sí | `Bearer {token}` |
| `X-Correlation-Id` | No | UUID para trazabilidad |

**Path Parameters:**
| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| id | string/number | Identificador del recurso |

**Query Parameters:**
| Parámetro | Tipo | Requerido | Descripción |
|-----------|------|-----------|-------------|
| page | integer | No | Número de página (default: 0) |
| size | integer | No | Tamaño de página (default: 20) |

**Body:**
```json
{
  "campo1": "tipo",
  "campo2": "tipo"
}
```

| Campo | Tipo | Requerido | Validación |
|-------|------|-----------|------------|
| campo1 | string | Sí | No vacío, máx 100 chars |
| campo2 | number | No | Mínimo 0 |

### Responses

**200 - Éxito:**
```json
{
  "data": { ... },
  "meta": { "version": "1.0", "correlationId": "uuid" },
  "error": null
}
```

**400 - Error de Validación:**
```json
{
  "data": null,
  "meta": { ... },
  "error": {
    "errorCode": "VALIDATION_ERROR",
    "message": "Descripción del error",
    "correlationId": "uuid",
    "timestamp": "2024-01-15T10:30:00Z"
  }
}
```
```

---

## 4. Ejemplo: Endpoint CRUD

### GET /api/v1/products

#### Descripción
Lista todos los productos con paginación opcional.

#### Request

**Headers:**
| Header | Requerido | Descripción |
|--------|-----------|-------------|
| `Authorization` | Sí | `Bearer {token}` |
| `X-Correlation-Id` | No | UUID para trazabilidad |

**Query Parameters:**
| Parámetro | Tipo | Requerido | Default | Descripción |
|-----------|------|-----------|---------|-------------|
| page | integer | No | 0 | Número de página |
| size | integer | No | 20 | Elementos por página |
| sort | string | No | id,asc | Campo y dirección de ordenamiento |

#### Responses

**200 - Lista de productos:**
```json
{
  "data": {
    "content": [
      {
        "id": "123",
        "name": "Producto A",
        "price": 99.99,
        "status": "ACTIVE"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  },
  "meta": {
    "version": "1.0",
    "correlationId": "550e8400-e29b-41d4-a716-446655440000"
  },
  "error": null
}
```

**401 - No autorizado:**
```json
{
  "data": null,
  "meta": { "version": "1.0", "correlationId": "uuid" },
  "error": {
    "errorCode": "TOKEN_INVALID",
    "message": "Token is invalid or expired",
    "correlationId": "uuid",
    "timestamp": "2024-01-15T10:30:00Z"
  }
}
```

---

### POST /api/v1/products

#### Descripción
Crea un nuevo producto en el catálogo.

#### Request

**Headers:**
| Header | Requerido | Descripción |
|--------|-----------|-------------|
| `Content-Type` | Sí | `application/json` |
| `Authorization` | Sí | `Bearer {token}` |
| `X-Correlation-Id` | No | UUID para trazabilidad |

**Body:**
```json
{
  "name": "Producto Nuevo",
  "description": "Descripción del producto",
  "price": 149.99,
  "category": "ELECTRONICS"
}
```

| Campo | Tipo | Requerido | Validación |
|-------|------|-----------|------------|
| name | string | Sí | 1-100 caracteres |
| description | string | No | Máximo 500 caracteres |
| price | number | Sí | Mayor a 0 |
| category | string | Sí | Enum: ELECTRONICS, CLOTHING, FOOD |

#### Responses

**201 - Producto creado:**
```json
{
  "data": {
    "id": "456",
    "name": "Producto Nuevo",
    "description": "Descripción del producto",
    "price": 149.99,
    "category": "ELECTRONICS",
    "status": "ACTIVE",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "meta": {
    "version": "1.0",
    "correlationId": "550e8400-e29b-41d4-a716-446655440000"
  },
  "error": null
}
```

**400 - Error de validación:**
```json
{
  "data": null,
  "meta": { "version": "1.0", "correlationId": "uuid" },
  "error": {
    "errorCode": "VALIDATION_ERROR",
    "message": "price must be greater than 0",
    "correlationId": "uuid",
    "timestamp": "2024-01-15T10:30:00Z"
  }
}
```

**409 - Conflicto:**
```json
{
  "data": null,
  "meta": { "version": "1.0", "correlationId": "uuid" },
  "error": {
    "errorCode": "CONFLICT",
    "message": "Product with name 'Producto Nuevo' already exists",
    "correlationId": "uuid",
    "timestamp": "2024-01-15T10:30:00Z"
  }
}
```

---

## 5. Catálogo de Códigos de Error Estándar

| Código | HTTP | Descripción | Acción Recomendada |
|--------|------|-------------|-------------------|
| `VALIDATION_ERROR` | 400 | Datos de entrada inválidos | Verificar campos requeridos y formatos |
| `AUTHENTICATION_FAILED` | 401 | Credenciales incorrectas | Verificar usuario/contraseña |
| `TOKEN_INVALID` | 401 | Token malformado | Obtener nuevo token |
| `TOKEN_EXPIRED` | 401 | Token expirado | Refrescar token o re-autenticar |
| `FORBIDDEN` | 403 | Sin permisos | Verificar roles del usuario |
| `NOT_FOUND` | 404 | Recurso no existe | Verificar ID del recurso |
| `CONFLICT` | 409 | Conflicto con estado actual | Verificar unicidad o estado |
| `INTERNAL_ERROR` | 500 | Error del servidor | Reintentar o contactar soporte |

---

## 6. Plantilla de cURL

```bash
# GET - Listar
curl -X GET "http://localhost:8080/api/v1/{dominio}?page=0&size=10" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(uuidgen)"

# GET - Obtener por ID
curl -X GET "http://localhost:8080/api/v1/{dominio}/{id}" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(uuidgen)"

# POST - Crear
curl -X POST "http://localhost:8080/api/v1/{dominio}" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(uuidgen)" \
  -d '{
    "campo1": "valor1",
    "campo2": "valor2"
  }'

# PUT - Actualizar
curl -X PUT "http://localhost:8080/api/v1/{dominio}/{id}" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(uuidgen)" \
  -d '{
    "campo1": "nuevo_valor"
  }'

# DELETE - Eliminar
curl -X DELETE "http://localhost:8080/api/v1/{dominio}/{id}" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(uuidgen)"
```

---

## 7. Checklist de Documentación

Para cada endpoint verificar:

- [ ] Descripción clara del propósito
- [ ] Todos los headers documentados
- [ ] Path parameters explicados
- [ ] Query parameters con defaults
- [ ] Body con tipos y validaciones
- [ ] Todas las respuestas posibles (éxito y error)
- [ ] Ejemplos JSON realistas
- [ ] Código de error apropiado para cada caso
- [ ] Ejemplo de cURL funcional

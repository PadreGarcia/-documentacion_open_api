#!/bin/bash
# ============================================================
# PLANTILLA cURL - Microservicios REST
# ============================================================
# Instrucciones:
# 1. Reemplazar {dominio} con el nombre del recurso (ej: products, users)
# 2. Reemplazar {BASE_URL} con la URL del servicio
# 3. Ajustar payloads según el schema del servicio
# ============================================================

BASE_URL="http://localhost:8080"
DOMAIN="{dominio}"  # Reemplazar con: products, users, orders, etc.

# Función para generar correlation ID
correlation_id() {
    uuidgen 2>/dev/null || cat /proc/sys/kernel/random/uuid 2>/dev/null || echo "test-$(date +%s)"
}

# ============================================================
# OPERACIONES CRUD ESTÁNDAR
# ============================================================

# ------------------------------------------------------------
# GET - Listar recursos (paginado)
# ------------------------------------------------------------
echo "=== GET /${DOMAIN} (Lista paginada) ==="
curl -X GET "${BASE_URL}/api/v1/${DOMAIN}?page=0&size=10" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(correlation_id)"

echo -e "\n"

# ------------------------------------------------------------
# GET - Obtener recurso por ID
# ------------------------------------------------------------
echo "=== GET /${DOMAIN}/{id} ==="
curl -X GET "${BASE_URL}/api/v1/${DOMAIN}/123" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(correlation_id)"

echo -e "\n"

# ------------------------------------------------------------
# POST - Crear recurso
# ------------------------------------------------------------
echo "=== POST /${DOMAIN} (Crear) ==="
curl -X POST "${BASE_URL}/api/v1/${DOMAIN}" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(correlation_id)" \
  -d '{
    "name": "Nuevo Recurso",
    "description": "Descripción del recurso"
  }'

echo -e "\n"

# ------------------------------------------------------------
# PUT - Actualizar recurso
# ------------------------------------------------------------
echo "=== PUT /${DOMAIN}/{id} (Actualizar) ==="
curl -X PUT "${BASE_URL}/api/v1/${DOMAIN}/123" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(correlation_id)" \
  -d '{
    "name": "Recurso Actualizado",
    "description": "Nueva descripción"
  }'

echo -e "\n"

# ------------------------------------------------------------
# DELETE - Eliminar recurso
# ------------------------------------------------------------
echo "=== DELETE /${DOMAIN}/{id} ==="
curl -X DELETE "${BASE_URL}/api/v1/${DOMAIN}/123" \
  -H "Authorization: Bearer {token}" \
  -H "X-Correlation-Id: $(correlation_id)"

echo -e "\n"

# ============================================================
# EJEMPLOS DE RESPUESTAS ESPERADAS
# ============================================================

# --- Respuesta exitosa (200/201) ---
# {
#   "data": {
#     "id": "123",
#     "name": "Recurso",
#     "createdAt": "2024-01-15T10:30:00Z"
#   },
#   "meta": {
#     "version": "1.0",
#     "correlationId": "550e8400-e29b-41d4-a716-446655440000"
#   },
#   "error": null
# }

# --- Error de validación (400) ---
# {
#   "data": null,
#   "meta": { "version": "1.0", "correlationId": "..." },
#   "error": {
#     "errorCode": "VALIDATION_ERROR",
#     "message": "El campo 'name' es requerido",
#     "correlationId": "...",
#     "timestamp": "2024-01-15T10:30:00Z"
#   }
# }

# --- No autorizado (401) ---
# {
#   "data": null,
#   "meta": { "version": "1.0", "correlationId": "..." },
#   "error": {
#     "errorCode": "TOKEN_INVALID",
#     "message": "Token inválido o expirado",
#     "correlationId": "...",
#     "timestamp": "2024-01-15T10:30:00Z"
#   }
# }

# --- No encontrado (404) ---
# {
#   "data": null,
#   "meta": { "version": "1.0", "correlationId": "..." },
#   "error": {
#     "errorCode": "NOT_FOUND",
#     "message": "Recurso no encontrado",
#     "correlationId": "...",
#     "timestamp": "2024-01-15T10:30:00Z"
#   }
# }

# ============================================================
# AUTENTICACIÓN (si el servicio incluye auth)
# ============================================================

# --- Login ---
# curl -X POST "${BASE_URL}/api/v1/auth/login" \
#   -H "Content-Type: application/json" \
#   -d '{"username": "admin", "password": "secret"}'

# --- Refresh Token ---
# curl -X POST "${BASE_URL}/api/v1/auth/refresh" \
#   -H "Content-Type: application/json" \
#   -d '{"refreshToken": "..."}'

# --- Capturar token con jq ---
# TOKEN=$(curl -s -X POST "${BASE_URL}/api/v1/auth/login" \
#   -H "Content-Type: application/json" \
#   -d '{"username": "admin", "password": "secret"}' | jq -r '.data.accessToken')

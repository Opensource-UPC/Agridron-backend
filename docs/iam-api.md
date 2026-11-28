# Identity & Access Management — API REST

Contrato HTTP del bounded context **Identity & Access Management**. Las reglas generales están en
[`backend-conventions.md`](backend-conventions.md). La estructura del contexto sigue el IAM de
referencia de learning-center, adaptado a los roles de AgriDron.

## Convenciones generales

| Elemento | Decisión |
|---|---|
| Base | `/api/v1` |
| Recursos | `users` y `authentication` |
| Formato | JSON (`application/json`) |
| Autenticación | JWT en el header `Authorization: Bearer <token>` |
| Roles | `ROLE_FARMER` (agricultor) y `ROLE_OPERATOR` (operador técnico) |

## Rutas públicas

Todas las rutas del backend exigen un token válido, salvo estas:

| Método | Ruta |
|---|---|
| `POST` | `/api/v1/users` |
| `POST` | `/api/v1/authentication/sign-in` |
| `GET` | `/api/v1/status` y `/actuator/health/**` |
| `*` | Swagger (`/swagger-ui/**`, `/v3/api-docs/**`) |

Sin token o con un token inválido o vencido, el backend responde `401 Unauthorized`.

## Endpoints

### Registrar usuario (TU-024, AU-001, AU-002, AU-006)

`POST /api/v1/users`

```json
{
  "username": "juan.perez",
  "email": "juan.perez@agridron.pe",
  "password": "SecurePass123!",
  "roles": ["ROLE_FARMER"]
}
```

| Respuesta | Caso |
|---|---|
| `201 Created` | Usuario creado. Devuelve `id`, `username`, `email` y `roles`, nunca la contraseña |
| `400 Bad Request` | Falta un dato, el email no es válido, la contraseña tiene menos de 8 caracteres o no se envió un rol válido |
| `409 Conflict` | El username o el email ya están registrados (`USER_CONFLICT`) |

### Iniciar sesión (TU-026, AU-003)

`POST /api/v1/authentication/sign-in`

```json
{
  "username": "juan.perez",
  "password": "SecurePass123!"
}
```

| Respuesta | Caso |
|---|---|
| `200 OK` | Devuelve `id`, `username`, `roles` y `token` |
| `401 Unauthorized` | Usuario o contraseña incorrectos (`INVALID_CREDENTIALS`) |

### Consultar usuarios

| Método | Ruta | Respuesta |
|---|---|---|
| `GET` | `/api/v1/users` | `200 OK` con la lista de usuarios |
| `GET` | `/api/v1/users/{userId}` | `200 OK` con el usuario o `404 Not Found` |

## Persistencia

La migración `V101__create_iam_tables.sql` crea las tablas `role`, `user_account` y `user_role`.
Las filas de `role` las crea el seeder del contexto al iniciar la aplicación.

## Configuración

| Propiedad | Variable de entorno | Uso |
|---|---|---|
| `authorization.jwt.secret` | `JWT_SECRET` | Clave para firmar los tokens. En producción es obligatoria y debe tener al menos 32 caracteres |
| `authorization.jwt.expiration.days` | `JWT_EXPIRATION_DAYS` | Días de validez del token (por defecto 7) |
| `cors.allowed-origins` | `CORS_ALLOWED_ORIGINS` | Orígenes permitidos, debe incluir la URL del frontend |

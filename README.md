# Challenge Técnico — User Service + Policy Service

Este repositorio implementa **dos servicios** (estilo **SOA / microservicios simples**):

- **user-service**: gestiona usuarios por **DNI** (`documentNumber`).
- **policy-service**: gestiona pólizas y **valida el estado del usuario** consultando el `user-service` por HTTP antes de crear una póliza.

> Principio SOA aplicado: `policy-service` **NO** accede a la base de datos de `user-service`.  
> La validación del usuario se hace por **API** (`GET /users/{dni}/status`).

---

## Stack
- Java 17+
- Spring Boot (WebFlux)
- Maven
- H2 (vía R2DBC)
- Pruebas: JUnit 5, Mockito, Reactor Test (StepVerifier), WebTestClient

---

## Base de datos (H2 = “cache / temporal”)
Este proyecto usa **H2** como base de datos liviana para desarrollo y challenge técnico.

- En modo típico **memoria**: los datos existen **solo mientras el servicio está encendido**.
- Si apagas el servicio, la data se pierde (comportamiento tipo “cache” / temporal).
- Esto permite levantar el sistema rápido sin instalar PostgreSQL/MySQL, etc.

---

## Estructura del proyecto
- `user-service/`
- `policy-service/`

---

## Tipos de póliza (PolicyType)
El `policy-service` maneja un enum `PolicyType` con tipos representativos de seguros:

- `FAMILY`  → Seguro familiar
- `LIFE`    → Seguro de vida
- `HEALTH`  → Seguro de salud / enfermedad

> La solicitud de creación de póliza requiere `policyType` en estos valores.

---

## Reglas de negocio (resumen)
### user-service
- El DNI debe tener **8 dígitos numéricos**.
- El nombre no debe estar vacío y debe contener **solo letras** (según tu validación actual).
- Por defecto, un usuario nuevo se crea con status `ACTIVE`.

### policy-service
- Para crear una póliza:
    1) Se valida el formato del DNI (8 dígitos).
    2) Se consulta `user-service` por `GET /users/{dni}/status`.
    3) Si el usuario **no existe** → error.
    4) Si el usuario existe pero **NO está ACTIVE** → error.
    5) Si el usuario está `ACTIVE` → se crea póliza con:
        - `status = ACTIVE`
        - `policyNumber` autogenerado con prefijo `POL-{dni}-{random}`



---

# 🚀 API Documentation

## 👤 User Service (`:8081`)
Servicio encargado de la gestión de perfiles de usuario y validación de identidad.

### Endpoints

#### `POST /users`
Registra un nuevo usuario en la plataforma.
* **Request Body**
    ```json
    {
      "documentNumber": "12345678", 
      "fullName": "John Doe"       
    }
    ```
* **Success Response (201 Created)**
    ```json
    {
      "id": 1,
      "documentNumber": "12345678",
      "fullName": "John Doe",
      "status": "ACTIVE"
    }
    ```

#### `GET /users/{dni}`
Obtiene el perfil detallado del usuario mediante su número de documento.
* **Path Variable:** `dni` (String)
* **Success Response (200 OK)**
    ```json
    {
      "id": 1,
      "documentNumber": "12345678",
      "fullName": "John Doe",
      "status": "ACTIVE"
    }
    ```

#### `GET /users/{dni}/status`
Consulta ligera para verificar exclusivamente el estado operativo de un usuario.
* **Path Variable:** `dni` (String)
* **Success Response (200 OK)**
    ```json
    {
      "documentNumber": "12345678",
      "status": "ACTIVE" 
    }
    ```

---

## 📄 Policy Service (`:8082`)
Servicio responsable del ciclo de vida de las pólizas de seguros.

### Endpoints

#### `POST /policies`
Emisión de una nueva póliza asociada a un cliente, el policyType es un enum con los siguientes valores FAMILY, HEALTH, LIFE.
* **Request Body**
    ```json
    {
      "documentNumber": "01234567",
      "policyType": "FAMILY" // 
    }
    ```
* **Success Response (201 Created)**
    ```json
    {
      "id": 2,
      "policyNumber": "POL-01234567-87BB69C2",
      "documentNumber": "01234567",
      "policyType": "FAMILY",
      "status": "ACTIVE"
    }
    ```

#### `GET /policies/{dni}`
Recupera el listado histórico de pólizas vinculadas a un DNI.
* **Path Variable:** `dni` (String)
* **Success Response (200 OK)** - *Retorna un Array*
    ```json
    [
      {
        "id": 2,
        "policyNumber": "POL-01234567-87BB69C2",
        "documentNumber": "01234567",
        "policyType": "FAMILY",
        "status": "ACTIVE"
      }
    ]
    ```

#### `GET /policies/number/{policyNumber}`
Busca los detalles específicos de una póliza utilizando su identificador único de contrato.
* **Path Variable:** `policyNumber` (String - Ejem: `POL-XXXXX`)
* **Success Response (200 OK)**
    ```json
    {
      "id": 1,
      "policyNumber": "POL-01234567-9BE28FEA",
      "documentNumber": "01234567",
      "policyType": "HEALTH",
      "status": "ACTIVE"
    }
    ```

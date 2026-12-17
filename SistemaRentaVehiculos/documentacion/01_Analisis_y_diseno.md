# Documento técnico: análisis, modelado y diseño previo al código

**Proyecto:** Sistema de Renta de Vehículos · Academia AXITY  
**Estudiante:** Erick Garibaldi

## 1. Descripción y alcance

Una empresa necesita sustituir el seguimiento manual de clientes, flotilla y renta por un sistema interno que registre la disponibilidad, entrega y devolución. El empleado realiza la captura desde un navegador y obtiene reportes operativos. Solo existe el rol EMPLOYEE; no hay portal público para clientes, pasarelas de pago, facturación, reservaciones futuras, multas ni administración de roles.

### Requerimientos funcionales

| ID | Requerimiento | Criterio de aceptación |
|---|---|---|
| RF01 | Autenticar empleado | Credencial válida emite JWT; inválida devuelve 401 |
| RF02 | Administrar clientes | Alta, listado, modificación y eliminación si no hay renta relacionada |
| RF03 | Administrar flotilla | Placa única, marca, modelo, año, categoría, tarifa, condición y estado |
| RF04 | Consultar disponibilidad | Diferenciar disponible, rentado y mantenimiento |
| RF05 | Crear renta | Cliente existente, vehículo disponible y periodo válido; calcular importe |
| RF06 | Registrar devolución | Cerrar renta activa y marcar vehículo disponible o en mantenimiento |
| RF07 | Reportes | Contar rentas, activas, devueltas y disponibilidad; mostrar importe contratado |
| RF08 | Proteger operaciones | Solo JWT válido con rol EMPLOYEE puede consultar o modificar datos |

### Requisitos no funcionales

| ID | Requisito | Diseño |
|---|---|---|
| RN01 | Ejecución local | PostgreSQL en Docker, backend y frontend fuera de Docker |
| RN02 | Integridad | PK, FK, restricciones CHECK, unicidad y transacciones |
| RN03 | Seguridad | BCrypt, JWT HS256, duración de 60 min, loopback, sin contraseñas en respuestas |
| RN04 | Mantenibilidad | Capas, DTOs, separación de responsabilidades, funciones pequeñas y pruebas |
| RN05 | Usabilidad | Menú por operaciones y validaciones con mensajes claros |
| RN06 | Trazabilidad | Empleado de renta y empleado de devolución referenciados |
| RN07 | Reproducibilidad | DDL, DML, Compose, Maven, lockfile npm, README, Git |

## 2. Casos de uso

```mermaid
flowchart LR
    E[Empleado EMPLOYEE]
    E --> A[Iniciar sesión]
    A --> B[Gestionar clientes]
    A --> C[Gestionar vehículos]
    A --> D[Consultar disponibilidad]
    A --> F[Registrar renta]
    A --> G[Registrar devolución]
    A --> H[Consultar reportes]
    F --> D
    G --> I[Actualizar estado y condición]
```

Actor único: empleado. Precondición general: iniciar sesión. Excepción: token expirado, rechazar operación e iniciar sesión de nuevo.

## 3. Modelo entidad-relación

```mermaid
erDiagram
    CATEGORIA ||--o{ VEHICULO : clasifica
    CLIENTE ||--o{ RENTA : realiza
    VEHICULO ||--o{ RENTA : asignado
    EMPLEADO ||--o{ RENTA : registra
    EMPLEADO o|--o{ RENTA : recibe_devolucion
    CATEGORIA {
        bigint id PK
        varchar nombre UK
    }
    CLIENTE {
        bigint id PK
        varchar nombre
        varchar direccion
        date fecha_nacimiento
        varchar telefono
    }
    EMPLEADO {
        bigint id PK
        varchar numero UK
        varchar nombre
        date fecha_nacimiento
        varchar telefono
        varchar password_hash
        varchar rol
    }
    VEHICULO {
        bigint id PK
        varchar placa UK
        varchar marca
        varchar modelo
        integer anio
        bigint categoria_id FK
        numeric tarifa
        varchar estado
        varchar condicion
    }
    RENTA {
        bigint id PK
        bigint cliente_id FK
        bigint vehiculo_id FK
        bigint empleado_id FK
        date inicio
        date fin
        numeric tarifa
        numeric total
        varchar estado
        varchar condicion_inicial
        date fecha_devolucion
        varchar condicion_final
        varchar estado_devolucion
        bigint empleado_devolucion_id FK
    }
```

**Diccionario de datos resumido**

- Categoría: tipos de vehículos; nombre único.
- Cliente: nombre, dirección, fecha de nacimiento anterior a hoy, teléfono.
- Empleado: número único, nombre, fecha de nacimiento, teléfono, BCrypt y rol EMPLOYEE.
- Vehículo: placa única, marca, modelo, año 1900–2100, categoría, tarifa diaria MXN positiva, condición y disponibilidad.
- Renta: referencias de cliente, vehículo y empleado; fechas, tarifa histórica y total; condición inicial y final; datos de devolución opcionales hasta concluir.

Normalización: las entidades se separan para que categorías, clientes y empleados no se dupliquen. La tarifa histórica en renta se conserva intencionalmente para no alterar contratos pasados al editar el vehículo. La aplicación no calcula cobros reales. El DDL y el índice único parcial conservan la integridad.

## 4. Estados y transiciones

```mermaid
stateDiagram-v2
    [*] --> DISPONIBLE
    DISPONIBLE --> RENTADO : Registrar renta
    RENTADO --> DISPONIBLE : Devolver sin fallas
    RENTADO --> MANTENIMIENTO : Devolver con falla
    DISPONIBLE --> MANTENIMIENTO : Reportar falla
    MANTENIMIENTO --> DISPONIBLE : Registrar reparación
```

Renta: ACTIVA al crearla; DEVUELTA una única vez. No hay flujo de cancelaciones, reservas ni pago. El estado RENTADO no se puede asignar por edición manual.

## 5. Arquitectura y patrones

```mermaid
flowchart LR
    UI[Angular 22 - componentes y formularios] --> S[ApiService - HttpClient]
    S --> |JSON y JWT /api| A[Controlador REST]
    A --> B[AuthService JWT y BCrypt]
    A --> C[RentasService]
    B --> D[RentasRepository]
    C --> D
    A --> D
    D --> |JDBC parametrizado| DB[(PostgreSQL 17)]
    E[ErrorHandler] -. Respuestas de error .-> A
```

MVC adaptado a REST y separación por capas (controlador/API, servicio, repositorio, modelos, configuración de seguridad), inyección de dependencias y DTOs. Las consultas simples no necesitan una capa de servicio adicional; las operaciones transaccionales de negocio sí pasan por RentasService. JdbcTemplate se elige para mostrar sentencias SQL explícitas manteniendo parametrización. No se usa ORM ni una API pública.

```mermaid
classDiagram
    class ApiController
    class AuthService
    class RentasService {
      +crearRenta(input, numero)
      +devolver(id, input, numero)
      +calcularTotal(tarifa, inicio, fin)
    }
    class RentasRepository
    class Cliente
    class Vehiculo
    class Renta
    class Empleado
    class Categoria
    ApiController --> RentasService
    ApiController --> AuthService
    ApiController --> RentasRepository
    RentasService --> RentasRepository
    AuthService --> RentasRepository
    RentasRepository ..> Cliente
    RentasRepository ..> Vehiculo
    RentasRepository ..> Renta
    RentasRepository ..> Empleado
    Vehiculo --> Categoria
    Renta --> Cliente
    Renta --> Vehiculo
    Renta --> Empleado
```

## 6. Algoritmos / pseudocódigo

### Autenticación

1. Buscar empleado por número normalizado.
2. Comparar contraseña contra hash BCrypt.
3. Si no coincide, responder 401 sin revelar información de la cuenta.
4. Emitir JWT HS256 con sub = número, scope = EMPLOYEE, emisor y expiración.
5. Validar firma, emisor, expiración y rol en cada endpoint protegido.

### Registrar renta

```text
INICIAR TRANSACCIÓN
  validar fecha inicial = hoy, fin >= inicio y duración <= 365 días
  identificar empleado por token
  bloquear cliente y verificar existencia
  bloquear vehículo y verificar estado DISPONIBLE
  días = fin - inicio + 1
  total = tarifa diaria * días
  insertar renta ACTIVA y copiar tarifa y condición
  actualizar vehículo a RENTADO
CONFIRMAR
si algo falla: ROLLBACK
```

Ejemplo: 17 a 19 de diciembre inclusive, $650 por día: 3 × 650 = $1,950. El índice único de rentas activas impide doble asignación incluso ante intentos concurrentes.

### Devolución

```text
INICIAR TRANSACCIÓN
  verificar que estado final sea DISPONIBLE o MANTENIMIENTO
  identificar empleado por JWT
  bloquear renta y comprobar ACTIVA
  bloquear vehículo rentado
  guardar fecha, condición, estado final y empleado de devolución
  cambiar renta a DEVUELTA
  actualizar estado y condición del vehículo
CONFIRMAR
```

### Reportes

Contar por estado de renta y de vehículo, sumar importes pactados de todas las operaciones y de las operaciones devueltas. El reporte no representa entradas de efectivo, pues no hay pagos registrados.

## 7. Restricciones y decisiones justificadas

- El sistema opera presencialmente; se inicia la renta el día actual y no se hacen reservas.
- Precio pactado inclusivo; no modificamos tarifas de operaciones históricas. No hay cargos extra ni devolución de dinero.
- Se rechaza borrar registros con relaciones para conservar historial.
- El puerto 5433 separa la base de demostración de otros entornos locales; se adapta el Compose del curso a un volumen dedicado y conexión local.
- Categorías y empleados se precargan por SQL; administración de parámetros avanzada se excluye.
- Los campos de login, cliente, vehículo y renta se validan con Bean Validation más reglas de negocio. Angular facilita la captura pero el backend tiene la autoridad.
- Los datos de ejemplo no corresponden a personas reales.

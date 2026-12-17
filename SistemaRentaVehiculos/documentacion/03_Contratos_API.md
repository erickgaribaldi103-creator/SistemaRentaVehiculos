# Contratos de la API REST

Base local: http://127.0.0.1:8080/api  
Content-Type: application/json; rutas protegidas requieren Authorization: Bearer TOKEN

| Método | Ruta | Uso | Éxito |
|---|---|---|---|
| POST | /auth/login | Credenciales | 200 |
| GET | /auth/me | Perfil de empleado | 200 |
| GET | /clientes | Listar | 200 |
| POST | /clientes | Crear | 201 |
| PUT | /clientes/{id} | Editar | 200 |
| DELETE | /clientes/{id} | Borrar sin historial | 204 |
| GET | /categorias | Listar categorías | 200 |
| GET | /vehiculos | Consultar flotilla | 200 |
| POST | /vehiculos | Crear | 201 |
| PUT | /vehiculos/{id} | Editar si no rentado | 200 |
| DELETE | /vehiculos/{id} | Borrar sin historial | 204 |
| GET | /rentas?estado=ACTIVA | Consultar todas o filtrar por ACTIVA/DEVUELTA | 200 |
| POST | /rentas | Crear renta activa | 201 |
| POST | /rentas/{id}/devolucion | Registrar devolución | 200 |
| GET | /reportes | Contadores e importes | 200 |

Códigos de error: 400 por validaciones; 401 por autenticación; 403 por permisos; 404 por entidad ausente; 409 por una regla de disponibilidad o integridad. La mayoría de errores de negocio contienen `mensaje` y opcionalmente `detalle`. Los errores de seguridad pueden tener cuerpo vacío. Todas las tarifas están en pesos MXN; las fechas usan ISO YYYY-MM-DD.

## Ejemplos

Login:
```json
{"numero":"EMP001","password":"AxityDemo2026!"}
```

Cliente nuevo:
```json
{"nombre":"Cliente de prueba","direccion":"Dirección ficticia 300","fechaNacimiento":"1997-05-14","telefono":"5550100109"}
```

Vehículo nuevo:
```json
{"placa":"PRUEBA-001","marca":"Toyota","modelo":"Yaris","anio":2024,"categoriaId":1,"tarifa":650.00,"estado":"DISPONIBLE","condicion":"Sin daños visibles"}
```

Renta (sustituir IDs y fechas reales; inicio debe ser hoy en Ciudad de México):
```json
{"clienteId":1,"vehiculoId":1,"inicio":"2026-12-17","fin":"2026-12-19"}
```

Devolución con falla:
```json
{"estadoVehiculo":"MANTENIMIENTO","condicionFinal":"Falla reportada en frenos"}
```

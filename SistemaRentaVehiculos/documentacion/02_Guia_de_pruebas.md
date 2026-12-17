# Guía de ejecución y aceptación

Sigue los tres pasos del README (BD, backend, frontend). Comprueba que el portal carga desde http://127.0.0.1:4200.

| ID | Acción | Resultado esperado |
|---|---|---|
| P01 | Ingresar con EMP001 y contraseña incorrecta | Mostrar error; no ingresar |
| P02 | Ingresar con EMP001 y AxityDemo2026! | Mostrar resumen con vehículos disponibles |
| P03 | Crear cliente de prueba y editar teléfono | Confirmar registro y edición |
| P04 | Alta vehículo con placa diferente y tarifa positiva | Vehículo visible y disponible |
| P05 | Intentar repetir una placa | Rechazar conflicto 409 |
| P06 | Renta de hoy a hoy con cliente y vehículo disponible | Renta ACTIVA, cargo de un día y vehículo RENTADO |
| P07 | Intentar segunda renta del mismo vehículo (API) | 409, sin duplicar renta |
| P08 | Devolver con condición «Correcta» y disponible | Renta DEVUELTA y vehículo DISPONIBLE |
| P09 | Intentar devolver la misma renta otra vez (API) | 409 |
| P10 | Nueva renta y devolver con falla mecánica | Vehículo MANTENIMIENTO, no seleccionable para rentar |
| P11 | En reporte comprobar totales | Conteos correspondientes a los estados reales |
| P12 | Cerrar sesión e intentar consultar API sin token | 401 |
| P13 | Eliminar cliente asociado a una renta | 409, historial intacto |
| P14 | Intentar fecha final anterior a la inicial (API) | 400 |
| P15 | Editar vehículo MANTENIMIENTO a DISPONIBLE tras reparación | Disponible para rentar |

## Pruebas automatizadas

Desde backend ejecuta `mvn test` para validar las reglas, incluidos cálculos, mantenimiento y devolución doble. Desde frontend `npm test` para probar los periodos y la autenticación HTTP simulada. Ejecuta `npm run build` para comprobar plantillas y compilación.

Para la prueba REST extremo a extremo sobre una BD de demostración:
```cmd
python documentacion/prueba_api.py
```
Este script crea cliente y vehículo de prueba, comprueba seguridad, crea y devuelve dos rentas y verifica 409. Los datos se dejan como historial; no ejecutar en bases reales. Se pueden repetir pruebas con placas nuevas generadas automáticamente.

## Comprobación SQL

Desde la raíz:
```cmd
docker compose exec postgres psql -U postgres -d rentas -c "SELECT * FROM categoria;"
docker compose exec postgres psql -U postgres -d rentas -c "SELECT placa,estado,condicion FROM vehiculo;"
docker compose exec postgres psql -U postgres -d rentas -c "SELECT id,estado,inicio,fin,total FROM renta;"
```

No consultar ni publicar hashes de contraseñas de empleados. El rol EMPLOYEE se verifica desde el endpoint de perfil.

## Solución de problemas

- Si puerto 5433 ocupado: selecciona otro DB_PORT en Compose y en la terminal backend.
- Si faltan tablas: verifica que se haya inicializado el volumen dedicado y que los SQL estén montados. Los scripts de inicialización solo se ejecutan en un volumen vacío. No borres datos sin respaldo.
- Si el backend no inicia: confirma JDK 21 en `mvn -version`, datos de conexión y healthcheck PostgreSQL.
- Si la aplicación muestra error de conexión: confirma que Spring Boot escucha en 8080 y que Angular se inició con `npm start` (proxy configurado).
- Si el token expira o backend se reinició: inicia sesión nuevamente.
- Si Maven o npm no descargan dependencias: revisa internet, certificados y espacio. No desactives comprobaciones TLS.
- Si C: está lleno: utiliza las cachés locales en D: descritas en README y comprueba la ubicación de datos de Docker antes de descargar imágenes.

**Estado de verificación:** consulta la matriz de entrega; indica las pruebas realmente ejecutadas y las pendientes.

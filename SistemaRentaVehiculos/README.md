# Sistema de Renta de Vehículos — Academia AXITY

**Estudiante:** Erick Garibaldi  
**Evaluación final:** Academia Integral de Desarrollo de Software Java y Python

Aplicación web local que permite a un empleado autenticado administrar clientes, vehículos, rentas, devoluciones y reportes de operación. Este proyecto es independiente del repositorio de las prácticas de Python.

## Herramientas y versiones

| Componente | Versión |
|---|---|
| Base de datos | PostgreSQL 17 (Docker Compose) |
| Java | JDK 21 |
| Maven | 3.6.3 o superior; se recomienda 3.9.x |
| Spring Boot | 4.2.0 |
| Frontend | Angular 22.3.x |
| Node.js | 24 LTS, versión 24.15.0 o posterior dentro de 24.x |
| Pruebas | JUnit, Mockito, Angular TestBed y Vitest |
| Control de versiones | Git, repositorio público de entrega |

No es necesario instalar el CLI global de Angular: se utiliza el instalado por npm en el proyecto. Fuentes de compatibilidad: https://angular.dev/reference/versions y https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/ .

## Estructura

```text
SistemaRentaVehiculos/
  database/01_ddl.sql
  database/02_dml.sql
  backend/                  Java + Spring Boot + Maven
  frontend/                 Angular + TypeScript
  documentacion/            Análisis, diagramas y pruebas
  compose.yaml              Únicamente PostgreSQL
  .github/workflows/ci.yml  Integración continua
  README.md
```

## Instalación y ejecución en Windows

Extrae el ZIP en D:, por ejemplo, en `D:\Users\Erick\Desktop\Escuela\Axity\EvaluacionFinal`. Abre CMD en la carpeta interna `SistemaRentaVehiculos`. Verifica con `dir` que aparecen backend, frontend y compose.yaml.

**Antes de instalar o descargar herramientas:** revisa el espacio de C: y D:. Docker Desktop puede utilizar C: para sus datos aunque el proyecto esté en D:. Configura la ubicación de su disco virtual desde Docker Desktop antes de descargar imágenes si C: está saturado. No borres otros volúmenes del equipo. Los comandos que siguen no instalan Docker, Java ni Node en Windows: deben existir previamente.

```cmd
java -version
mvn -version
node -v
npm -v
docker --version
docker compose version
```

### 1. Base de datos PostgreSQL

Desde la raíz, abre Docker Desktop y luego:
```cmd
docker compose up -d
docker compose ps
```

El contenedor ejecuta automáticamente DDL y DML al inicializar un volumen nuevo. Los datos se conservan tras reiniciar. La conexión está restringida a loopback y usa el puerto 5433 para evitar conflictos con otros PostgreSQL que utilicen 5432.

| Parámetro local | Valor de demostración |
|---|---|
| Host | 127.0.0.1 |
| Puerto | 5433 |
| Base de datos | rentas |
| Usuario PostgreSQL | postgres |
| Contraseña PostgreSQL | axity_local_demo |

Puedes cambiar estos datos con variables DB_NAME, DB_USER, DB_PASSWORD, DB_PORT antes de crear el contenedor. Si usas .env para Compose, configura las mismas variables en la ventana CMD del backend. Un volumen existente conserva la credencial inicial. No se debe importar un DDL por segunda vez sobre tablas ya existentes. Nunca borres un volumen sin respaldo.

### 2. Backend Java

En una segunda terminal, desde la raíz:

```cmd
cd backend
mvn -Dmaven.repo.local="%CD%\.m2-cache" test
mvn -Dmaven.repo.local="%CD%\.m2-cache" spring-boot:run
```

Así puedes guardar la caché de dependencias dentro de D: (se ignora en Git). Espera el mensaje de arranque de Spring Boot. El servidor escucha en http://127.0.0.1:8080. Deja la terminal abierta.

### 3. Frontend Angular

En una tercera terminal, desde la raíz:

```cmd
cd frontend
npm ci --cache "%CD%\.npm-cache"
npm start
```

Abre **http://127.0.0.1:4200**. El proxy de Angular envía /api al backend. No es necesario desplegar en internet. Usa Ctrl+C para detener backend/frontend y `docker compose down` desde la raíz para detener la BD sin eliminar los datos.

### Credenciales del empleado de demostración

- Número: `EMP001`
- Contraseña: `AxityDemo2026!`
- Rol: `EMPLOYEE`

Todos los datos son ficticios. La contraseña de empleado está almacenada como hash BCrypt. En esta aplicación académica solo hay usuarios precargados; no se administran roles ni cuentas desde una pantalla. No utilices las credenciales de ejemplo en un entorno real. El token JWT se firma con HS256 y dura 60 minutos. Si no configuras AXITY_JWT_SECRET (Base64 de al menos 32 bytes), se genera una clave aleatoria al arrancar, por lo que los tokens anteriores se invalidan al reiniciar. No publiques claves privadas ni .env. El backend y frontend se deben mantener en loopback durante la evaluación. El token se guarda en sessionStorage del navegador; no se usa una cookie de sesión.

## Funcionalidad y reglas de negocio

- Inicio de sesión con número de empleado, JWT y rol EMPLOYEE.
- Alta, consulta, edición y eliminación de clientes; no se elimina un registro con historial de rentas.
- Gestión de vehículos con placa única, categoría, tarifa positiva y condición.
- Estados: DISPONIBLE, RENTADO, MANTENIMIENTO; RENTADO solo se asigna por una renta activa.
- Renta inicia en la fecha actual (zona Ciudad de México); no incluye reservaciones futuras.
- Periodo de renta de hasta 365 días; días inclusivos. Total = tarifa diaria histórica × días pactados.
- Devolución cambia la renta a DEVUELTA y actualiza la condición y estado del vehículo (DISPONIBLE o MANTENIMIENTO).
- Una devolución anticipada no recalcula el precio pactado; no hay penalizaciones, cobros ni facturación en esta versión.
- Los reportes muestran rentas realizadas/activas/devueltas, disponibilidad e importes contratados, no ingresos cobrados.
- Bloqueos de base de datos, transacciones y un índice único parcial impiden dos rentas activas para un mismo vehículo.

## Patrones y arquitectura

- **MVC en el backend:** controlador REST recibe DTOs; servicio contiene reglas de negocio; repositorio encapsula consultas JDBC; PostgreSQL conserva el estado.
- **Repository / acceso a datos:** RentasRepository desacopla la capa de negocio de las sentencias SQL.
- **Inyección de dependencias:** Spring y Angular suministran repositorio, servicio, Clock, HttpClient y componentes de seguridad; permite probar con mocks.
- **DTO:** records Java para entradas validadas y modelos de salida que no exponen la contraseña; interfaces TypeScript para contratos de la API.
- **SRP y manejo centralizado de errores:** AuthService gestiona identidad, RentasService transacciones, ErrorHandler transforma errores de validación y negocio.
- **Transacciones:** cambios de renta y vehículo se ejecutan juntos.
- **Componentes y servicio Angular:** la interfaz delega las llamadas HTTP al ApiService.

Diagrama, requerimientos y algoritmos: [documentacion/01_Analisis_y_diseno.md](documentacion/01_Analisis_y_diseno.md).

## Pruebas y evaluación

- [documentacion/02_Guia_de_pruebas.md](documentacion/02_Guia_de_pruebas.md): pasos reproducibles y resultados esperados.
- [documentacion/03_Contratos_API.md](documentacion/03_Contratos_API.md): endpoints, respuestas y ejemplos.
- [documentacion/04_Matriz_de_entrega.md](documentacion/04_Matriz_de_entrega.md): trazabilidad de los requisitos de la evaluación y estado de verificación.

Desde backend: `mvn test`. Desde frontend: `npm test` y `npm run build`.
Para ejecutar las pruebas de integración del sistema, primero inicia PostgreSQL y Spring Boot, luego ejecuta `python documentacion/prueba_api.py`. Requiere Python 3 y se debe ejecutar solo sobre la base de datos de demostración; crea registros de prueba que conserva como historial.

## Git

Crea un repositorio público vacío en GitHub o GitLab y sube **el contenido** de SistemaRentaVehiculos, no el ZIP ni node_modules. Revisa `git status` antes de confirmar.

```cmd
git init
git add .
git status
git commit -m "Entrega inicial sistema de renta de vehículos AXITY"
git branch -M main
git remote add origin URL_DEL_REPOSITORIO
git push -u origin main
```

El workflow CI ejecutará pruebas de backend y frontend al hacer push o pull request. No publica ni despliega datos.

**Estado de validación:** Angular compila y sus siete pruebas aprobaron. PostgreSQL 17.12 ejecutó DDL y DML y rechazó rentas activas duplicadas. La versión de Spring Boot 4.2.0 se conserva tal como pide AXITY; Maven no pudo resolver varias dependencias BOM en el entorno de verificación, por lo que la compilación del backend, sus pruebas Java y la prueba REST real deben completarse localmente. Docker y CI se suministran configurados, no ejecutados. Consulta la matriz para detalles.

**Alcance y autoría:** propuesta académica desarrollada con asistencia de ChatGPT según el enunciado de evaluación. Lee y practica cada módulo para comprenderlo y adaptarlo antes de presentarlo.

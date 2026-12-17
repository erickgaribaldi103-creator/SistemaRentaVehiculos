# Matriz de entrega y verificación

| Requisito oficial | Evidencia |
|---|---|
| DDL | database/01_ddl.sql |
| DML | database/02_dml.sql |
| PostgreSQL 17 en Docker | compose.yaml |
| Java/Maven, endpoints REST | backend/ |
| Angular, pantallas | frontend/ |
| JWT empleado | SecurityConfig, AuthService, login y ApiService |
| Reglas de negocio y validaciones | RentasService, Requests, ErrorHandler y restricciones SQL |
| Reportes | /api/reportes y pantallas Resumen/Reportes |
| Diagramas y pseudocódigo | documentacion/01_Analisis_y_diseno.md |
| Pasos para probar | README.md y documentacion/02_Guia_de_pruebas.md |
| Descripción funcional y técnica | README.md y 01_Analisis_y_diseno.md |
| Pruebas unitarias e integración | backend/src/test, frontend/src/app/*.spec.ts, documentacion/prueba_api.py |
| Git público | Preparado para subir; el estudiante debe crear su repositorio y hacer push |
| README obligatorio | README.md, versiones, configuración, ejecución y patrones de diseño |

## Verificación

| Parte | Resultado real |
|---|---|
| PostgreSQL 17.12 | DDL y DML ejecutados en una instancia temporal, categorías y vehículos verificados, y restricción única de renta activa comprobada |
| Angular 22.3.4 | Compilación correcta y 7 pruebas aprobadas (incluye navegación y API simulada) |
| Java / Spring Boot 4.2.0 | Código y 6 pruebas de servicio preparados. Maven no pudo resolver dependencias BOM en el entorno de desarrollo (HTTP 404 de repositorio); no se completó la compilación ni se ejecutaron las pruebas Java. Se conservó 4.2.0, versión recomendada por AXITY |
| Docker Compose | Configuración preparada y validada como YAML; Docker no está disponible en el entorno de verificación |
| Integración REST real | Script preparado; pendiente de iniciar Spring Boot y PostgreSQL desde Windows |
| GitHub Actions | Workflow preparado; pendiente de publicar el repositorio y ejecutar CI |

No se han ejecutado operaciones en el equipo del estudiante. La aplicación requiere la verificación local del backend y de la integración antes de considerarse finalizada. No se ha publicado un repositorio público.

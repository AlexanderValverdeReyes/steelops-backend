# SteelOps WMS — Back-End API REST

API RESTful empresarial desarrollada en **Spring Boot 3.5.16 (Java 25)** para el sistema **SteelOps WMS**, plataforma de gestión de almacenes y trazabilidad metalúrgica de acero estructural diseñada para **Echeverría Izquierdo S.A.** (Patio Principal de Acero Estructural — Lima, Perú).

---

## Contexto y Problemática Resuelta

En proyectos de ingeniería y montaje industrial, el control de perfiles y planchas estructurales importadas bajo normas **ASTM A36** y **ASTM A572 Gr. 50** exige trazabilidad estricta desde el arribo portuario hasta su despacho a obra. Este servicio centraliza y blinda cuatro reglas de negocio críticas:

1. **Control Aduanero y Alerta de Sobreestadía:** Seguimiento secuencial de embarques (`TRANSITO_MARITIMO` $\rightarrow$ `ADUANA_AGENTE` $\rightarrow$ `DESCARGA_PATIO` $\rightarrow$ `CONCLUIDO`) con alertas automáticas cuando la permanencia en puerto supera el umbral paramétrico (`dias_alerta_aduana = 3` días).
2. **Cuarentena Automática y Validación Metalúrgica (MTR / Coladas):** Al descargar un embarque en patio, se genera automáticamente un lote (`STK-XXX`) bloqueado en estado `CUARENTENA`. Solo el perfil `QA_QC` puede liberarlo (`LIBERADO`) tras registrar su Certificado MTR (% Carbono, % Manganeso y límite de fluencia en MPa) o bloquearlo mediante un Reporte de No Conformidad (`RNC`).
3. **Motor de Corte CNC con Herencia de Colada:** Evalúa matemáticamente el sobrante lineal frente al umbral dinámico `longitud_min_retazo` (`1.50 m`). Si el sobrante supera el umbral, crea un activo reutilizable (`RetazoUtil` con código derivado `RET-STKXXX-N`) heredando obligatoriamente el número de colada (*Heat Number*) del lote padre; de lo contrario, imputa su peso proporcional como merma (`SCRAP`).
4. **Despachos Atómicos a Órdenes de Trabajo:** Emisión de Vales de Salida correlativos (`VAL-2026-XXX`) bajo transacciones ACID (`@Transactional(rollbackFor = Exception.class)`) con descuento proporcional de longitud y peso, y bitácora inmutable de auditoría (`auditoria_logs`).

---

## Stack Tecnológico

* **Lenguaje y Framework:** Java 25 · Spring Boot 3.5.16
* **Seguridad:** Spring Security 6 (Política `STATELESS`), JJWT 0.12.6 (firma `HMAC-SHA256`), `BCryptPasswordEncoder` y control de acceso basado en roles (`RBAC`).
* **Persistencia y ORM:** Spring Data JPA / Hibernate · MySQL 8.x (perfil `mysql`) y H2 In-Memory con `MODE=MySQL` (perfil por defecto).
* **Validación y Documentación:** Jakarta Bean Validation (`@Valid`) · SpringDoc OpenAPI 2.8.17 (Swagger UI).
* **Pruebas Automatizadas:** JUnit 5, Mockito y Spring Security Test (`MockMvc`).

---

## Arquitectura del Proyecto

El código fuente sigue una arquitectura multicapa estricta bajo el paquete raíz `com.echeverria.steelops`:

```text
steelops-backend/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/echeverria/steelops/
    │   │   ├── config/          # CorsConfig, OpenApiConfig y DataInitializer (semilla idempotente)
    │   │   ├── controller/      # 9 controladores REST bajo /api/v1/** (23 operaciones HTTP)
    │   │   ├── dto/             # 9 Request DTOs (@Valid) y 15 Response DTOs desacoplados
    │   │   ├── exception/       # GlobalExceptionHandler (@RestControllerAdvice) y excepciones de dominio
    │   │   ├── model/           # 12 entidades JPA y 5 enumeraciones de negocio
    │   │   ├── repository/      # 12 interfaces JpaRepository con consultas agregadas JPQL (COALESCE)
    │   │   ├── security/        # SecurityConfig, JwtService, JwtAuthenticationFilter, CustomUserDetailsService
    │   │   └── service/         # 9 servicios transaccionales con lógica de negocio y auditoría
    │   └── resources/
    │       ├── application.properties        # Perfil por defecto (H2 en memoria, puerto 8080, JWT)
    │       └── application-mysql.properties  # Perfil de persistencia MySQL 8 (steelops_wms_db)
    └── test/java/com/echeverria/steelops/    # 15 pruebas automatizadas (TDD de servicios y matriz RBAC)
```

---

## Requisitos Previos e Instalación

* **JDK 25** (o compatible con el `pom.xml` configurado)
* **Maven Wrapper** incluido (`.\mvnw.cmd` en Windows / `./mvnw` en Linux/macOS)
* **MySQL Server 8.x** (opcional, requerido únicamente al activar el perfil `mysql`)

### 1. Ejecución en Modo Demostración (Base de Datos H2 en Memoria)
No requiere configurar motores externos; al arrancar, `DataInitializer` crea el esquema y siembra los datos iniciales automáticamente:

```powershell
cd steelops-backend
.\mvnw.cmd spring-boot:run
```

### 2. Ejecución en Modo Persistente (MySQL 8)
1. Asegúrate de que el servicio de MySQL esté activo en `localhost:3306` (el parámetro `createDatabaseIfNotExist=true` creará el esquema `steelops_wms_db` automáticamente si no existe).
2. Ejecuta el servidor activando el perfil `mysql`:

```powershell
cd steelops-backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

### 3. Ejecución de Pruebas Automatizadas
Para validar las 15 pruebas unitarias y de seguridad RBAC:

```powershell
.\mvnw.cmd test
```

---

## Endpoints y Documentación Interactiva

Una vez iniciado el servidor en `http://localhost:8080`, puedes explorar y probar las 23 operaciones REST en:

* **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
* **Consola H2 (solo perfil por defecto):** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:steelops_db`, usuario `sa`, sin contraseña).

| Recurso Base | Métodos | Roles Autorizados | Descripción |
| :--- | :--- | :--- | :--- |
| `/api/v1/auth/**` | `POST`, `GET` | Público (`/login`) / Autenticado (`/me`) | Emisión de JWT y consulta de perfil activo. |
| `/api/v1/dashboard/resumen` | `GET` | Todos los roles autenticados | KPIs agregados, mini-Kanban y alertas reactivas. |
| `/api/v1/importaciones/**` | `GET`, `POST`, `PATCH` | `ROLE_ADMIN`, `ROLE_LOGISTICA` | Gestión aduanera, expedientes y descarga a patio. |
| `/api/v1/qa-qc/**` | `GET`, `POST` | `ROLE_ADMIN`, `ROLE_QA_QC` | Validación de certificados MTR y emisión de RNC. |
| `/api/v1/inventario/**` | `GET` | Todos los roles autenticados | Consulta multicriterio de lotes y exportación CSV. |
| `/api/v1/cortes/**` y `/retazos/**` | `GET`, `POST`, `PATCH` | `ROLE_ADMIN`, `ROLE_ALMACEN` | Simulador de corte CNC, scrap y reasignación de retazos. |
| `/api/v1/despachos/**` | `GET`, `POST` | `ROLE_ADMIN`, `ROLE_ALMACEN` | Emisión de Vales de Salida con descuento atómico. |
| `/api/v1/reportes/**` | `GET` | `ROLE_ADMIN` | Métricas de eficiencia metalúrgica y audit log. |
| `/api/v1/configuracion` | `GET`, `PUT` | `GET` (Todos) / `PUT` (`ROLE_ADMIN`) | Parámetros operativos dinámicos del almacén. |

---

## Credenciales de Demostración

Todos los usuarios precargados comparten la contraseña `Password123!`:

| Usuario | Rol Corporativo | Responsabilidad Principal |
| :--- | :--- | :--- |
| `admin` | `ROLE_ADMIN` | Acceso integral, reportes gerenciales, auditoría y parámetros. |
| `logistica` | `ROLE_LOGISTICA` | Tráfico marítimo, aduanas, expedientes y descarga en patio. |
| `qaqc` | `ROLE_QA_QC` | Inspección metalúrgica, certificación MTR y rechazo RNC. |
| `almacen` | `ROLE_ALMACEN` | Operación de corte CNC, retazos útiles y despachos a obra. |
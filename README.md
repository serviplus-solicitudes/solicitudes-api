# TraceAbility — `solicitudes-api` REST Microservice Archetype

Este es el arquetipo de software para el microservicio de **Solicitudes (`solicitudes-api`)**, componente core de la plataforma multiservicios **TraceAbility**. Su diseño e implementación siguen estrictamente los principios de **Arquitectura Hexagonal (Puertos y Adaptadores)** y **Clean Architecture**, asegurando un total desacoplamiento de la lógica de negocio frente a componentes de hardware o infraestructura. El backend está optimizado para funcionar bajo el ecosistema de **Java 17 (Amazon Corretto)** y **Spring Boot 3.3**, garantizando la inmutabilidad en auditorías, procesamientos en segundo plano, caché de dos niveles (L1 Caffeine + L2 Redis) y validaciones stateless mediante firma asimétrica de tokens JWT bajo algoritmo **RS256**.

---

## 🛠️ Requisitos Previos (Prerequisites)

Para construir y ejecutar localmente este microservicio, asegúrese de contar con los siguientes componentes en su máquina de desarrollo:

* **Java Development Kit (JDK)**: Amazon Corretto 17.0.x o superior.
* **Apache Maven**: Versión 3.9.x o superior.
* **Docker Engine**: Versión 24.x o superior.
* **Docker Compose**: Versión 2.20.x o superior.
* **Sistema Operativo**: Compatible con entornos Unix/Linux, Windows (PowerShell/WSL2) o macOS.

---

## 🚀 Inicio Rápido (Quick Start)

Siga estos pasos sencillos para inicializar y desplegar todo el entorno tecnológico (API Backend y Redis) en menos de 2 minutos:

```bash
# 1. Acceder al directorio del proyecto
cd solicitudes-api

# 2. Copiar el archivo de variables de entorno de prueba
cp .env.example .env

# 3. Levantar la pila de contenedores localmente mediante Docker Compose
docker compose up --build -d

# 4. Verificar que todos los contenedores se encuentren activos y saludables
docker compose ps
```

Una vez levantado, los siguientes recursos estarán disponibles en su máquina local:
* **API REST solicitudes-api**: [http://localhost:8080](http://localhost:8080)
* **Documentación Interactiva Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* **Consola de Base de Datos H2 (Entorno de Dev)**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:solicitudesdb`, sa/sin contraseña).
* **Servicio de Caché L2 Redis**: `localhost:6379` (Verificación de salud: `docker exec -it traceability-redis redis-cli ping` devolviendo `PONG`).

---

## 🧪 Pruebas Unitarias y Reporte de Cobertura (Testing & Coverage)

El proyecto está parametrizado con un set riguroso de pruebas automatizadas cubriendo el **100% de los métodos y líneas de código** en las capas del **Dominio** y **Aplicación (Servicios/Facade)**.

### Ejecución de Pruebas Unitarias
Para correr la suite completa de pruebas unitarias locales (sin requerir dependencias Docker), simplemente ejecute el siguiente comando de Maven:

```bash
mvn clean test
```

### Generación y Visualización del Reporte de Cobertura (JaCoCo)
El plugin de **JaCoCo** está configurado para ejecutarse automáticamente tras el paso de pruebas unitarias. Para compilar el reporte visual en formato web HTML y verificar el cumplimiento del 100% de cobertura, ejecute:

```bash
# 1. Compilar y generar reporte jacoco
mvn clean verify

# 2. El reporte se generará en el siguiente directorio local:
#    target/site/jacoco/index.html
```
*Para abrir el reporte interactivo en su navegador, simplemente haga doble clic sobre el archivo `index.html` compilado en dicha ruta.*

---

## 📂 Estructura Detallada del Proyecto (Project Structure Blueprint)

```text
solicitudes-api/
├── pom.xml                                      # Configuración Maven (Java 17 Corretto, Spring Boot 3.3.0)
├── Dockerfile                                   # Construcción multi-stage de contenedor seguro (No-root alpine)
├── .dockerignore                                # Exclusiones de contexto Docker
├── docker-compose.yml                           # Orquestación de dependencias (Redis L2 + Backend solicitudes-api)
├── .env.example                                 # Plantilla base de configuraciones externalizadas
├── .env                                         # Archivo de variables inyectado localmente al arrancar
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── traceability/
    │   │           └── solicitudes/
    │   │               ├── SolicitudesApplication.java  # Clase principal Spring Boot
    │   │               ├── domain/                      # Capa de Dominio (Modelos puros independientes)
    │   │               │   ├── model/
    │   │               │   │   ├── Solicitud.java       # Entidad del Dominio con reglas transaccionales
    │   │               │   │   └── SolicitudState.java  # Enum de estados de ciclo de vida
    │   │               │   └── exception/
    │   │               │       └── DomainException.java # Excepción pura de negocio
    │   │               ├── application/                 # Capa de Aplicación (Casos de Uso)
    │   │               │   ├── ports/
    │   │               │   │   ├── in/                  # Puertos de Entrada (Casos de uso interfaces)
    │   │               │   │   │   ├── SolicitudUseCase.java
    │   │               │   │   │   └── ExportUseCase.java
    │   │               │   │   └── out/                 # Puertos de Salida (Contratos SPI)
    │   │               │   │       ├── SolicitudRepositoryPort.java
    │   │               │   │       ├── FileStoragePort.java
    │   │               │   │       ├── NotificationPort.java
    │   │               │   │       └── AuditPort.java
    │   │               │   ├── services/                # Implementaciones lógicas de Casos de Uso
    │   │               │   │   ├── SolicitudServiceImpl.java   # Manejador de solicitudes con Spring Cache L1/L2
    │   │               │   │   ├── ExportServiceImpl.java      # Compilación de reportes asíncronos (Strategy/Factory/Flyweight)
    │   │               │   │   ├── NotificationServiceImpl.java# Notificador por hilos delegados (@Async)
    │   │               │   │   └── AuditServiceImpl.java       # Registro inmutable de transacciones
    │   │               │   └── facade/                  # Capa de Facade (Punto de Cohesión)
    │   │               │       └── SolicitudFacade.java # Orchestrator: Solicitud + Auditoria + Notificación
    │   │               └── infrastructure/              # Capa de Infraestructura (Adaptadores de Entorno)
    │   │                   ├── web/                     # Adaptadores de Entrada (REST API Controllers)
    │   │                   │   ├── SolicitudController.java
    │   │                   │   ├── ExportController.java
    │   │                   │   ├── FileController.java   # Descarga real de ficheros generados en Mock S3
    │   │                   │   ├── dto/                 # Mapeos de payload externos DTO
    │   │                   │   │   ├── SolicitudRequestDTO.java
    │   │                   │   │   └── SolicitudResponseDTO.java
    │   │                   │   └── exception/
    │   │                   │       └── GlobalExceptionHandler.java # Mapper central de errores HTTP semánticos
    │   │                   ├── security/                # Filtros de interceptación de Seguridad
    │   │                   │   ├── JwtAuthenticationFilter.java # Validador asimétrico de firma RS256 JWT
    │   │                   │   ├── SecurityConfig.java  # Configuración de reglas y sesión stateless
    │   │                   │   └── KeyProvider.java     # Decodificador o generador automático de llaves RSA
    │   │                   ├── persistence/             # Adaptadores de Salida a Base de Datos (JPA Decoupled)
    │   │                   │   ├── SolicitudRepositoryAdapter.java # Implementación SPI de persistencia
    │   │                   │   ├── SpringDataSolicitudRepository.java # Mapeador JPA Hibernate
    │   │                   │   └── entity/
    │   │                   │       └── SolicitudEntity.java # Tabla e Índices relacionales
    │   │                   ├── storage/                 # Adaptador para almacenamiento (Simulación Supabase Bucket)
    │   │                   │   └── LocalFileStorageAdapter.java
    │   │                   ├── cache/                   # Configuración del motor de Caché (Caffeine L1 + Redis L2)
    │   │                   │   └── CacheConfig.java
    │   │                   └── resilience/              # Tolerancia a Fallos y Thread Pools
    │   │                       ├── ResilienceConfig.java# Programación de Resilience4j Circuit Breakers
    │   │                       └── AsyncConfig.java     # Pools de hilos controlados para background tasks (HU-06)
```

---

## 🏛️ Decisiones Claves de Arquitectura (SAD Summary)

1. **Arquitectura Limpia Hexagonal**: Desacopla la lógica de negocio frente a la infraestructura física. Esto facilita cambiar la persistencia de bases de datos o adaptadores cloud en un futuro sin alterar una sola línea de código del Dominio.
2. **Caché Híbrido Resiliente**: Si el clúster Redis de producción se cae, la capa de infraestructura del microservicio activa automáticamente un fallback degradado hacia **Caffeine Cache** de forma local, evitando que la aplicación se apague y manteniendo altos niveles de disponibilidad.
3. **Autenticación Stateless RS256**: La validación matemática mediante clave pública permite al servicio procesar peticiones autenticadas sin sobrecargar la red interna haciendo llamadas HTTP redundantes al API Gateway.
4. **Seguridad Asíncrona (Asynchrony Performance)**: El registro de logs de auditoría y envío de notificaciones SMTP corren en hilos controlados en segundo plano (`ThreadPoolTaskExecutor`), logrando respuestas inmediatas $<2$ segundos.

---

## 🛑 Limitaciones Conocidas y Siguientes Pasos (Sprint 0 Roadmap)

* **Entidad Relación (BD JPA Mock)**: Durante el **Sprint 0**, al no tener mapeada la estructura final del modelo entidad-relación del proyecto TraceAbility, la API corre por defecto utilizando una persistencia simulada con base de datos H2 en memoria (`dev` profile). Para habilitar el entorno relacional de producción contra Supabase PostgreSQL, cambie el perfil activo en `.env` a `prod` y provea los datos de conexión en el mismo archivo.
* **Caffeine L1 Multi-Nodo**: En despliegues distribuidos multi-instancia, los evicts de caché local por Caffeine no se sincronizan entre contenedores. Mantenga el TTL de Caffeine extremadamente bajo ($30-60$ segundos) para evitar inconsistencia temporal prolongada, recayendo en la consistencia fuerte proveída por Redis L2.
* **SMTP Real**: Las notificaciones de correo se envían mediante una salida simulada por consola (`SmtpNotificationAdapter`). Se recomienda parametrizar el adaptador real apuntando a un servidor SMTP (ej. Sendgrid, Amazon SES o Mailhog para staging) al avanzar al Sprint 1.

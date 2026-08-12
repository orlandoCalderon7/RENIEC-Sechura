# RENIEC-BACKEND

API REST desarrollada con **Spring Boot 3.5** para la gestión de personas, trámites, citas y verificación biofacial, integrada con la API externa de **PeruDevs** para consulta de DNI. Proyecto orientado a la oficina RENIEC de Sechura — incluye frontend estático embebido.

---

## Tecnologías utilizadas

| Tecnología          | Versión  | Descripción                              |
|---------------------|----------|------------------------------------------|
| Java                | 21       | Lenguaje principal                       |
| Spring Boot         | 3.5.16   | Framework backend                        |
| Spring Data JPA     | —        | Persistencia y ORM                       |
| Hibernate           | —        | Dialecto MySQL                           |
| MySQL               | 8+       | Base de datos relacional                 |
| Lombok              | 1.18.34  | Reducción de boilerplate                 |
| Apache HttpClient5  | —        | Cliente HTTP para consumo de API externa |
| Maven Wrapper       | 3.x      | Gestión de dependencias y build          |

---

## Estructura del proyecto
<<<<<<< HEAD

```Text
=======

```Text

>>>>>>> 6ace0d50c34bc65f045fbff1b3000ad4ab06a567
reniec-backend/
├── src/
│   ├── main/
│   │   ├── java/reniec/sechura/
│   │   │   ├── config/
│   │   │   │   ├── DatabaseStartupFix.java      # Corrección de inicio con BD
│   │   │   │   ├── ReniecProperties.java         # Propiedades API RENIEC
│   │   │   │   └── RestTemplateConfig.java       # Configuración HTTP client
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java           # Autenticación
│   │   │   │   ├── CitaController.java           # Gestión de citas
│   │   │   │   ├── PersonaController.java        # Consulta de personas/DNI
│   │   │   │   └── TramiteController.java        # Gestión de trámites
│   │   │   ├── domain/
│   │   │   │   ├── enums/
│   │   │   │   │   ├── EstadoCita.java           # Estados de cita
│   │   │   │   │   └── EstadoTramite.java        # Estados de trámite
│   │   │   │   ├── Cita.java                     # Entidad Cita
│   │   │   │   ├── Persona.java                  # Entidad Persona
│   │   │   │   ├── TipoTramite.java              # Entidad Tipo de Trámite
│   │   │   │   ├── Tramite.java                  # Entidad Trámite
│   │   │   │   └── VerificacionBiofacial.java    # Entidad Verificación
│   │   │   ├── repository/
│   │   │   │   ├── CitaRepository.java
│   │   │   │   ├── PersonaRepository.java
│   │   │   │   ├── TipoTramiteRepository.java
│   │   │   │   ├── TramiteRepository.java
│   │   │   │   └── VerificacionBiofacialRepository.java
│   │   │   ├── service/
│   │   │   │   ├── BiofacialService.java         # Lógica verificación biofacial
│   │   │   │   ├── CitaService.java              # Lógica de citas
│   │   │   │   ├── PersonaService.java           # Lógica de personas
│   │   │   │   ├── ReniecApiService.java         # Consumo API PeruDevs
│   │   │   │   └── TramiteService.java           # Lógica de trámites
│   │   │   └── SechuraApplication.java           # Clase principal
│   │   └── resources/
│   │       ├── application.properties            # Configuración general
│   │       └── static/                           # Frontend embebido
│   │           ├── index.html
│   │           ├── css/styles.css
│   │           └── js/app.js
│   └── test/
│       └── java/reniec/sechura/
│           └── SechuraApplicationTests.java
├── .mvn/wrapper/
│   └── maven-wrapper.properties
├── mvnw                                          # Maven Wrapper Linux/macOS
├── mvnw.cmd                                      # Maven Wrapper Windows
└── pom.xml
```

---

## Requisitos de instalación

Para levantar la aplicación en cualquier máquina se necesitan **3 elementos obligatorios**:

| # | Requisito        | Versión | ¿Para qué sirve?          |
|---|------------------|---------|---------------------------|
| 1 | **Java JDK 21**  | 21 LTS  | Ejecutar el .jar          |
| 2 | **MySQL**        | 8+      | Base de datos             |
| 3 | **Archivo JAR**  | 1.0.0   | La aplicación compilada   |

>  Maven **NO es necesario** en la máquina destino, solo se usa para compilar.

---

##  Instalación paso a paso

<<<<<<< HEAD
### 1 Instalar Java 21
=======
### 1️ Instalar Java 21
>>>>>>> 6ace0d50c34bc65f045fbff1b3000ad4ab06a567

- **Eclipse Temurin 21** *(recomendado)*
  https://adoptium.net/temurin/releases/?version=21

- **Oracle JDK 21**
  https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html

Verifica la instalación:
\`\`\`bash
java -version
# Debe mostrar: java version "21.x.x"
\`\`\`

---

### 2️ Instalar MySQL 8

Descarga MySQL Installer desde:
https://dev.mysql.com/downloads/installer/

Selecciona **mysql-installer-community** y marca durante la instalación:
-  MySQL Server 8.x
-  MySQL Workbench (opcional, útil para visualizar la BD)

Configura:
- Puerto: 3306 (por defecto)
- Usuario: root
- Contraseña: root

Verifica:
\`\`\`bash
mysql -u root -p
\`\`\`

---

### 3️ Crear la base de datos

\`\`\`sql
CREATE DATABASE reniec_sechura
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
\`\`\`

> Hibernate creará las tablas automáticamente al iniciar gracias a ddl-auto=update

---

<<<<<<< HEAD
##  Compilación del proyecto
=======
## Compilación del proyecto
>>>>>>> 6ace0d50c34bc65f045fbff1b3000ad4ab06a567

> Solo necesario en la máquina de desarrollo donde está el código fuente.

\`\`\`bash
mvn clean package -DskipTests
\`\`\`

| Comando        | Descripción                                              |
|----------------|----------------------------------------------------------|
| clean          | Elimina la carpeta target/ con compilaciones anteriores  |
| package        | Compila el código y genera el archivo .jar ejecutable    |
| -DskipTests    | Omite los tests para acelerar el build                   |

Al finalizar verás:
\`\`\`
BUILD SUCCESS
target/reniec-backend-1.0.0.jar
\`\`\`

---

<<<<<<< HEAD
##  Ejecución de la aplicación
=======
## Ejecución de la aplicación
>>>>>>> 6ace0d50c34bc65f045fbff1b3000ad4ab06a567

### Opción A — Ejecución directa


java -jar target/reniec-backend-1.0.0.jar


### Opción B — Con Maven Wrapper (sin instalar Maven)

\`\`\`bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
./mvnw.cmd spring-boot:run
\`\`\`

###  Señal de inicio exitoso

```Text
Started SechuraApplication in 3.421 seconds
Tomcat started on port 8080
```

| Recurso           | URL                                  |
|-------------------|--------------------------------------|
| API principal     | http://localhost:8080                |
| Frontend embebido | http://localhost:8080/index.html     |

---

<<<<<<< HEAD
##  Despliegue en otra máquina
=======
## Despliegue en otra máquina
>>>>>>> 6ace0d50c34bc65f045fbff1b3000ad4ab06a567

Copia estos dos archivos en la misma carpeta de la máquina destino:

```Text
C:\reniec\
  ├── reniec-backend-1.0.0.jar
  └── application.properties
```

Contenido del application.properties externo:

\`\`\`properties
spring.application.name=reniec-sechura
server.port=8080
server.servlet.context-path=/

spring.datasource.url=jdbc:mysql://localhost:3306/reniec_sechura?allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.username=root
spring.datasource.password=TU_CONTRASEÑA_AQUI
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.properties.hibernate.format_sql=true

reniec.api.url=https://api.perudevs.com/api/v1/dni/simple
reniec.api.key=TU_API_KEY_AQUI
reniec.api.timeout=30
reniec.api.enabled=true
\`\`\`

Ejecutar:

java -jar reniec-backend-1.0.0.jar


---

<<<<<<< HEAD
##  Endpoints disponibles
=======
## Endpoints disponibles
>>>>>>> 6ace0d50c34bc65f045fbff1b3000ad4ab06a567

| Método | Endpoint        | Descripción                        |
|--------|-----------------|------------------------------------|
| POST   | /auth/**        | Autenticación de usuarios          |
| GET    | /personas/**    | Consulta de personas por DNI       |
| GET    | /citas/**       | Listado y gestión de citas         |
| POST   | /citas/**       | Registro de nuevas citas           |
| GET    | /tramites/**    | Consulta de trámites               |
| POST   | /tramites/**    | Registro de trámites               |

---

##  Integración con API PeruDevs

| Parámetro      | Valor                                         |
|----------------|-----------------------------------------------|
| URL base       | https://api.perudevs.com/api/v1/dni/simple    |
| Autenticación  | API Key en application.properties             |
| Timeout        | 30 segundos                                   |
| Cliente HTTP   | Apache HttpClient 5 vía RestTemplateConfig    |
| Servicio       | ReniecApiService.java                         |

---

##  Base de datos

| Parámetro   | Valor                                    |
|-------------|------------------------------------------|
| Motor       | MySQL 8+                                 |
| Base        | reniec_sechura                           |
| DDL Auto    | update (Hibernate gestiona el esquema)   |
| Puerto      | 3306                                     |

### Entidades principales

| Entidad                 | Descripción                              |
|-------------------------|------------------------------------------|
| Persona                 | Datos del ciudadano consultado por DNI   |
| Cita                    | Citas agendadas en oficina RENIEC        |
| Tramite                 | Trámites registrados                     |
| TipoTramite             | Catálogo de tipos de trámite             |
| VerificacionBiofacial   | Registro de verificaciones faciales      |

---

##  Checklist de instalación

```Text
[ ] Java 21 instalado          →  java -version
[ ] MySQL 8 instalado y activo →  mysql -u root -p
[ ] Base de datos creada       →  CREATE DATABASE reniec_sechura
[ ] JAR copiado a la carpeta destino
[ ] application.properties configurado con credenciales correctas
[ ] Ejecutar: java -jar reniec-backend-1.0.0.jar
[ ] Verificar: http://localhost:8080
```

---

##  Tip — Ejecutar en segundo plano (Windows)

java -jar reniec-backend-1.0.0.jar > reniec.log 2>&1

Los logs quedan guardados en reniec.log para revisar errores.

---

##  Autor

**Proyecto:** RENIEC Sechura 
**Institución:** Zegel — 4to Ciclo  
**Curso:** EFSRT II — Integración de Capas de Datos, Negocio y Vista  
**Año:** 2026

---

##  Licencia

Proyecto de uso académico e institucional.  
Todos los derechos reservados © 2026 RENIEC Sechura.

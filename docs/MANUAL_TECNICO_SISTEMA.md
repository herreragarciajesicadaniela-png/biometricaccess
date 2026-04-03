# Manual Tecnico del Sistema Biometric Access

## 1. Informacion general del proyecto

### 1.1 Nombre del sistema

**Biometric Access**

### 1.2 Descripcion general

Biometric Access es un sistema web orientado al control de acceso institucional.
La solucion actual fue reducida y enfocada a un alcance operativo concreto para
la gestion de:

- usuarios internos del sistema,
- visitantes,
- equipos asociados a visitantes,
- vehiculos asociados a visitantes,
- ingresos y salidas,
- reportes PDF,
- generacion de carnet institucional mediante un modulo complementario en Python.

El sistema fue construido con Spring Boot, Thymeleaf, Spring Security, JPA y
MySQL. La interfaz web se ejecuta sobre el puerto `8888` y se conecta a la base
de datos `biometric_access`.

### 1.3 Objetivo tecnico

Proveer una plataforma centralizada para:

- administrar el acceso de visitantes a una sede institucional,
- controlar entradas con o sin equipo o vehiculo,
- diferenciar permisos por rol,
- almacenar evidencia operativa y documental,
- generar reportes formales,
- soportar funcionalidades complementarias como el carnet institucional.

### 1.4 Alcance funcional actual

El proyecto implementa:

- autenticacion y autorizacion por roles,
- gestion de usuarios internos,
- gestion de visitantes,
- gestion de equipos,
- gestion de vehiculos,
- registro de ingresos y cierre de salidas,
- reportes PDF de ingresos, visitantes, equipos, vehiculos y estadisticos,
- carga y captura de foto de usuario,
- edicion de perfil propio,
- generacion de carnet PDF a partir de un modulo Python integrado.

No forma parte del alcance actual:

- auditoria completa persistida,
- administracion de parqueaderos,
- control academico,
- fichas, jornadas o asistencia,
- reconocimiento facial automatico en produccion.

## 2. Arquitectura del sistema

### 2.1 Estilo arquitectonico

El sistema sigue una arquitectura por capas:

- **Capa de presentacion**: Thymeleaf + HTML + CSS + JavaScript.
- **Capa de control**: controladores Spring MVC.
- **Capa de negocio**: servicios Spring.
- **Capa de persistencia**: repositorios JPA.
- **Capa de datos**: MySQL.
- **Modulo complementario**: Python para generacion de carnets.

### 2.2 Diagrama logico simplificado

```mermaid
flowchart TD
    UI["Interfaz web Thymeleaf"] --> CTRL["Controladores Spring MVC"]
    CTRL --> SERV["Servicios de negocio"]
    SERV --> REPO["Repositorios JPA"]
    REPO --> DB["Base de datos MySQL"]
    SERV --> PY["Modulo Python de carnets"]
    PY --> FILES["Carpetas uploads/ y carnets"]
```

### 2.3 Patron de capas implementado

La organizacion principal del codigo Java esta distribuida en:

- `config`
- `controller`
- `model`
- `repository`
- `security`
- `service`

Esto facilita:

- separacion de responsabilidades,
- mantenimiento del sistema,
- escalabilidad por modulo,
- localizacion rapida de errores o mejoras.

## 3. Tecnologias utilizadas

### 3.1 Backend Java

Segun [pom.xml](C:/xampp/htdocs/biometricaccess/pom.xml), el backend usa:

- Java `17`
- Spring Boot `4.0.0`
- Spring Boot Starter Web MVC
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Thymeleaf
- Thymeleaf Extras Spring Security 6
- Lombok
- MySQL Connector/J
- OpenPDF para reportes PDF

### 3.2 Frontend

- HTML5
- CSS3
- JavaScript nativo
- Thymeleaf como motor de plantillas

### 3.3 Base de datos

- MySQL
- esquema principal: `biometric_access`

### 3.4 Modulo complementario

- Python 3.11 o superior
- Pillow
- PyMySQL
- qrcode

## 4. Estructura fisica del proyecto

### 4.1 Carpeta raiz

Ruta base del proyecto:

- [C:\xampp\htdocs\biometricaccess](C:/xampp/htdocs/biometricaccess)

### 4.2 Estructura principal

```text
biometricaccess/
├─ .mvn/
├─ docs/
├─ python_modules/
│  └─ carnet_generator/
├─ src/
│  └─ main/
│     ├─ java/com/example/biometricaccess/
│     │  ├─ config/
│     │  ├─ controller/
│     │  ├─ model/
│     │  ├─ repository/
│     │  ├─ security/
│     │  └─ service/
│     └─ resources/
│        ├─ static/
│        ├─ templates/
│        ├─ application.properties
│        └─ data.sql
├─ uploads/
│  ├─ usuarios/
│  └─ carnets/
├─ target/
├─ mvnw
├─ mvnw.cmd
└─ pom.xml
```

### 4.3 Plantillas activas

Las vistas en uso dentro de `templates` son:

- `index.html`
- `quienes.html`
- `servicios.html`
- `contacto.html`
- `login.html`
- `registro_usuario_publico.html`
- `dashboard.html`
- `perfil.html`
- `usuarios.html`
- `visitantes.html`
- `equipos.html`
- `vehiculos.html`
- `ingresos.html`
- `reportes.html`
- `fragments/menu.html`

## 5. Configuracion de la aplicacion

### 5.1 Archivo principal de configuracion

La configuracion central esta en
[application.properties](C:/xampp/htdocs/biometricaccess/src/main/resources/application.properties).

Parametros actuales:

- `spring.application.name=BiometricAccess`
- `server.port=8888`
- `spring.thymeleaf-cache=off`
- `spring.datasource.url=jdbc:mysql://localhost:3306/biometric_access`
- `spring.datasource.username=root`
- `spring.datasource.password=1947`
- `spring.jpa.hibernate.ddl-auto=none`
- `spring.sql.init.mode=always`
- `spring.servlet.multipart.max-file-size=10MB`
- `spring.servlet.multipart.max-request-size=10MB`

### 5.2 Consideraciones tecnicas de configuracion

- El sistema **no crea** automaticamente la estructura de base de datos porque
  `ddl-auto` esta en `none`.
- El archivo `data.sql` se usa para sembrar roles basicos y un usuario
  administrador por defecto si no existen.
- El puerto configurado para la aplicacion es `8888`.
- El cache de Thymeleaf esta desactivado para facilitar desarrollo y pruebas.

### 5.3 Siembra inicial

En [data.sql](C:/xampp/htdocs/biometricaccess/src/main/resources/data.sql) se
registran automaticamente:

- `ADMINISTRADOR`
- `COORDINADOR`
- `GUARDA_SEGURIDAD`

Adicionalmente, se inserta un administrador base si no existe:

- correo: `admin@biometricaccess.com`
- documento: `100000001`

## 6. Modelo de datos

### 6.1 Tablas principales

El modelo relacional actual gira alrededor de seis tablas:

- `roles`
- `usuarios`
- `visitantes`
- `equipos`
- `vehiculos`
- `ingresos`

### 6.2 Tabla `roles`

Descripcion:

- almacena los roles del sistema.

Campos:

- `id_rol`
- `nombre`
- `descripcion`
- `estado`

Valores operativos actuales:

- `ADMINISTRADOR`
- `COORDINADOR`
- `GUARDA_SEGURIDAD`

### 6.3 Tabla `usuarios`

Entidad representada en [Usuario.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/model/Usuario.java).

Campos:

- `id_usuario`
- `id_rol`
- `tipo_documento`
- `numero_documento`
- `nombres`
- `apellidos`
- `email`
- `telefono`
- `foto_url`
- `password_hash`
- `estado`
- `fecha_creacion`
- `fecha_actualizacion`

Observaciones:

- cada usuario tiene un solo rol,
- el correo se genera automaticamente,
- la foto se almacena como ruta, no como binario en la base.

### 6.4 Tabla `visitantes`

Entidad representada en [Visitante.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/model/Visitante.java).

Campos:

- `id_visitante`
- `codigo_visitante`
- `tipo_documento`
- `numero_documento`
- `nombres`
- `apellidos`
- `perfil`
- `empresa_dependencia`
- `telefono`
- `email`
- `estado`
- `fecha_registro`
- `fecha_actualizacion`

Perfiles operativos:

- `APRENDIZ`
- `INSTRUCTOR`
- `VISITANTE`
- `FUNCIONARIO`

Regla de negocio relevante:

- `empresa_dependencia` aplica principalmente para `VISITANTE`.

### 6.5 Tabla `equipos`

Entidad representada en [Equipo.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/model/Equipo.java).

Campos:

- `id_equipo`
- `id_visitante`
- `tipo_equipo`
- `marca`
- `modelo`
- `serial`
- `color`
- `estado`
- `observaciones`
- `fecha_registro`

### 6.6 Tabla `vehiculos`

Entidad representada en [Vehiculo.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/model/Vehiculo.java).

Campos:

- `id_vehiculo`
- `id_visitante`
- `tipo_vehiculo`
- `placa`
- `marca`
- `modelo`
- `color`
- `estado`
- `observaciones`
- `fecha_registro`

Consideracion funcional:

- para bicicletas, el sistema reutiliza el campo `placa` para almacenar el
  serial, sin modificar la estructura fisica de la base de datos.

### 6.7 Tabla `ingresos`

Entidad representada en [Ingreso.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/model/Ingreso.java).

Campos:

- `id_ingreso`
- `id_visitante`
- `id_usuario_registra`
- `tipo_ingreso`
- `fecha_hora_ingreso`
- `fecha_hora_salida`
- `estado_ingreso`
- `id_equipo`
- `id_vehiculo`
- `motivo_visita`
- `observaciones`

Tipos de ingreso:

- `PEATONAL`
- `CON_EQUIPO`
- `CON_VEHICULO`

Estados de ingreso:

- `ACTIVO`
- `FINALIZADO`

### 6.8 Relaciones del modelo

```mermaid
erDiagram
    ROLES ||--o{ USUARIOS : tiene
    VISITANTES ||--o{ EQUIPOS : posee
    VISITANTES ||--o{ VEHICULOS : posee
    VISITANTES ||--o{ INGRESOS : registra
    USUARIOS ||--o{ INGRESOS : crea
    EQUIPOS ||--o{ INGRESOS : puede_asociarse
    VEHICULOS ||--o{ INGRESOS : puede_asociarse
```

### 6.9 Recomendaciones de integridad

- mantener `numero_documento` de usuarios como unico,
- mantener `codigo_visitante` unico,
- mantener `serial` de equipos unico,
- mantener `placa` unica en vehiculos,
- impedir ingresos duplicados activos por visitante.

## 7. Componentes de backend

### 7.1 Clase de arranque

La aplicacion inicia en
[BiometricaccessApplication.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/BiometricaccessApplication.java).

Responsabilidad:

- arrancar el contexto Spring Boot.

### 7.2 Paquete `controller`

Controladores implementados:

- `AuthController`
- `DashboardController`
- `EquipoController`
- `IngresoController`
- `PerfilController`
- `PublicController`
- `ReporteController`
- `UsuarioAdminController`
- `VehiculoController`
- `VisitanteController`

#### AuthController

Responsabilidades:

- mostrar login,
- permitir registro publico de usuario,
- recibir foto por archivo o camara durante el registro.

#### DashboardController

Responsabilidades:

- cargar datos del usuario autenticado,
- mostrar panel principal,
- inyectar nombre, rol y foto de perfil en la vista.

#### PublicController

Responsabilidades:

- exponer las vistas publicas:
  - inicio,
  - quienes somos,
  - servicios,
  - contacto.

#### UsuarioAdminController

Responsabilidades:

- CRUD administrativo de usuarios,
- inhabilitacion de usuarios,
- descarga de carnet PDF por usuario.

#### PerfilController

Responsabilidades:

- gestion del perfil propio,
- actualizacion de nombres, apellidos, telefono, contrasena y foto,
- descarga del carnet PDF del usuario autenticado.

#### VisitanteController

Responsabilidades:

- registro,
- consulta,
- actualizacion,
- inhabilitacion de visitantes segun rol.

#### EquipoController y VehiculoController

Responsabilidades:

- registrar activos asociados a visitantes,
- buscar, actualizar e inhabilitar,
- aplicar validaciones de estado y relacion.

#### IngresoController

Responsabilidades:

- registrar ingreso,
- cerrar salida,
- exponer endpoint dinamico para referencias de equipos o vehiculos.

#### ReporteController

Responsabilidades:

- mostrar filtros de reportes,
- devolver reportes PDF:
  - ingresos,
  - visitantes,
  - equipos,
  - vehiculos,
  - estadistico general.

### 7.3 Paquete `service`

Servicios implementados:

- `UsuarioService`
- `VisitanteService`
- `EquipoService`
- `VehiculoService`
- `IngresoService`
- `ReporteService`
- `CarnetGeneratorService`

#### UsuarioService

Funciones tecnicas principales:

- registro de usuarios,
- actualizacion de usuarios,
- actualizacion de perfil propio,
- generacion de correo institucional,
- inhabilitacion de usuarios,
- almacenamiento de foto en disco.

Reglas importantes:

- valida unicidad por documento,
- genera correos segun nombres y apellidos,
- si el correo ya existe, aplica sufijo numerico,
- soporta foto por `MultipartFile` o base64.

#### VisitanteService

Funciones esperadas:

- generar `codigo_visitante`,
- validar perfiles,
- manejar estado activo/inactivo,
- soportar busqueda y orden de inactivos al final.

#### EquipoService y VehiculoService

Funciones esperadas:

- asociar activos a visitante,
- impedir duplicados por referencia,
- ordenar activos antes que inactivos,
- restringir cambios de estado segun rol.

#### IngresoService

Implementado en
[IngresoService.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/service/IngresoService.java).

Funciones clave:

- registrar ingreso segun tipo,
- validar que el visitante este activo,
- impedir ingresos activos simultaneos para el mismo visitante,
- asociar equipo o vehiculo valido,
- cerrar salida cambiando a `FINALIZADO`,
- entregar referencias disponibles para la UI dinamica.

#### ReporteService

Implementado en
[ReporteService.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/service/ReporteService.java).

Funciones clave:

- construir reportes PDF con OpenPDF,
- agregar encabezado institucional,
- incluir logo, fecha y resumen de filtros,
- generar tablas de detalle y bloques de firma,
- soportar reportes analiticos y operativos.

#### CarnetGeneratorService

Responsabilidades:

- invocar el modulo Python desde Java,
- ejecutar `main.py` del generador,
- buscar el PDF resultante,
- devolver errores controlados si Python no esta instalado o faltan dependencias.

### 7.4 Paquete `repository`

Repositorios implementados:

- `RolRepository`
- `UsuarioRepository`
- `VisitanteRepository`
- `EquipoRepository`
- `VehiculoRepository`
- `IngresoRepository`

Responsabilidades:

- encapsular consultas SQL a traves de JPA,
- soportar filtros de reportes,
- soportar listados con orden de activos/inactivos,
- soportar conteos estadisticos.

## 8. Seguridad y control de acceso

### 8.1 Configuracion central

La seguridad se define en
[SecurityConfig.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/security/SecurityConfig.java).

### 8.2 Mecanismo de autenticacion

- formulario personalizado de login,
- nombre de usuario basado en `email`,
- contrasena almacenada en hash BCrypt,
- redireccion al panel `/dashboard` despues de autenticarse.

### 8.3 Roles implementados

- `ROLE_ADMINISTRADOR`
- `ROLE_COORDINADOR`
- `ROLE_GUARDA_SEGURIDAD`

### 8.4 Restricciones por ruta

#### Publicas

- `/`
- `/index`
- `/login`
- `/registro-usuario`
- `/quienes`
- `/servicios`
- `/contacto`
- recursos `/css/**`, `/js/**`, `/img/**`

#### Solo administrador

- `/usuarios`
- `/usuarios/**`

#### Administrador y coordinador

- `/reportes`
- `/reportes/**`

#### Guarda, coordinador y administrador

- `/visitantes`
- `/visitantes/**`
- `/equipos`
- `/equipos/**`
- `/vehiculos`
- `/vehiculos/**`
- `/ingresos`
- `/ingresos/**`

### 8.5 Observaciones tecnicas de seguridad

- CSRF esta deshabilitado en la configuracion actual.
- Para un despliegue productivo, se recomienda reactivar CSRF y ajustar
  formularios.
- El sistema utiliza `BCryptPasswordEncoder`.
- La UI oculta acciones no permitidas, y adicionalmente el backend aplica
  validaciones por rol en operaciones sensibles.

## 9. Gestion de archivos y recursos estaticos

### 9.1 Fotos de usuario

Las fotos se almacenan en:

- [uploads/usuarios](C:/xampp/htdocs/biometricaccess/uploads/usuarios)

La aplicacion tambien soporta una ubicacion legada:

- `src/main/resources/static/uploads`

### 9.2 Exposicion de recursos

La configuracion en
[StaticResourceConfig.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/config/StaticResourceConfig.java)
permite servir recursos desde:

- `/uploads/**`

Esto facilita mostrar:

- fotos de perfil,
- imagenes cargadas anteriormente,
- archivos generados dinamicamente.

### 9.3 Carnets generados

Los carnets PDF y PNG se almacenan en:

- [uploads/carnets](C:/xampp/htdocs/biometricaccess/uploads/carnets)

## 10. Modulos funcionales

### 10.1 Modulo de usuarios

Vista principal:

- [usuarios.html](C:/xampp/htdocs/biometricaccess/src/main/resources/templates/usuarios.html)

Funciones:

- registrar usuario,
- consultar usuarios,
- actualizar usuario,
- inhabilitar usuario,
- cargar o capturar foto,
- descargar carnet PDF.

Particularidades:

- solo visible para administrador,
- correo institucional proyectado en pantalla,
- soporte de carga por archivo y camara.

### 10.2 Modulo de perfil

Vista:

- [perfil.html](C:/xampp/htdocs/biometricaccess/src/main/resources/templates/perfil.html)

Funciones:

- editar datos propios,
- cambiar contrasena,
- actualizar foto,
- descargar carnet PDF propio.

### 10.3 Modulo de visitantes

Funciones:

- registrar visitante,
- consultar y buscar,
- actualizar,
- inhabilitar segun permisos.

Reglas:

- el guarda no puede inhabilitar visitantes,
- los perfiles son institucionales y externos,
- `codigo_visitante` se usa en interfaz en lugar del ID.

### 10.4 Modulo de equipos

Funciones:

- asociar equipos a visitantes,
- registrar serial, tipo, marca y estado,
- inhabilitar solo por roles autorizados.

### 10.5 Modulo de vehiculos

Funciones:

- asociar vehiculos a visitantes,
- registrar placa o serial segun tipo,
- mantener consistencia del estado.

Regla funcional especial:

- si el vehiculo es bicicleta, el valor almacenado en `placa` representa el
  serial.

### 10.6 Modulo de ingresos

Vista:

- [ingresos.html](C:/xampp/htdocs/biometricaccess/src/main/resources/templates/ingresos.html)

Funciones:

- registrar ingreso,
- consultar ingresos,
- cerrar salida,
- cargar dinamicamente referencias de equipo o vehiculo.

Validaciones:

- un visitante no puede tener dos ingresos activos,
- el visitante debe estar activo,
- las referencias deben pertenecer al visitante.

### 10.7 Modulo de reportes

Vista:

- [reportes.html](C:/xampp/htdocs/biometricaccess/src/main/resources/templates/reportes.html)

Reportes disponibles:

- ingresos,
- visitantes,
- equipos,
- vehiculos,
- estadistico general.

Formato:

- PDF con OpenPDF,
- encabezado institucional,
- logo y firmas.

## 11. Reportes PDF

### 11.1 Tipos de reporte

#### Reporte de ingresos

Permite filtrar por:

- fecha desde,
- fecha hasta,
- tipo de ingreso,
- estado,
- identificador de visitante.

#### Reporte de visitantes

Permite filtrar por:

- fecha desde,
- fecha hasta,
- perfil,
- estado.

#### Reporte de equipos

Permite filtrar por:

- tipo de equipo,
- estado,
- visitante.

#### Reporte de vehiculos

Permite filtrar por:

- tipo de vehiculo,
- estado,
- visitante.

#### Reporte estadistico general

Incluye:

- visitantes activos e inactivos,
- equipos activos e inactivos,
- vehiculos activos e inactivos,
- visitantes por perfil,
- ingresos por tipo,
- ingresos por estado,
- equipos por tipo,
- vehiculos por tipo.

### 11.2 Generacion tecnica

El reporte se construye en memoria con `ByteArrayOutputStream` y luego se
retorna como `ResponseEntity<byte[]>`.

El encabezado incorpora:

- logo,
- nombre del sistema,
- referencia al SENA,
- fecha y hora de generacion,
- titulo del reporte.

## 12. Modulo complementario Python

### 12.1 Ubicacion

Codigo:

- [python_modules/carnet_generator](C:/xampp/htdocs/biometricaccess/python_modules/carnet_generator)

Archivo principal:

- [main.py](C:/xampp/htdocs/biometricaccess/python_modules/carnet_generator/main.py)

Dependencias:

- [requirements.txt](C:/xampp/htdocs/biometricaccess/python_modules/carnet_generator/requirements.txt)

Documentacion del modulo:

- [README.md](C:/xampp/htdocs/biometricaccess/python_modules/carnet_generator/README.md)

### 12.2 Funcion del modulo

Generar carnets institucionales en:

- `PNG`
- `PDF`

### 12.3 Datos incluidos en el carnet

- foto del usuario,
- logo institucional,
- nombre completo,
- rol,
- documento,
- correo,
- telefono,
- estado,
- fecha de emision,
- codigo QR.

### 12.4 Integracion con Spring Boot

La integracion se hace a traves de
[CarnetGeneratorService.java](C:/xampp/htdocs/biometricaccess/src/main/java/com/example/biometricaccess/service/CarnetGeneratorService.java).

Flujo:

1. Spring localiza el usuario.
2. Spring invoca el script Python por `ProcessBuilder`.
3. Python consulta la base de datos leyendo `application.properties`.
4. Python genera los archivos en `uploads/carnets`.
5. Spring retorna el PDF generado al navegador.

### 12.5 Requisitos operativos del modulo Python

Es obligatorio tener:

- Python instalado,
- las dependencias de `requirements.txt`,
- acceso a la base de datos local,
- permisos de escritura sobre `uploads/carnets`.

## 13. Flujo tecnico principal del sistema

```mermaid
flowchart TD
    A["Usuario inicia sesion"] --> B["Spring Security autentica por correo y contrasena"]
    B --> C["Dashboard carga datos del usuario"]
    C --> D["Gestion de visitantes"]
    C --> E["Gestion de activos"]
    C --> F["Registro de ingresos"]
    C --> G["Reportes PDF"]
    C --> H["Perfil y carnet"]
    D --> I["Visitante queda disponible para ingresos"]
    E --> I
    I --> F
    F --> J["Ingreso activo"]
    J --> K["Cierre de salida"]
    H --> L["Spring llama modulo Python"]
    L --> M["Generacion de carnet PDF"]
```

## 14. Procedimiento de instalacion tecnica

### 14.1 Prerrequisitos

- Java 17
- Maven o Maven Wrapper
- MySQL
- Python 3.11 o superior para el modulo complementario

### 14.2 Preparacion de base de datos

1. Crear la base `biometric_access`.
2. Crear las tablas del modelo vigente.
3. Verificar que `data.sql` pueda insertar roles y admin inicial.

### 14.3 Ejecucion del sistema

Desde la raiz del proyecto:

```powershell
.\mvnw spring-boot:run
```

o compilar:

```powershell
.\mvnw -DskipTests compile
```

La aplicacion queda disponible en:

- `http://localhost:8888`

### 14.4 Instalacion del modulo Python

```powershell
cd C:\xampp\htdocs\biometricaccess\python_modules\carnet_generator
python -m pip install -r requirements.txt
```

## 15. Operacion y mantenimiento

### 15.1 Tareas rutinarias recomendadas

- verificar espacio disponible en `uploads/usuarios`,
- verificar espacio disponible en `uploads/carnets`,
- respaldar la base de datos regularmente,
- revisar integridad de fotos y carnets generados,
- actualizar dependencias de Java y Python cuando corresponda.

### 15.2 Respaldos

Se recomienda respaldar:

- base de datos `biometric_access`,
- carpeta `uploads/usuarios`,
- carpeta `uploads/carnets`,
- carpeta `python_modules/carnet_generator`,
- archivo `application.properties`.

### 15.3 Problemas frecuentes

#### Error de login

Posibles causas:

- usuario inactivo,
- correo incorrecto,
- contrasena incorrecta,
- rol no sembrado correctamente.

#### Error 413 en carga de fotos

Se corrige con los parametros:

- `spring.servlet.multipart.max-file-size`
- `spring.servlet.multipart.max-request-size`

#### La foto no se visualiza

Verificar:

- que el archivo exista en `uploads/usuarios`,
- que `foto_url` en base de datos este correcto,
- que `StaticResourceConfig` siga exponiendo `/uploads/**`.

#### Error al generar carnet

Verificar:

- instalacion de Python,
- instalacion de dependencias en `requirements.txt`,
- disponibilidad del script `main.py`,
- permisos de escritura sobre `uploads/carnets`.

## 16. Mejoras tecnicas recomendadas

Para una evolucion futura del sistema, se recomienda:

- reactivar y configurar CSRF,
- externalizar credenciales por variables de entorno,
- eliminar codificacion mojibake en algunas vistas antiguas,
- agregar pruebas unitarias y de integracion,
- incorporar logs de auditoria estructurados,
- generar version formal del carnet con plantillas institucionales,
- incorporar exportacion a Excel,
- integrar reconocimiento facial como modulo complementario experimental.

## 17. Conclusiones tecnicas

El sistema Biometric Access se encuentra estructurado como una solucion modular,
con una arquitectura clara y un alcance funcional delimitado. La aplicacion
integra correctamente:

- control de usuarios por roles,
- gestion operativa de visitantes,
- administracion de equipos y vehiculos,
- control de ingresos y salidas,
- generacion de reportes PDF,
- soporte de imagenes y perfil,
- y un modulo Python complementario para carnet institucional.

Desde el punto de vista tecnico, el proyecto es mantenible, ampliable y
suficientemente documentable para procesos academicos, de sustentacion o de
entrega institucional, siempre que se acompañe de buenas practicas de respaldo,
seguridad y versionamiento.

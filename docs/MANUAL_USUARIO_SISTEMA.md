# Manual de Usuario del Sistema Biometric Access

## 1. Presentacion

### 1.1 Nombre del sistema

**Biometric Access**

### 1.2 Nombre del documento

**Manual de usuario del sistema**

### 1.3 Proposito del manual

El presente manual de usuario tiene como finalidad orientar a los usuarios del
sistema Biometric Access en el uso correcto de la plataforma, explicando de
forma clara y secuencial las funciones principales, los modulos disponibles, los
pasos de operacion y las recomendaciones practicas para un manejo adecuado del
software.

Este documento esta dirigido a los usuarios finales del sistema y busca servir
como guia de consulta durante el uso diario de la aplicacion.

### 1.4 Alcance del manual

El manual cubre la version actual del sistema, incluyendo los modulos de:

- inicio de sesion,
- panel principal,
- perfil de usuario,
- gestion de usuarios,
- gestion de visitantes,
- gestion de equipos,
- gestion de vehiculos,
- gestion de ingresos,
- reportes PDF,
- carnet institucional.

## 2. Publico objetivo

Este manual esta orientado a los siguientes roles del sistema:

- `ADMINISTRADOR`
- `COORDINADOR`
- `GUARDA_SEGURIDAD`

Cada rol visualiza opciones y permisos diferentes dentro de la plataforma.

## 3. Recomendaciones antes de usar el sistema

Antes de iniciar el uso del sistema, se recomienda:

- contar con un usuario y contrasena asignados,
- acceder desde un navegador actualizado,
- verificar conexion a la red si la base de datos se encuentra en un entorno compartido,
- evitar compartir credenciales con otras personas,
- confirmar que la informacion registrada corresponda con los documentos reales del usuario o visitante.

## 4. Acceso al sistema

### 4.1 Ingreso al software

Para ingresar al sistema se debe:

1. Abrir el navegador.
2. Digitar la direccion del sistema.
3. Ingresar el correo institucional del usuario.
4. Ingresar la contrasena.
5. Pulsar el boton de inicio de sesion.

Ruta de acceso habitual:

- `http://localhost:8888/login`

### 4.2 Resultado esperado

Si las credenciales son correctas, el sistema redirige al panel principal.

Si las credenciales son incorrectas, el sistema mostrara un mensaje de error y
solicitara volver a intentarlo.

### 4.3 Espacio para pantallazo

**Pantallazo sugerido:** pantalla de inicio de sesion.

**Ubicacion recomendada para insertar imagen:** inmediatamente debajo de este titulo.

**Marcador de insercion:**

`[Insertar aqui pantallazo del login del sistema]`

## 5. Registro publico de usuario

### 5.1 Descripcion

El sistema dispone de una opcion de registro de usuario desde la pantalla de
login. Esta funcionalidad permite registrar usuarios internos autorizados dentro
los roles definidos por el sistema.

### 5.2 Pasos generales

1. Ingresar a la pantalla de login.
2. Seleccionar la opcion `Registrar usuario`.
3. Completar la informacion solicitada.
4. Seleccionar el rol correspondiente.
5. Registrar la contrasena y su confirmacion.
6. Cargar una foto o capturarla con la camara.
7. Guardar el registro.

### 5.3 Consideraciones importantes

- el correo institucional se genera automaticamente,
- el sistema valida que no existan documentos duplicados,
- la foto puede ingresarse por archivo o por captura desde camara.

### 5.4 Espacio para pantallazo

`[Insertar aqui pantallazo del formulario de registro publico de usuario]`

## 6. Panel principal

### 6.1 Descripcion general

El panel principal es la vista de bienvenida del usuario autenticado. Desde este
espacio se visualiza:

- el nombre del usuario,
- el rol asignado,
- la foto de perfil si existe,
- accesos rapidos a modulos,
- orientacion general de uso.

### 6.2 Elementos principales del panel

- encabezado superior,
- nombre del usuario autenticado,
- menu lateral,
- tarjetas informativas,
- accesos rapidos segun el rol.

### 6.3 Espacio para pantallazo

`[Insertar aqui pantallazo del panel principal]`

## 7. Menu del sistema

### 7.1 Descripcion

El menu lateral permite navegar entre los modulos del sistema. Las opciones que
se muestran dependen del rol autenticado.

### 7.2 Opciones mas comunes

- Panel
- Usuarios
- Visitantes
- Equipos
- Vehiculos
- Ingresos
- Reportes
- Perfil
- Cerrar sesion

### 7.3 Recomendacion de uso

Antes de registrar informacion, el usuario debe verificar que se encuentra en el
modulo correcto para evitar errores de digitacion o duplicidad de datos.

### 7.4 Espacio para pantallazo

`[Insertar aqui pantallazo del menu lateral o menu desplegable de perfil]`

## 8. Modulo de perfil

### 8.1 Finalidad del modulo

El modulo `Perfil` permite a cada usuario actualizar su propia informacion sin
necesidad de acudir al administrador.

### 8.2 Acciones disponibles

- actualizar nombres,
- actualizar apellidos,
- actualizar telefono,
- cambiar contrasena,
- cargar foto por archivo,
- tomar foto con la camara,
- descargar carnet PDF.

### 8.3 Procedimiento para actualizar el perfil

1. Ingresar al menu del usuario.
2. Seleccionar la opcion `Perfil`.
3. Modificar los campos permitidos.
4. Cargar una foto o capturarla.
5. Pulsar `Guardar cambios`.

### 8.4 Procedimiento para descargar el carnet

1. Ingresar al modulo `Perfil`.
2. Verificar que la informacion personal este actualizada.
3. Pulsar la opcion `Descargar carnet PDF`.
4. Esperar la generacion y descarga del archivo.

### 8.5 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Perfil]`

`[Insertar aqui pantallazo del proceso de carga o captura de foto]`

`[Insertar aqui pantallazo del boton de descarga del carnet]`

## 9. Modulo de usuarios

### 9.1 Acceso

Este modulo es de uso exclusivo del `ADMINISTRADOR`.

### 9.2 Funciones disponibles

- registrar usuario,
- consultar usuarios,
- actualizar usuarios,
- inhabilitar usuarios,
- cargar foto,
- generar carnet de usuario.

### 9.3 Registro de un usuario

1. Ingresar al modulo `Usuarios`.
2. Completar el formulario superior.
3. Seleccionar el rol.
4. Registrar documento, nombres, apellidos y telefono.
5. Verificar el correo proyectado.
6. Agregar foto si aplica.
7. Definir la contrasena.
8. Guardar el usuario.

### 9.4 Consulta y actualizacion

En la tabla inferior se pueden:

- consultar usuarios existentes,
- buscar por documento, nombre o correo,
- actualizar informacion,
- descargar carnet,
- inhabilitar cuando corresponda.

### 9.5 Consideraciones importantes

- el correo se genera automaticamente,
- no se elimina el usuario, se inhabilita,
- los usuarios inactivos aparecen al final del listado.

### 9.6 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Usuarios completo]`

`[Insertar aqui pantallazo de la tabla de usuarios con acciones]`

## 10. Modulo de visitantes

### 10.1 Finalidad del modulo

Permite registrar y administrar la informacion de los visitantes que ingresan a
la institucion.

### 10.2 Datos principales del visitante

- codigo unico,
- tipo y numero de documento,
- nombres y apellidos,
- perfil,
- telefono,
- correo,
- empresa o entidad cuando aplica,
- estado.

### 10.3 Perfiles disponibles

- `APRENDIZ`
- `INSTRUCTOR`
- `VISITANTE`
- `FUNCIONARIO`

### 10.4 Registro de visitante

1. Ingresar al modulo `Visitantes`.
2. Completar el formulario.
3. Seleccionar el perfil.
4. Si el perfil es `VISITANTE`, diligenciar empresa o entidad si aplica.
5. Guardar el registro.

### 10.5 Consulta y actualizacion

La tabla permite:

- buscar visitantes,
- editar informacion,
- consultar codigo y documento,
- verificar el estado,
- inhabilitar segun permisos.

### 10.6 Restricciones por rol

- `ADMINISTRADOR` y `COORDINADOR`: pueden inhabilitar visitantes.
- `GUARDA_SEGURIDAD`: puede registrar, consultar y actualizar, pero no inhabilitar.

### 10.7 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Visitantes]`

`[Insertar aqui pantallazo del formulario de registro de visitante]`

## 11. Modulo de equipos

### 11.1 Finalidad

Registrar equipos asociados a un visitante para apoyar el control de ingreso con
objetos tecnologicos u otros elementos autorizados.

### 11.2 Informacion registrada

- visitante asociado,
- tipo de equipo,
- marca,
- modelo,
- serial,
- color,
- observaciones,
- estado.

### 11.3 Procedimiento de registro

1. Ingresar al modulo `Equipos`.
2. Indicar el codigo o documento del visitante.
3. Completar los datos del equipo.
4. Guardar el registro.

### 11.4 Consulta y actualizacion

La tabla permite revisar:

- serial,
- tipo,
- visitante asociado,
- estado,
- acciones de actualizacion o inhabilitacion segun rol.

### 11.5 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Equipos]`

## 12. Modulo de vehiculos

### 12.1 Finalidad

Registrar vehiculos asociados a un visitante para el control de ingreso cuando
la persona accede con medio de transporte identificado.

### 12.2 Informacion registrada

- visitante asociado,
- tipo de vehiculo,
- placa o serial,
- marca,
- modelo,
- color,
- observaciones,
- estado.

### 12.3 Consideracion especial para bicicletas

Cuando el tipo de vehiculo es `BICICLETA`, el sistema reutiliza el campo de
placa para almacenar el serial, adaptando el texto mostrado al usuario.

### 12.4 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Vehiculos]`

`[Insertar aqui pantallazo del caso especial de bicicleta con serial]`

## 13. Modulo de ingresos

### 13.1 Finalidad del modulo

Es el modulo operativo principal del sistema. Permite registrar entradas y
salidas de visitantes.

### 13.2 Tipos de ingreso disponibles

- `PEATONAL`
- `CON_EQUIPO`
- `CON_VEHICULO`

### 13.3 Proceso de registro de ingreso

1. Ingresar al modulo `Ingresos`.
2. Digitar el codigo o documento del visitante.
3. Seleccionar el tipo de ingreso.
4. Si aplica, seleccionar el equipo o vehiculo asociado.
5. Registrar el motivo de visita.
6. Registrar observaciones si es necesario.
7. Guardar el ingreso.

### 13.4 Proceso de cierre de salida

1. Ubicar el ingreso activo en la tabla.
2. Seleccionar la accion `Cerrar salida`.
3. Confirmar la accion si aplica.
4. El sistema cambiara el estado a `FINALIZADO`.

### 13.5 Validaciones importantes

- no se permite un segundo ingreso activo para el mismo visitante,
- no se permite usar un equipo o vehiculo que no pertenezca al visitante,
- el visitante debe estar activo para registrar un ingreso.

### 13.6 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Ingresos]`

`[Insertar aqui pantallazo del formulario de registro de ingreso]`

`[Insertar aqui pantallazo de la tabla con la accion Cerrar salida]`

## 14. Modulo de reportes

### 14.1 Acceso

Disponible para:

- `ADMINISTRADOR`
- `COORDINADOR`

### 14.2 Reportes disponibles

- reporte de ingresos,
- reporte de visitantes,
- reporte de equipos,
- reporte de vehiculos,
- reporte estadistico general.

### 14.3 Procedimiento general

1. Ingresar al modulo `Reportes`.
2. Seleccionar el tipo de reporte.
3. Aplicar filtros si es necesario.
4. Generar el PDF.
5. Revisar, guardar o imprimir el documento.

### 14.4 Utilidad de los reportes

Los reportes permiten:

- hacer seguimiento a visitantes e ingresos,
- consolidar informacion operativa,
- presentar soportes institucionales,
- consultar estadisticas basicas.

### 14.5 Espacios para pantallazos

`[Insertar aqui pantallazo del modulo Reportes]`

`[Insertar aqui pantallazo de la generacion de un reporte PDF]`

## 15. Generacion y uso del carnet

### 15.1 Descripcion

El sistema permite generar el carnet institucional del usuario en formato PDF.

### 15.2 Contenido del carnet

- logo del sistema,
- foto del usuario,
- nombre completo,
- rol,
- documento,
- correo,
- telefono,
- estado,
- codigo QR.

### 15.3 Formas de generacion

- desde el modulo `Perfil`, para el propio usuario,
- desde el modulo `Usuarios`, para el administrador.

### 15.4 Espacios para pantallazos

`[Insertar aqui pantallazo del carnet generado]`

## 16. Mensajes comunes del sistema

### 16.1 Mensajes de confirmacion

Ejemplos:

- registro exitoso,
- actualizacion exitosa,
- usuario o visitante inhabilitado,
- salida cerrada correctamente,
- carnet descargado.

### 16.2 Mensajes de error o validacion

Ejemplos:

- credenciales incorrectas,
- contrasenas no coinciden,
- documento ya registrado,
- visitante ya tiene un ingreso activo,
- no existe equipo o vehiculo asociado,
- no fue posible generar el carnet.

### 16.3 Recomendacion

El usuario debe leer siempre el mensaje mostrado por el sistema antes de volver
a intentar la operacion.

## 17. Buenas practicas de uso

- revisar la informacion antes de guardar,
- no compartir credenciales,
- mantener actualizada la foto de perfil,
- registrar correctamente los estados activos e inactivos,
- validar siempre el visitante antes de registrar el ingreso,
- usar reportes como soporte de seguimiento,
- cerrar las salidas oportunamente.

## 18. Solucion de problemas frecuentes

### 18.1 No puedo iniciar sesion

Verificar:

- correo correcto,
- contrasena correcta,
- usuario activo.

### 18.2 No aparece una foto

Verificar:

- que la imagen se haya guardado correctamente,
- que el navegador no este usando una version antigua en cache,
- que el perfil se haya actualizado con exito.

### 18.3 No se puede generar el carnet

Verificar:

- que Python este instalado,
- que las dependencias del modulo complementario esten instaladas,
- que el sistema tenga acceso a la carpeta de salida.

### 18.4 No puedo inhabilitar un registro

Verificar:

- si el rol del usuario tiene permiso para esa accion,
- si el registro ya se encuentra inactivo.

## 19. Recomendaciones para insertar pantallazos en este documento

Para enriquecer este manual se recomienda anexar capturas reales del sistema.

### 19.1 Reglas sugeridas para los pantallazos

- usar capturas nítidas,
- mostrar la ventana completa cuando sea posible,
- resaltar botones o campos importantes si se desea,
- mantener el mismo tamaño visual para todas las capturas,
- ubicar cada imagen inmediatamente debajo del marcador correspondiente.

### 19.2 Orden sugerido de capturas

1. Login
2. Registro publico de usuario
3. Panel principal
4. Perfil
5. Usuarios
6. Visitantes
7. Equipos
8. Vehiculos
9. Ingresos
10. Reportes
11. Carnet generado

### 19.3 Formato recomendado si se pasa a Word o PDF

- una imagen por subseccion clave,
- titulo breve debajo de la imagen,
- numeracion tipo `Figura 1`, `Figura 2`, etc.,
- incluir descripcion corta de lo que muestra el pantallazo.

Ejemplo de formato:

- `Figura 1. Pantalla de inicio de sesion del sistema.`
- `Figura 2. Modulo de visitantes con formulario y tabla de consulta.`

## 20. Conclusiones

El manual de usuario del sistema Biometric Access constituye una guia practica
para la operacion cotidiana del software. Su objetivo es facilitar la adopcion
del sistema por parte de los distintos roles institucionales y servir como
material de consulta para resolver dudas frecuentes durante el uso.

La incorporacion de pantallazos reales en los espacios marcados permitira que
el documento sea aun mas claro, visual y util para capacitaciones, soporte y
entrega formal del proyecto.

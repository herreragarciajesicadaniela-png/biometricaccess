# Despliegue En Railway

## 1. Requisitos previos
- Tener una cuenta de GitHub.
- Tener una cuenta de Railway creada con GitHub.
- Tener el proyecto subido a un repositorio.

## 2. Crear cuenta en Railway
1. Ir a https://railway.com/
2. Pulsar `Login`.
3. Elegir `Continue with GitHub`.
4. Autorizar Railway sobre la cuenta.

## 3. Subir el proyecto a GitHub
Si el proyecto aun no esta en GitHub, ejecutar en terminal:

```bash
git init
git add .
git commit -m "Preparacion para Railway"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/TU_REPOSITORIO.git
git push -u origin main
```

## 4. Crear proyecto en Railway
1. Entrar al panel de Railway.
2. Pulsar `New Project`.
3. Elegir `Deploy from GitHub repo`.
4. Seleccionar el repositorio `biometricaccess`.

## 5. Crear la base de datos MySQL
1. Dentro del proyecto, pulsar `New`.
2. Elegir `Database`.
3. Seleccionar `MySQL`.
4. Esperar a que Railway cree el servicio.

## 6. Variables para el servicio web
En el servicio de la aplicacion, definir estas variables si Railway no las enlaza automaticamente:

- `MYSQLHOST`
- `MYSQLPORT`
- `MYSQLDATABASE`
- `MYSQLUSER`
- `MYSQLPASSWORD`

Tambien conviene definir:

- `MAIL_HOST`
- `MAIL_PORT`
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `APP_MAIL_FROM`
- `APP_STORAGE_ROOT`
- `APP_CARNET_ENABLED`
- `APP_PYTHON_COMMAND`

## 7. Valores recomendados en Railway
Para un primer despliegue:

- `APP_STORAGE_ROOT=/data/uploads`
- `APP_CARNET_ENABLED=false`

Esto permite subir el sistema sin depender todavia del modulo Python del carnet.

## 8. Crear volumen persistente
1. Abrir el servicio web en Railway.
2. Ir a la seccion `Volumes`.
3. Crear un volumen.
4. Montarlo en `/data`.

Con esto el sistema guardara archivos en:
- `/data/uploads/usuarios`
- `/data/uploads/carnets`

## 9. Despliegue
1. Una vez conectado el repo, Railway hara el build automaticamente.
2. Si todo sale bien, publicara una URL.
3. Entrar a la URL y probar el login.

## 10. Base de datos inicial
El proyecto trae:
- `schema.sql`: crea la estructura principal
- `data.sql`: crea roles base y un admin inicial

Usuario inicial esperado:
- correo: `admin@biometricaccess.com`
- clave: `12345`

## 11. Modulo de carnet
El carnet usa Python. En Railway hay dos rutas:

### Opcion simple
Desplegar primero con:
- `APP_CARNET_ENABLED=false`

### Opcion avanzada
Crear un `Dockerfile` con Java + Python e instalar dependencias del modulo:
- `Pillow`
- `PyMySQL`
- `qrcode`

## 12. Correo SMTP
Si se quiere usar el modulo de correos, configurar:

- `MAIL_HOST=smtp.gmail.com`
- `MAIL_PORT=587`
- `MAIL_USERNAME=tu_correo`
- `MAIL_PASSWORD=tu_app_password`
- `APP_MAIL_FROM=tu_correo`

## 13. Verificacion posterior al despliegue
Probar:
- login
- panel principal
- modulo usuarios
- modulo visitantes
- modulo ingresos
- reportes PDF
- carga de foto

## 14. Recomendacion final
Primera fase en Railway:
- Spring Boot
- MySQL
- volumen persistente
- correos si ya tienes SMTP listo
- carnet desactivado

Segunda fase:
- agregar `Dockerfile`
- habilitar Python
- activar carnet en nube

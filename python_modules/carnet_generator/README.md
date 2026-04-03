# Generador de Carnets

Modulo complementario en Python para generar carnets institucionales de los
usuarios registrados en `biometric_access`.

## Donde queda

- Codigo: [python_modules/carnet_generator](C:/xampp/htdocs/biometricaccess/python_modules/carnet_generator)
- Salida de carnets: [uploads/carnets](C:/xampp/htdocs/biometricaccess/uploads/carnets)

## Que genera

Por cada usuario genera:

- Un carnet en `PNG`
- Un carnet en `PDF`

El diseno incluye:

- Logo del sistema
- Foto del usuario
- Nombre completo
- Rol
- Documento
- Correo institucional
- Telefono
- Estado
- Fecha de emision
- Codigo QR con datos del usuario

## Requisitos

Instala Python 3.11 o superior y luego las dependencias:

```powershell
cd C:\xampp\htdocs\biometricaccess\python_modules\carnet_generator
python -m pip install -r requirements.txt
```

## Uso

Generar por correo:

```powershell
python main.py --email admin@biometricaccess.com
```

Generar por documento:

```powershell
python main.py --documento 100000001
```

Generar por id:

```powershell
python main.py --id 1
```

Generar todos los usuarios:

```powershell
python main.py --all
```

Cambiar carpeta de salida:

```powershell
python main.py --all --output C:\xampp\htdocs\biometricaccess\uploads\carnets
```

## Nota

El script toma la configuracion de base de datos desde:

- `src/main/resources/application.properties`

Asi evita duplicar credenciales dentro del modulo Python.

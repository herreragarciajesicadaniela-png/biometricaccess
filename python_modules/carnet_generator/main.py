from __future__ import annotations

import argparse
import json
import os
import re
import sys
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path
from typing import Iterable

try:
    import pymysql
    import qrcode
    from PIL import Image, ImageDraw, ImageFont, ImageOps
except ImportError as exc:  # pragma: no cover
    raise SystemExit(
        "Faltan dependencias. Ejecuta 'python -m pip install -r requirements.txt' "
        "dentro de python_modules/carnet_generator."
    ) from exc


ROOT_DIR = Path(__file__).resolve().parents[2]
APP_PROPERTIES = ROOT_DIR / "src" / "main" / "resources" / "application.properties"
LOGO_PATH = ROOT_DIR / "src" / "main" / "resources" / "static" / "img" / "logo.png"
DEFAULT_OUTPUT_DIR = ROOT_DIR / "uploads" / "carnets"
STORAGE_ROOT = Path(os.getenv("APP_STORAGE_ROOT", str(ROOT_DIR / "uploads"))).resolve()
WINDOWS_FONT_DIR = Path("C:/Windows/Fonts")
LINUX_FONT_DIR = Path("/usr/share/fonts/truetype/dejavu")


@dataclass
class DatabaseConfig:
    host: str
    port: int
    database: str
    username: str
    password: str


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Genera carnets institucionales en PNG y PDF para usuarios del sistema."
    )
    group = parser.add_mutually_exclusive_group(required=True)
    group.add_argument("--id", type=int, help="Id del usuario")
    group.add_argument("--email", help="Correo del usuario")
    group.add_argument("--documento", help="Numero de documento del usuario")
    group.add_argument("--all", action="store_true", help="Generar carnet para todos los usuarios")
    parser.add_argument(
        "--output",
        default=str(DEFAULT_OUTPUT_DIR),
        help="Carpeta donde se guardaran los carnets generados",
    )
    return parser.parse_args()


def load_database_config() -> DatabaseConfig:
    env_host = os.getenv("MYSQLHOST") or os.getenv("DB_HOST")
    env_port = os.getenv("MYSQLPORT") or os.getenv("DB_PORT")
    env_database = os.getenv("MYSQLDATABASE") or os.getenv("DB_NAME")
    env_username = os.getenv("MYSQLUSER") or os.getenv("DB_USERNAME")
    env_password = os.getenv("MYSQLPASSWORD") or os.getenv("DB_PASSWORD")

    if env_host and env_database and env_username is not None and env_password is not None:
        return DatabaseConfig(
            host=env_host,
            port=int(env_port or 3306),
            database=env_database,
            username=env_username,
            password=env_password,
        )

    if not APP_PROPERTIES.exists():
        raise SystemExit(f"No se encontro el archivo de configuracion: {APP_PROPERTIES}")

    values: dict[str, str] = {}
    for line in APP_PROPERTIES.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        values[key.strip()] = value.strip()

    jdbc_url = values.get("spring.datasource.url", "")
    match = re.match(r"jdbc:mysql://([^:/]+)(?::(\d+))?/([^?]+)", jdbc_url)
    if not match:
        raise SystemExit("No fue posible interpretar spring.datasource.url.")

    host = match.group(1)
    port = int(match.group(2) or 3306)
    database = match.group(3)

    return DatabaseConfig(
        host=host,
        port=port,
        database=database,
        username=values.get("spring.datasource.username", ""),
        password=values.get("spring.datasource.password", ""),
    )


def connect_db(config: DatabaseConfig):
    return pymysql.connect(
        host=config.host,
        port=config.port,
        user=config.username,
        password=config.password,
        database=config.database,
        cursorclass=pymysql.cursors.DictCursor,
    )


def fetch_users(args: argparse.Namespace) -> list[dict]:
    config = load_database_config()
    query = """
        SELECT
            u.id_usuario AS id,
            u.tipo_documento AS tipo_documento,
            u.numero_documento AS numero_documento,
            u.nombres AS nombres,
            u.apellidos AS apellidos,
            u.email AS email,
            u.telefono AS telefono,
            u.foto_url AS foto_url,
            u.estado AS estado,
            u.fecha_creacion AS fecha_creacion,
            r.nombre AS rol
        FROM usuarios u
        INNER JOIN roles r ON r.id_rol = u.id_rol
    """
    params: list = []
    if args.id is not None:
        query += " WHERE u.id_usuario = %s"
        params.append(args.id)
    elif args.email:
        query += " WHERE u.email = %s"
        params.append(args.email)
    elif args.documento:
        query += " WHERE u.numero_documento = %s"
        params.append(args.documento)

    query += " ORDER BY u.id_usuario"

    with connect_db(config) as connection:
        with connection.cursor() as cursor:
            cursor.execute(query, params)
            return list(cursor.fetchall())


def find_font(candidates: Iterable[tuple[str, int]]) -> dict[str, ImageFont.FreeTypeFont | ImageFont.ImageFont]:
    fonts: dict[str, ImageFont.FreeTypeFont | ImageFont.ImageFont] = {}
    font_directories = [WINDOWS_FONT_DIR, LINUX_FONT_DIR]
    preferred_files = {
        "title": ["segoeuib.ttf", "DejaVuSans-Bold.ttf"],
        "subtitle": ["segoeui.ttf", "DejaVuSans.ttf"],
        "body": ["segoeui.ttf", "DejaVuSans.ttf"],
        "small": ["segoeui.ttf", "DejaVuSans.ttf"],
        "tiny": ["segoeui.ttf", "DejaVuSans.ttf"],
        "badge": ["segoeuib.ttf", "DejaVuSans-Bold.ttf"],
    }

    for key, size in candidates:
        font_file = None
        for directory in font_directories:
            for filename in preferred_files[key]:
                candidate_path = directory / filename
                if candidate_path.exists():
                    font_file = candidate_path
                    break
            if font_file is not None:
                break

        if font_file is not None:
            fonts[key] = ImageFont.truetype(str(font_file), size=size)
        else:
            fonts[key] = ImageFont.load_default()
    return fonts


def sanitize_filename(value: str) -> str:
    clean = re.sub(r"[^a-zA-Z0-9_-]+", "_", value.strip())
    return clean.strip("_") or "usuario"


def resolve_photo_path(foto_url: str | None) -> Path | None:
    if not foto_url:
        return None

    normalized = foto_url.strip()
    relative_parts = [part for part in normalized.strip("/").split("/") if part]
    if not relative_parts:
        return None

    candidates: list[Path] = []

    if relative_parts[0] == "uploads":
        upload_relative = Path(*relative_parts[1:]) if len(relative_parts) > 1 else Path()
        candidates.append(STORAGE_ROOT / upload_relative)

    candidates.append(ROOT_DIR / Path(*relative_parts))
    candidates.append(ROOT_DIR / "src" / "main" / "resources" / "static" / Path(*relative_parts))

    for candidate in candidates:
        if candidate.exists():
            return candidate
    return None


def create_qr_image(user: dict) -> Image.Image:
    payload = json.dumps(
        {
            "id": user["id"],
            "nombre": f"{user['nombres']} {user['apellidos']}",
            "rol": user["rol"],
            "documento": user["numero_documento"],
            "correo": user["email"],
            "estado": user["estado"],
        },
        ensure_ascii=False,
    )
    qr = qrcode.QRCode(box_size=8, border=1)
    qr.add_data(payload)
    qr.make(fit=True)
    return qr.make_image(fill_color="black", back_color="white").convert("RGB")


def fit_font(draw: ImageDraw.ImageDraw, text: str, font_path: Path | None, start_size: int, min_size: int, max_width: int):
    for size in range(start_size, min_size - 1, -1):
        if font_path and font_path.exists():
            font = ImageFont.truetype(str(font_path), size=size)
        else:
            font = ImageFont.load_default()
        if draw.textbbox((0, 0), text, font=font)[2] <= max_width:
            return font
    return ImageFont.load_default() if not (font_path and font_path.exists()) else ImageFont.truetype(str(font_path), size=min_size)


def wrap_text(draw: ImageDraw.ImageDraw, text: str, font, max_width: int) -> list[str]:
    words = str(text).split()
    if not words:
        return [""]

    lines: list[str] = []
    current = words[0]
    for word in words[1:]:
        test = current + " " + word
        if draw.textbbox((0, 0), test, font=font)[2] <= max_width:
            current = test
        else:
            lines.append(current)
            current = word
    lines.append(current)
    return lines


def draw_card(user: dict) -> Image.Image:
    width, height = 1180, 720
    canvas = Image.new("RGB", (width, height), "#f4f8fc")
    draw = ImageDraw.Draw(canvas)
    body_font_path = next((path for path in [
        WINDOWS_FONT_DIR / "segoeui.ttf",
        LINUX_FONT_DIR / "DejaVuSans.ttf"
    ] if path.exists()), None)
    title_font_path = next((path for path in [
        WINDOWS_FONT_DIR / "segoeuib.ttf",
        LINUX_FONT_DIR / "DejaVuSans-Bold.ttf"
    ] if path.exists()), None)
    fonts = find_font(
        [
            ("title", 38),
            ("subtitle", 20),
            ("body", 20),
            ("small", 16),
            ("tiny", 15),
            ("badge", 18),
        ]
    )

    draw.rounded_rectangle((36, 36, width - 36, height - 36), radius=34, fill="white", outline="#dbe7f3", width=3)
    draw.rounded_rectangle((36, 36, width - 36, 210), radius=34, fill="#0c5dac")
    draw.polygon([(890, 36), (1144, 36), (1144, 260)], fill="#1a7bd8")
    draw.ellipse((940, 52, 1098, 210), fill="#f0f6fd")
    draw.ellipse((965, 78, 1072, 185), fill="#dbe9f8")

    if LOGO_PATH.exists():
        logo = Image.open(LOGO_PATH).convert("RGBA")
        logo = ImageOps.contain(logo, (124, 124))
        canvas.paste(logo, (74, 60), logo)

    draw.text((230, 68), "Biometric Access", fill="white", font=fonts["title"])
    draw.text((232, 126), "Carnet institucional de acceso", fill="#d8ebff", font=fonts["subtitle"])
    draw.text((232, 160), "Centro de formacion SENA", fill="#d8ebff", font=fonts["subtitle"])

    badge_text = user["rol"].replace("_", " ")
    badge_width = draw.textbbox((0, 0), badge_text, font=fonts["badge"])[2] + 48
    badge_x = width - badge_width - 86
    draw.rounded_rectangle((badge_x, 244, badge_x + badge_width, 290), radius=20, fill="#e8f3ff")
    draw.text((badge_x + 24, 254), badge_text, fill="#0f4f90", font=fonts["badge"])

    photo_area = (82, 276, 392, 630)
    draw.rounded_rectangle(photo_area, radius=28, fill="#edf4fb", outline="#d9e8f6", width=2)
    photo_path = resolve_photo_path(user.get("foto_url"))
    if photo_path and photo_path.exists():
        photo = Image.open(photo_path).convert("RGB")
        photo = ImageOps.fit(photo, (270, 310), method=Image.Resampling.LANCZOS)
        mask = Image.new("L", (270, 310), 0)
        mask_draw = ImageDraw.Draw(mask)
        mask_draw.rounded_rectangle((0, 0, 270, 310), radius=24, fill=255)
        canvas.paste(photo, (102, 296), mask)
    else:
        draw.rounded_rectangle((102, 296, 372, 606), radius=24, fill="#dfeaf6")
        initials = f"{(user['nombres'] or 'U')[0]}{(user['apellidos'] or 'S')[0]}".upper()
        initials_bbox = draw.textbbox((0, 0), initials, font=fonts["title"])
        initials_width = initials_bbox[2] - initials_bbox[0]
        initials_height = initials_bbox[3] - initials_bbox[1]
        draw.text(
            (237 - initials_width / 2, 451 - initials_height / 2),
            initials,
            fill="#5e7fa0",
            font=fonts["title"],
        )

    full_name = f"{user['nombres']} {user['apellidos']}"
    name_font = fit_font(draw, full_name, title_font_path, 38, 26, 430)
    draw.text((436, 324), full_name, fill="#16385f", font=name_font)
    draw.text((438, 382), "Informacion del usuario", fill="#3a76b6", font=fonts["subtitle"])

    info_y = 420
    label_color = "#55718f"
    value_color = "#183654"
    row_gap = 32
    info_rows = [
        ("Documento", f"{user['tipo_documento']} {user['numero_documento']}"),
        ("Correo", user["email"]),
        ("Telefono", user.get("telefono") or "No registrado"),
        ("Estado", user["estado"]),
        ("Emision", datetime.now().strftime("%d/%m/%Y %H:%M")),
    ]

    for label, value in info_rows:
        draw.text((438, info_y), label, fill=label_color, font=fonts["small"])
        if label == "Correo":
            email_font = fit_font(draw, str(value), body_font_path, 18, 14, 240)
            email_lines = wrap_text(draw, str(value), email_font, 240)[:2]
            current_y = info_y
            for line in email_lines:
                draw.text((620, current_y), line, fill=value_color, font=email_font)
                current_y += 20
            info_y += 38
        else:
            value_font = fit_font(draw, str(value), body_font_path, 20, 16, 240)
            draw.text((620, info_y), str(value), fill=value_color, font=value_font)
            info_y += row_gap

    qr_image = create_qr_image(user)
    qr_image = qr_image.resize((176, 176), Image.Resampling.NEAREST)
    qr_x, qr_y = 936, 466
    draw.rounded_rectangle((qr_x - 12, qr_y - 12, qr_x + 188, qr_y + 188), radius=24, fill="#ffffff", outline="#dbe7f3")
    canvas.paste(qr_image, (qr_x, qr_y))
    draw.text((908, 660), "Validacion rapida", fill="#4b6683", font=fonts["small"])

    draw.line((438, 600, 850, 600), fill="#d6e4f2", width=3)
    draw.text((438, 622), "Uso exclusivo para identificacion institucional.", fill="#7a8fa5", font=fonts["tiny"])
    draw.text((438, 644), "Este carnet fue generado por el modulo complementario en Python.", fill="#7a8fa5", font=fonts["tiny"])
    return canvas


def save_card_files(user: dict, image: Image.Image, output_dir: Path) -> tuple[Path, Path]:
    output_dir.mkdir(parents=True, exist_ok=True)
    base_name = sanitize_filename(f"{user['numero_documento']}_{user['nombres']}_{user['apellidos']}")
    png_path = output_dir / f"carnet_{base_name}.png"
    pdf_path = output_dir / f"carnet_{base_name}.pdf"

    image.save(png_path, format="PNG")
    image.convert("RGB").save(pdf_path, format="PDF", resolution=300.0)
    return png_path, pdf_path


def main() -> int:
    args = parse_args()
    output_dir = Path(args.output).resolve()
    users = fetch_users(args)

    if not users:
        print("No se encontraron usuarios con el criterio indicado.")
        return 1

    print(f"Generando {len(users)} carnet(s) en: {output_dir}")
    for user in users:
        card = draw_card(user)
        png_path, pdf_path = save_card_files(user, card, output_dir)
        print(f"- {user['nombres']} {user['apellidos']}:")
        print(f"  PNG: {png_path}")
        print(f"  PDF: {pdf_path}")

    return 0


if __name__ == "__main__":
    sys.exit(main())

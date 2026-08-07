import argparse
import hashlib
import json
import os
import re
import shutil
import tempfile
import zipfile
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple


ROOT_DIR = Path(__file__).resolve().parent
CONFIG_PATH = ROOT_DIR / "rp_config.json"
SHA1_OUTPUT_NAMES = {"sha1", "sha1hex"}
IMAGE_FILE_EXTENSIONS = {
    ".bmp",
    ".gif",
    ".jpeg",
    ".jpg",
    ".png",
    ".tga",
    ".webp",
}
IMAGE_FILE_WARNING_KB = 100
IMAGE_FILE_WARNING_BYTES = IMAGE_FILE_WARNING_KB * 1024
OTHER_FILE_WARNING_MB = 1
OTHER_FILE_WARNING_BYTES = OTHER_FILE_WARNING_MB * 1024 * 1024
CIT_ITEM_ALIASES = {
    # Legacy Bukkit Material.SEEDS / id 295 is wheat_seeds in the client item registry.
    "SEEDS": "wheat_seeds",
}


@dataclass
class Config:
    project_name: str
    project_version: str
    input_dir: Path
    output_dir: Path
    output_name: Optional[str]
    nbt_key: str
    default_type: str
    exact_types: Dict[str, str]
    keyword_types: Dict[str, str]
    cit_entries: Dict[str, Dict[str, Any]]
    no_cit_items: set

    @property
    def output_zip(self) -> Path:
        output_name = self.output_name or f"{self.project_name}-rp-{self.project_version}.zip"
        if output_name.lower() in SHA1_OUTPUT_NAMES:
            output_name = f"{self.project_name}-rp-{self.project_version}.zip"
        if not output_name.endswith(".zip"):
            output_name = f"{output_name}.zip"
        return self.output_dir / output_name

    @property
    def should_hash_output_name(self) -> bool:
        return bool(self.output_name and self.output_name.lower() in SHA1_OUTPUT_NAMES)

    @classmethod
    def load(cls, path: Path) -> "Config":
        path = path.resolve()
        if not path.exists():
            raise FileNotFoundError(f"Config file was not found: {path}")

        with path.open("r", encoding="utf-8") as f:
            raw = json.load(f)

        general = raw.get("general", {})
        paths = raw.get("paths", {})
        exact_types = raw.get("exact_types", {})
        keyword_types = raw.get("keyword_types", {})
        cit_entries = raw.get("cit_entries", {})
        no_cit_items = raw.get("no_cit_items", [])

        project_name = str(
            os.environ.get("RP_PROJECT_NAME", general.get("project_name", "ResourcePack"))
        )
        project_version = str(
            os.environ.get("RP_PROJECT_VERSION", general.get("project_version", "1.0.0"))
        )
        nbt_key = str(os.environ.get("RP_NBT_KEY", general.get("nbt_key", "custom")))
        default_type = str(
            os.environ.get("RP_DEFAULT_TYPE", general.get("default_type", "CLAY_BALL"))
        ).upper()

        config_dir = path.parent
        input_dir = resolve_path(
            os.environ.get("RP_INPUT_DIR", paths.get("input_dir", "resourcepack")),
            config_dir,
        )
        output_dir = resolve_path(
            os.environ.get("RP_OUTPUT_DIR", paths.get("output_dir", "build/resourcepack")),
            config_dir,
        )
        output_name = os.environ.get("RP_OUTPUT_NAME", paths.get("output_name"))
        if output_name is not None:
            output_name = str(output_name)

        normalized_exact = {
            str(name).lower(): str(item_type).upper()
            for name, item_type in exact_types.items()
        }
        normalized_keywords = {
            str(keyword).lower(): str(item_type).upper()
            for keyword, item_type in keyword_types.items()
        }
        normalized_cit_entries = {
            str(name).lower(): value
            for name, value in cit_entries.items()
            if isinstance(value, dict)
        }
        normalized_no_cit_items = {
            str(name).lower()
            for name in no_cit_items
            if str(name).strip()
        }

        return cls(
            project_name=project_name,
            project_version=project_version,
            input_dir=input_dir,
            output_dir=output_dir,
            output_name=output_name,
            nbt_key=nbt_key,
            default_type=default_type,
            exact_types=normalized_exact,
            keyword_types=normalized_keywords,
            cit_entries=normalized_cit_entries,
            no_cit_items=normalized_no_cit_items,
        )

    def apply_overrides(
        self,
        project_name: Optional[str] = None,
        project_version: Optional[str] = None,
        input_dir: Optional[Path] = None,
        output_dir: Optional[Path] = None,
        output_name: Optional[str] = None,
    ) -> None:
        if project_name:
            self.project_name = project_name
        if project_version:
            self.project_version = project_version
        if input_dir:
            self.input_dir = input_dir
        if output_dir:
            self.output_dir = output_dir
        if output_name:
            self.output_name = output_name


def resolve_path(value: Any, base_dir: Path) -> Path:
    path = Path(str(value)).expanduser()
    if path.is_absolute():
        return path
    return (base_dir / path).resolve()


class PackBuilder:
    def __init__(self, config: Config) -> None:
        self.config = config

    def build(self) -> None:
        in_minecraft_dir = self.config.input_dir / "assets" / "minecraft"
        if not in_minecraft_dir.exists():
            raise FileNotFoundError(
                f"assets/minecraft directory was not found: {in_minecraft_dir}. "
                "Make sure resourcepack/assets is committed and the configured input_dir "
                "points to the resource pack root."
            )

        self.config.output_zip.parent.mkdir(parents=True, exist_ok=True)

        with tempfile.TemporaryDirectory(
            prefix=f"{self.config.project_name}-rp-bundler-"
        ) as tmp:
            temp_dir = Path(tmp)
            out_minecraft_dir = temp_dir / "assets" / "minecraft"

            self._process_cit(in_minecraft_dir, out_minecraft_dir)
            self._copy_mcpatcher_non_cit_assets(in_minecraft_dir, out_minecraft_dir)
            self._copy_model_files(in_minecraft_dir, out_minecraft_dir)
            self._copy_standard_minecraft_assets(in_minecraft_dir, out_minecraft_dir)
            self._copy_extra_asset_namespaces(temp_dir)
            self._copy_root_pack_files(temp_dir)
            self._write_zip(temp_dir)

        if self.config.should_hash_output_name:
            self._rename_output_to_sha1()

        print(f"\nResource pack saved to: {self.config.output_zip}")

    def resolve_item_type(self, name: str) -> str:
        normalized_name = name.lower()

        if normalized_name in self.config.exact_types:
            return self.config.exact_types[normalized_name]

        for keyword, item_type in self.config.keyword_types.items():
            if keyword in normalized_name:
                return item_type

        return self.config.default_type

    def resolve_cit_item_name(self, item_type: str) -> str:
        normalized_item_type = item_type.upper()
        return CIT_ITEM_ALIASES.get(normalized_item_type, normalized_item_type)

    def resolve_cit_item_value(self, item_types: str) -> str:
        return " ".join(
            self.resolve_cit_item_name(item_type)
            for item_type in item_types.split()
            if item_type.strip()
        )

    def make_cit_base(self, name: str) -> Dict[str, str]:
        item_type = self.resolve_item_type(name)
        return {
            "type": "item",
            "matchItems": self.resolve_cit_item_value(item_type),
            "_textureItem": item_type.split()[0],
            f"nbt.{self.config.nbt_key}": f"pattern:{name}",
        }

    def make_cit_variants(self, texture_name: str) -> List[Tuple[str, Dict[str, str]]]:
        entry = self.config.cit_entries.get(texture_name.lower(), {})
        raw_match_names = entry.get("match_names", [texture_name])
        raw_items = entry.get("items")
        raw_nbt_key = entry.get("nbt_key")

        match_names = [
            str(match_name).strip()
            for match_name in raw_match_names
            if str(match_name).strip()
        ]
        if not match_names:
            match_names = [texture_name]

        if isinstance(raw_items, list):
            items_value = " ".join(
                str(item).upper() for item in raw_items if str(item).strip()
            )
        elif raw_items is None:
            items_value = None
        else:
            items_value = str(raw_items).upper()
        if items_value:
            items_value = self.resolve_cit_item_value(items_value)

        variants = []
        for match_name in match_names:
            props = self.make_cit_base(match_name)
            if raw_nbt_key:
                nbt_value = props.pop(f"nbt.{self.config.nbt_key}")
                props[f"nbt.{str(raw_nbt_key).strip()}"] = nbt_value
            if items_value:
                props["matchItems"] = items_value
                props["_textureItem"] = (
                    str(raw_items[0]).upper()
                    if isinstance(raw_items, list) and raw_items
                    else str(raw_items).upper()
                ).split()[0]
            variants.append((match_name, props))

        return variants

    def _process_cit(self, in_minecraft_dir: Path, out_minecraft_dir: Path) -> None:
        src_mcpatcher_root = in_minecraft_dir / "mcpatcher"
        if not src_mcpatcher_root.exists():
            return

        src_cit_root = src_mcpatcher_root / "cit"
        if not src_cit_root.exists():
            src_cit_root = src_mcpatcher_root

        dst_cit_root = out_minecraft_dir / "mcpatcher" / "cit"
        all_jsons = {
            f.relative_to(src_cit_root).with_suffix(""): f
            for f in self.find_files(src_cit_root, ".json")
        }

        for png in self.find_files(src_cit_root, ".png"):
            rel_path = png.relative_to(src_cit_root)
            rel_without_suffix = rel_path.with_suffix("")
            name = png.stem

            out_png = dst_cit_root / rel_path
            out_png.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(png, out_png)

            if name.lower() in self.config.no_cit_items:
                print(f'Skipping CIT properties for "{rel_path.as_posix()}"')
                continue

            model_json = all_jsons.get(rel_without_suffix)

            if model_json is not None:
                out_json = dst_cit_root / model_json.relative_to(src_cit_root)
                out_json.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(model_json, out_json)

            for match_name, base_props in self.make_cit_variants(name):
                if model_json is not None:
                    props = self.make_output_props(
                        base_props,
                        {"model": f"{name}.json"},
                    )
                    print(
                        f'Writing model properties for "{rel_path.as_posix()}"'
                        f' with match "{match_name}"'
                    )
                else:
                    props = self.make_output_props(
                        base_props,
                        {"texture": name},
                    )
                    print(
                        f'Writing texture properties for "{rel_path.as_posix()}"'
                        f' with match "{match_name}"'
                    )

                out_props = out_png.parent / f"{match_name}.properties"
                self.write_properties(props, out_props)

        self._copy_cit_non_png_files(src_cit_root, dst_cit_root)

    def _copy_model_files(self, in_minecraft_dir: Path, out_minecraft_dir: Path) -> None:
        src_models_root = in_minecraft_dir / "bedrock"
        if not src_models_root.exists():
            return

        dst_bedrock_root = out_minecraft_dir / "bedrock"
        sounds_root = in_minecraft_dir / "sounds"

        for model_file in self.find_files(src_models_root, ".model"):
            rel_path = model_file.relative_to(src_models_root)
            out_model = dst_bedrock_root / rel_path
            out_model.parent.mkdir(parents=True, exist_ok=True)

            sound_names = self.find_model_sound_names(model_file)
            if sound_names:
                self.write_model_with_sounds(
                    model_file,
                    out_model,
                    sounds_root,
                    sound_names,
                )
                print(
                    f'Packing model "{rel_path.as_posix()}" with sounds: '
                    f'{", ".join(sound_names)}'
                )
            else:
                shutil.copy2(model_file, out_model)
                print(f'Copying model "{rel_path.as_posix()}"')

        for src in sorted(src_models_root.rglob("*")):
            if not src.is_file() or src.suffix.lower() == ".model":
                continue

            rel_path = src.relative_to(src_models_root)
            out_file = dst_bedrock_root / rel_path
            out_file.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, out_file)

    @classmethod
    def find_model_sound_names(cls, model_file: Path) -> List[str]:
        try:
            with zipfile.ZipFile(model_file, "r") as archive:
                try:
                    animation_data = archive.read("model.animation")
                except KeyError:
                    return []
                animation = json.loads(animation_data)
        except (json.JSONDecodeError, zipfile.BadZipFile) as error:
            raise ValueError(f"Invalid model archive: {model_file}") from error

        unsupported_molang = re.search(
            rb"\b(?:ysm|eyelib)\.[A-Za-z0-9_]+|\bv\.[A-Za-z0-9_]+",
            animation_data,
        )
        if unsupported_molang:
            token = unsupported_molang.group(0).decode("ascii", errors="replace")
            raise ValueError(
                f'Model "{model_file}" contains unsupported Cristalix Molang '
                f'token "{token}". Run tools/fix_cristalix_model_molang.py '
                "for this model before building."
            )

        sound_names: List[str] = []
        animations = animation.get("animations", {})
        if not isinstance(animations, dict):
            return sound_names

        for animation_value in animations.values():
            if not isinstance(animation_value, dict):
                continue
            cls.collect_sound_effect_names(
                animation_value.get("sound_effects"),
                sound_names,
            )
        return sound_names

    @classmethod
    def collect_sound_effect_names(cls, value: Any, sound_names: List[str]) -> None:
        if isinstance(value, list):
            for item in value:
                cls.collect_sound_effect_names(item, sound_names)
            return
        if not isinstance(value, dict):
            return

        effect = value.get("effect")
        if isinstance(effect, str) and effect.strip():
            sound_name = effect.strip()
            if not sound_name.lower().endswith(".ogg"):
                sound_name = f"{sound_name}.ogg"
            if Path(sound_name).name != sound_name:
                raise ValueError(f"Model sound must be a filename: {sound_name}")
            if sound_name not in sound_names:
                sound_names.append(sound_name)

        for child in value.values():
            cls.collect_sound_effect_names(child, sound_names)

    @staticmethod
    def write_model_with_sounds(
        model_file: Path,
        out_model: Path,
        sounds_root: Path,
        sound_names: List[str],
    ) -> None:
        with zipfile.ZipFile(model_file, "r") as source_archive:
            source_entries = {
                entry.filename: entry
                for entry in source_archive.infolist()
                if not entry.is_dir()
            }
            sound_data: Dict[str, bytes] = {}
            for sound_name in sound_names:
                embedded_entry = source_entries.get(sound_name)
                if embedded_entry is not None:
                    sound_data[sound_name] = source_archive.read(embedded_entry)
                    continue

                sound_file = sounds_root / sound_name
                if not sound_file.is_file():
                    raise FileNotFoundError(
                        f'Model "{model_file}" references missing sound "{sound_name}"'
                    )
                sound_data[sound_name] = sound_file.read_bytes()

            with zipfile.ZipFile(
                out_model,
                "w",
                zipfile.ZIP_DEFLATED,
            ) as output_archive:
                # The client finishes scanning auxiliary files at model.png, so all
                # referenced sounds must be written before the primary texture.
                for sound_name in sound_names:
                    output_archive.writestr(sound_name, sound_data[sound_name])

                for entry in source_archive.infolist():
                    if entry.is_dir() or entry.filename in sound_data:
                        continue
                    output_archive.writestr(entry.filename, source_archive.read(entry))

    def _copy_cit_non_png_files(self, src_cit_root: Path, dst_cit_root: Path) -> None:
        for src in sorted(src_cit_root.rglob("*")):
            if not src.is_file() or src.suffix.lower() == ".png":
                continue

            rel_path = src.relative_to(src_cit_root)
            dst = dst_cit_root / rel_path
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst)

    def _copy_mcpatcher_non_cit_assets(
        self,
        in_minecraft_dir: Path,
        out_minecraft_dir: Path,
    ) -> None:
        src_root = in_minecraft_dir / "mcpatcher"
        if not src_root.exists():
            return

        dst_root = out_minecraft_dir / "mcpatcher"
        for src in src_root.iterdir():
            if src.name == "cit":
                continue

            dst = dst_root / src.name
            if src.is_dir():
                shutil.copytree(src, dst, dirs_exist_ok=True)
            elif src.is_file():
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst)

    def _copy_standard_minecraft_assets(
        self,
        in_minecraft_dir: Path,
        out_minecraft_dir: Path,
    ) -> None:
        excluded_dirs = {"mcpatcher", "bedrock"}

        for src in in_minecraft_dir.iterdir():
            dst = out_minecraft_dir / src.name

            if src.is_dir() and src.name in excluded_dirs:
                continue

            if src.is_dir():
                shutil.copytree(src, dst, dirs_exist_ok=True)
            elif src.is_file():
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst)

    def _copy_extra_asset_namespaces(self, temp_dir: Path) -> None:
        assets_dir = self.config.input_dir / "assets"
        if not assets_dir.exists():
            return

        out_assets_dir = temp_dir / "assets"
        for src in assets_dir.iterdir():
            if src.name == "minecraft":
                continue

            dst = out_assets_dir / src.name
            if src.is_dir():
                shutil.copytree(src, dst, dirs_exist_ok=True)
            elif src.is_file():
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst)

    def _copy_root_pack_files(self, temp_dir: Path) -> None:
        for extra in (
            "pack.mcmeta",
            "pack.png",
            "aliensimulator_simpleblocks_manifest.json",
        ):
            src = self.config.input_dir / extra
            if src.exists():
                shutil.copy2(src, temp_dir / extra)

    def _write_zip(self, temp_dir: Path) -> None:
        output_zip = self.config.output_zip
        fd, temporary_name = tempfile.mkstemp(
            prefix=f".{output_zip.name}.",
            suffix=".tmp",
            dir=output_zip.parent,
        )
        os.close(fd)
        temporary_zip = Path(temporary_name)

        try:
            with zipfile.ZipFile(temporary_zip, "w", zipfile.ZIP_DEFLATED) as zf:
                self.add_folder_to_zip(zf, temp_dir, arcname_base=temp_dir)

            self._validate_zip(temporary_zip)

            try:
                os.replace(temporary_zip, output_zip)
            except PermissionError as error:
                raise RuntimeError(
                    f'Cannot replace resource pack while Minecraft has it open: '
                    f'"{output_zip}". Close the game (or deselect the pack) and '
                    "run the builder again. The existing pack was left untouched."
                ) from error
        finally:
            temporary_zip.unlink(missing_ok=True)

    @staticmethod
    def _validate_zip(path: Path) -> None:
        with zipfile.ZipFile(path, "r") as zf:
            broken_entry = zf.testzip()
            if broken_entry is not None:
                raise RuntimeError(
                    f"Generated resource pack contains a broken ZIP entry: {broken_entry}"
                )
            if "pack.mcmeta" not in zf.namelist():
                raise RuntimeError("Generated resource pack does not contain pack.mcmeta")

    def _rename_output_to_sha1(self) -> None:
        current_zip = self.config.output_zip
        sha1_hex = self.sha1_file(current_zip)
        hashed_zip = self.config.output_dir / f"{sha1_hex}.zip"
        current_zip.replace(hashed_zip)
        self.config.output_name = hashed_zip.name

    @staticmethod
    def make_output_props(
        base_props: Dict[str, str],
        extra_props: Dict[str, str],
    ) -> Dict[str, str]:
        props = {
            "type": base_props["type"],
            "matchItems": base_props["matchItems"],
            **extra_props,
        }
        for key, value in base_props.items():
            if key not in props and not key.startswith("_"):
                props[key] = value
        return props

    @staticmethod
    def write_properties(props: Dict[str, str], path: Path) -> None:
        path.parent.mkdir(parents=True, exist_ok=True)

        lines = ["# Auto-generated\n"]
        for key, value in props.items():
            lines.append(f"{key}={value}\n")
        path.write_text("".join(lines), encoding="utf-8")

    @staticmethod
    def find_files(directory: Path, extension: str) -> List[Path]:
        if not directory.exists():
            return []
        return sorted(f for f in directory.rglob(f"*{extension}") if f.is_file())

    @classmethod
    def add_folder_to_zip(
        cls,
        zf: zipfile.ZipFile,
        folder: Path,
        arcname_base: Optional[Path] = None,
    ) -> None:
        base = arcname_base or folder.parent
        for file in sorted(folder.rglob("*")):
            if file.is_file():
                archive_path = file.relative_to(base).as_posix()
                file_size = file.stat().st_size
                cls._warn_if_oversized(archive_path, file_size)
                if file.suffix.lower() == ".model":
                    cls._warn_about_model_contents(file, archive_path)
                zf.write(file, archive_path)

    @classmethod
    def _warn_about_model_contents(
        cls,
        model_path: Path,
        archive_path: str,
    ) -> None:
        with zipfile.ZipFile(model_path, "r") as model:
            for entry in sorted(model.infolist(), key=lambda item: item.filename):
                if entry.is_dir():
                    continue
                nested_path = f"{archive_path}!/{entry.filename}"
                cls._warn_if_oversized(nested_path, entry.file_size)

    @staticmethod
    def _warn_if_oversized(display_path: str, file_size: int) -> None:
        extension = Path(display_path).suffix.lower()
        if extension in IMAGE_FILE_EXTENSIONS:
            limit = IMAGE_FILE_WARNING_BYTES
            limit_text = f"{IMAGE_FILE_WARNING_KB} KB"
            kind = "image"
        else:
            limit = OTHER_FILE_WARNING_BYTES
            limit_text = f"{OTHER_FILE_WARNING_MB} MB"
            kind = "file"

        if file_size <= limit:
            return

        if file_size >= 1024 * 1024:
            size_text = f"{file_size / (1024 * 1024):.2f} MB"
        else:
            size_text = f"{file_size / 1024:.1f} KB"

        print(
            f'WARNING: {kind} "{display_path}" is {size_text} '
            f"(larger than {limit_text})"
        )

    @staticmethod
    def sha1_file(path: Path) -> str:
        digest = hashlib.sha1()
        with path.open("rb") as f:
            for chunk in iter(lambda: f.read(1024 * 1024), b""):
                digest.update(chunk)
        return digest.hexdigest()


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Build the AlienSimulator resource pack.")
    parser.add_argument("--config", default=str(CONFIG_PATH), help="Path to rp_config.json.")
    parser.add_argument("--input-dir", help="Resource pack source directory.")
    parser.add_argument("--output-dir", help="Directory where the zip should be written.")
    parser.add_argument(
        "--output-name",
        help='Output zip filename. Use "sha1hex" to name it after the file SHA-1 hex.',
    )
    parser.add_argument("--name", help="Override project name.")
    parser.add_argument("--version", help="Override project version.")
    return parser.parse_args()



def main() -> None:
    args = parse_args()
    config_path = Path(args.config)
    config = Config.load(config_path)
    config_dir = config_path.resolve().parent
    config.apply_overrides(
        project_name=args.name,
        project_version=args.version,
        input_dir=resolve_path(args.input_dir, config_dir) if args.input_dir else None,
        output_dir=resolve_path(args.output_dir, config_dir) if args.output_dir else None,
        output_name=args.output_name,
    )
    builder = PackBuilder(config)
    builder.build()


if __name__ == "__main__":
    main()


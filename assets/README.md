# SCP Assets

Resource pack asset builder for SCP.

## Structure

- `builder.py` - builds the resource pack zip from `resourcepack/`.
- `rp_config.json` - project name, version, NBT key, output paths, CIT item mapping.
- `resourcepack/` - source resource pack files.
- `storage/` - storage payloads deployed alongside the resource pack (mirrors the
  live storage layout, so existing `storage.c7x.dev` URLs keep resolving).

## Build

```bash
python builder.py
```

The default output is written to `build/resourcepack/SCP-rp-0.0.1.zip`.

For CI/cache-friendly output names:

```bash
python builder.py --output-dir build/resourcepack --output-name sha1hex
```

The builder regenerates every `mcpatcher/cit/*.properties` entry from the PNGs
and JSON models in `resourcepack/assets/minecraft/mcpatcher/cit/`. All CIT items
match `CLAY_BALL` with `nbt.scp` set from the file name, configured in
`rp_config.json` (`nbt_key: scp`, `default_type: CLAY_BALL`). Textures without a
JSON model (`card-1..6`, `hacking-device`, `scp049-revive`) get a folder-relative
`texture=<name>` property. `case_particle.png` is a plain particle texture
(referenced by `case.json`) and is excluded via `no_cit_items`.

## CI deployment

The pipeline builds the resource pack zip (SHA-1 hex name), uploads it, and
mirrors `storage/`:

- `$DEPLOY_PATH/<branch>/rp/<sha1hex>.zip` - resource pack
- `$DEPLOY_PATH/<branch>/...` - storage payloads

Set `DEPLOY_PATH` (plus `DEPLOY_USER`, `DEPLOY_HOST`, `SSH_PRIVATE_KEY`) in the
GitLab project. For SCP, `DEPLOY_PATH` should be
`storage.c7x.dev/matswuuu/scp/v0.0.1/resources`.

## Follow-ups

After the first deploy, update the SCP project configs to the new URLs:

- `commons-plugin/src/main/resources/config/resourcePack.json` - the resource
  pack URL must point to `$DEPLOY_PATH/<branch>/rp/<sha1hex>.zip`.
- Storage references (`${scp.textures}/...`, `game-mod`/`lobby-mod`
  `resources.json`, `auras.json`) may need the `<branch>/` path segment inserted.

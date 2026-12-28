# Friends For Life - Pack Command

Spell Engine addon for Minecraft 1.21.1 (NeoForge).

Adds:

- **Pack Command** — an instant, targeted utility spell (`ffl_spell:pack_command`) that sends the caster's nearby Guardian-mode friends (tamed wolves owned by the caster) to attack the targeted mob.
- The caster must hold a melee, magic, or ranged weapon in either hand to cast it.
- The spell is tier 6 / sub-tier 99, so it sorts after the existing spellbook spells and does not take the first slot. It is added to every spellbook pool on the server.
- A shaped recipe for a **Pack Command Spell Scroll**:

```
 . P .
 B Q C
```

`P` = paper, `B` = bone, `Q` = book and quill, `C` = Friends For Life collar; one of each.

Result: `spell_engine:spell_scroll` carrying `ffl_spell:pack_command`.

## Build

CI builds the jar on every push to `main` (`.github/workflows/build.yml`) and uploads the artifact as `ffl-spell-jar`. No local gradle build is needed.

The workflow downloads the Spell Engine 1.10.9 and Spell Power 1.6.0 NeoForge jars into `libs/` as compile-only API dependencies. Friends For Life is required at runtime (`friendsforlife` >= 1.4.0) and is accessed through the vanilla wolf/owner API so there is no compile-time dependency on its internal classes.

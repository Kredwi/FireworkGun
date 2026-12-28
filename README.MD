# FireworkGun

**Paper** & **Nukkit** plugin: Turns firework rockets into a launchable firework gun. Right-click a marked rocket to
spawn a firework entity at eye level, inheriting effects and flight power, launched along the player's view direction.

## Requirements

- Java 17

## Build

```bash
mvn -B -ntp clean package
```

Jars: `Bukkit/target/`, `Nukkit/target/`.

## Install

Drop the jar into `plugins/`, restart, edit `plugins/FireworkGun/config.yml`.

## Commands

| Command                                        | Permission           |
|------------------------------------------------|----------------------|
| `/fireworkgun` — mark held rocket as gun       | `firewallgun.create` |
| `/fireworkgun reload` — reload config/messages | `firewallgun.reload` |

Alias: `/fwg`

Launch speed: `max(min-launch-speed, speed-per-light-level * firework.power)`.

## Structure

- `Common/` — shared API, config, cooldown, messages, logger
- `Bukkit/` — Bukkit/Paper impl (PDC tags)
- `Nukkit/` — Nukkit impl (NBT tags)

## License

Apache 2.0 — see [LICENSE](LICENSE).
# DavTrade

<img src="assets/dav-trade-icon.webp" width="96" height="96" alt="DavTrade icon">

A configurable exchange menu: define the cost and reward for each trade, then let players browse and confirm trades in game.

| Build detail | Value |
| --- | --- |
| Release version | `3.1.1` |
| Compile target | Paper / Minecraft Java 26.2 (Paper API build 135), Java 25 |
| Bukkit plugin ID | `AbyssalDominionTrade` |

**DavTrade** is the public display name. The Bukkit plugin ID, data directory, commands, and permission nodes keep their existing names. The compile target is not a claim of runtime coverage on other Paper versions or Folia.

## Install or upgrade

1. Download [`DavTrade-3.1.1.jar`](https://github.com/simpolXD/Trade/releases/latest), or build this source with Maven on JDK 25: `mvn clean verify`. The source build outputs `target/AbyssalDominionTrade-3.1.1.jar`.
2. Stop the server, back up the previous JAR and `plugins/AbyssalDominionTrade/`, and replace the old JAR in `plugins/`. Leave the data directory in place; do not leave two copies of the plugin JAR installed.
3. Start Paper, check that the plugin enables, and edit the generated files in `plugins/AbyssalDominionTrade/`. Test in staging before replacing a production copy.

## Create and check a trade

On a fresh install, the plugin creates an empty `trades.yml`. Add your own offers; the update does not overwrite any existing catalog.

1. As an administrator, run `/adtrade editor` and create a trade ID with lowercase letters, digits, underscores or hyphens.
2. Add at least one cost and one reward using the editor, then save. Start with vanilla items; add optional integrations only after the basic trade works. Set per-trade permissions, cooldowns, and maximum uses as needed.
3. Open `/adtrade` with a normal player and test the confirmation, actual costs, rewards, and cooldowns. Configure presentation in `gui.yml` and `lang.yml`; switch behavior and sounds in `config.yml`. Use `/adtrade reload` after manual edits.

| Command | Permission |
| --- | --- |
| `/adtrade`, `/adtrade open <id>` | `abyssaldominion.use`, plus any configured trade permission |
| `/adtrade editor` | `abyssaldominion.admin.editor` |
| `/adtrade create <id>`, `/adtrade delete <id>` | `abyssaldominion.admin.create`, `abyssaldominion.admin.delete` |
| `/adtrade reload`, `/adtrade logs [count]` | `abyssaldominion.admin.reload`, `abyssaldominion.admin.logs` |

The `abyssaldominion.admin` parent grants admin capabilities. Vault plus an economy provider is needed for money trades. Add Oraxen, EcoItems, or EcoArmor when their corresponding item types are used. Configure the crate key give command for crate rewards as applicable. PlaceholderAPI is optional. Restrict editor access: command rewards run through the server, not as ordinary player chat. Back up `trades.yml` and `playerdata.yml` before upgrades; rollback does not reverse trades already completed.

## Roll back

Stop Paper and restore the previous JAR and matching data-folder backup, then restart and check the console. Keep separate world and economy backups if your test changes those systems.

See [CHANGELOG.md](CHANGELOG.md) for the source-version notes.

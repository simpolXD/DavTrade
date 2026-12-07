# DavTrade changelog

## 3.1.1

- Bundle a clean empty trade catalog on first startup, while preserving existing administrator-defined trades.
- Publish as DavTrade; existing Bukkit plugin identifiers and data paths do not change.

## Source version 3.1.0

- Initial public source snapshot includes browsable trades, optional confirmation, and an in-game trade editor.
- Trade definitions support optional item/economy integrations, configured cooldowns, use limits, and trade logging.

## Verification

- Java 25: 7 unit tests passed.
- Exact release JAR started and passed bounded console and configuration checks on isolated Paper 26.2 build 134. Optional integrations and full multiplayer gameplay were not exercised in this pass.

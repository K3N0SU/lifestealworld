# LifestealWorld

[![Build](https://github.com/K3N0SU/lifestealworld/actions/workflows/build.yml/badge.svg)](https://github.com/K3N0SU/lifestealworld/actions/workflows/build.yml)

A lifesteal plugin for Paper. Every player has a heart count that sets their max health. Killing another player takes one of their hearts, dying loses one, and hearts can be turned into items and back again so they can be traded.

![Heart range with the default config](docs/heart-economy.png)

## Features

- Each heart is 2 health points. A player's max health attribute is set from their heart count on join, after respawn, and whenever the count changes.
- Player kills move one heart from the victim to the killer. If the killer is already at the maximum, a heart item is dropped at their feet instead (configurable).
- Deaths without a player killer (including killing yourself) cost one heart unless `death.natural-death-costs-heart` is turned off.
- Players never go below the minimum or above the maximum. A death at the minimum costs nothing and gives the killer nothing.
- `/hearts withdraw <amount>` turns hearts into heart items, as long as the player stays at or above the minimum. Items that do not fit in the inventory are dropped at the player's feet.
- Right-clicking a heart item adds one heart, up to the maximum. The item is only used up if the heart was actually added.
- Heart items can be crafted, but only by players below a configurable heart count. Heart items cannot be used as an ingredient in any other crafting recipe.
- A top 10 leaderboard that includes offline players.
- Admin commands to set, add, remove and inspect hearts, including for offline players who have joined before.
- Every message is editable in `messages.yml` using `&` color codes.

## Requirements

- Paper 1.21.11
- Java 21

## Installation

1. Download `LifestealWorld-1.0.0.jar` or build it yourself (see below).
2. Put it in your server's `plugins` folder and start the server.
3. Edit `plugins/LifestealWorld/config.yml` and `messages.yml` if you want to change anything, then run `/lifestealworld reload`.

## Commands and permissions

| Command | Description | Permission |
| --- | --- | --- |
| `/hearts` (alias `/heart`) | Show your current hearts | `lifestealworld.hearts` |
| `/hearts top` | Show the top 10 players by hearts | `lifestealworld.hearts` |
| `/hearts help` | Show the player help | `lifestealworld.hearts` |
| `/hearts withdraw <amount>` | Turn hearts into heart items | `lifestealworld.withdraw` |
| `/lifestealworld sethearts <player> <amount>` (alias `/lsw`) | Set a player's hearts, clamped to the min/max | `lifestealworld.admin` |
| `/lifestealworld addhearts <player> <amount>` | Add hearts to a player | `lifestealworld.admin` |
| `/lifestealworld removehearts <player> <amount>` | Remove hearts from a player | `lifestealworld.admin` |
| `/lifestealworld giveheart <player> [amount]` | Give heart items to an online player (default 1, up to 2304) | `lifestealworld.admin` |
| `/lifestealworld info <player>` | Show a player's hearts, UUID and last time seen | `lifestealworld.admin` |
| `/lifestealworld reload` | Reload `config.yml` and `messages.yml` | `lifestealworld.admin` |

`sethearts`, `addhearts`, `removehearts` and `info` accept any player who has joined the server before, online or not. Amounts must be whole numbers up to 10000.

| Permission | Default | Meaning |
| --- | --- | --- |
| `lifestealworld.hearts` | everyone | Use `/hearts`, `/hearts top` and `/hearts help` |
| `lifestealworld.withdraw` | everyone | Use `/hearts withdraw` |
| `lifestealworld.redeem` | everyone | Right-click a heart item to gain a heart |
| `lifestealworld.craft` | everyone | Craft heart items |
| `lifestealworld.admin` | op | Use every `/lifestealworld` subcommand |

## Heart item and recipe

The heart item is a Nether Star named "Heart" with custom model data `1.0`, so a resource pack can give it its own texture. The plugin recognises it by a `lifestealworld:heart_item` tag, so renaming it in an anvil does not break it and a plain Nether Star does nothing.

Shaped recipe, one heart per craft:

| | | |
| --- | --- | --- |
| Ominous Trial Key | Totem of Undying | Ominous Trial Key |
| Block of Diamond | Ghast Tear | Block of Diamond |
| Ominous Trial Key | Totem of Undying | Ominous Trial Key |

## Configuration

`config.yml`:

| Key | Type | Default | Meaning |
| --- | --- | --- | --- |
| `hearts.starting-hearts` | integer | `10` | Hearts a player gets the first time they join. Clamped into the minimum/maximum range. |
| `hearts.minimum-hearts` | integer | `5` | Lowest heart count. Deaths at this count cost nothing, and withdrawing cannot go below it. At least 1. |
| `hearts.maximum-hearts` | integer | `20` | Highest heart count. Kills and heart items cannot go above it. At most 512 and never below the minimum. |
| `death.natural-death-costs-heart` | boolean | `true` | Whether dying without a player killer costs a heart. |
| `death.drop-heart-at-max` | boolean | `true` | Whether a killer who is already at the maximum gets a heart item dropped at their feet. |
| `crafting.enabled` | boolean | `true` | Whether the heart recipe can be crafted at all. |
| `crafting.max-hearts-to-craft` | integer | `10` | Players can only craft a heart while they have fewer hearts than this. At least 1. |
| `data.autosave-seconds` | integer | `60` | How often changed player data is written to disk. At least 10. |

Invalid values are replaced with the nearest valid value and a warning is printed to the console. When the minimum or maximum changes, stored heart counts are clamped into the new range on load and on reload.

`messages.yml` holds every message the plugin sends. Text uses `&` color codes, `prefix` is put in front of most messages, and words in braces such as `{hearts}`, `{max}` or `{player}` are replaced when the message is sent. `item.name` and `item.lore` set the heart item's name and lore.

## Data storage

Player data is kept in `plugins/LifestealWorld/players.yml`: name, heart count and last time seen, keyed by UUID. Changes are written on a timer, when a player leaves, and when the server stops. Each write goes to `players.yml.tmp` first and is then moved over the old file, so a crash in the middle of a save does not leave a half-written file. If `players.yml` cannot be read on startup, a copy is kept as `players.yml.broken-<timestamp>` before anything new is written.

## Building from source

```
./gradlew build
```

On Windows use `gradlew.bat build`. This compiles the plugin, runs the unit tests and copies the jar to `dist/LifestealWorld-1.0.0.jar`. Java 21 is required.

## License

MIT, see [LICENSE](LICENSE).

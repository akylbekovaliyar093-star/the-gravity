# The Gravity

Minecraft Forge mod for Minecraft 1.21.11.

## Development

- Minecraft: 1.21.11
- Forge: 61.2.6
- Java: 21
- Mod version: 1.0.0

## Current mechanic

Once every 60 seconds, the mod checks loaded chunks around online players. Each contiguous vertical stack of blocks with air directly underneath moves down by one block. Block entity data is copied when possible, so containers can keep their contents.

The mod does not force-load chunks. The first implementation checks a 13 by 13 chunk area around each player.

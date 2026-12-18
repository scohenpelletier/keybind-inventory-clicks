# Keybind Inventory Clicks

Manage your inventory without a mouse. In any container screen (your inventory, chests, crafting tables, furnaces, brewing stands, villager trades and more), your **Attack/Destroy** and **Use Item/Place Block** keybinds act as left and right click.

Made for players who have rebound attack and use to keyboard keys but still had to reach for the mouse every time they opened a chest.

<!-- Add a GIF here: ![Demo](docs/demo.gif) -->

## Features

**Attack/Destroy (left click)**
- Pick up or place a whole stack
- Swap the stack in your hand with the one in a slot
- Drag across slots to split a stack evenly
- Double-tap to gather matching items onto your cursor

**Use Item/Place Block (right click)**
- Pick up half a stack
- Place a single item
- Drag across slots to place one item in each

**Vanilla shortcuts still work**

Because the keys behave exactly like mouse clicks, Minecraft's own shortcuts work with them too:
- Shift + either key quick-moves a stack between inventories
- Shift + double-tap Attack moves all matching items

It also works with buttons and lists inside container screens: creative tabs, the recipe book, villager trades, enchanting options and so on.

Your mouse still works as usual. The mod is client-side only and isn't needed on servers.

## Requirements

| Minecraft | Fabric Loader | Also needs |
|---|---|---|
| 26.1 – 26.4 | 0.20.1 or newer | [Fabric API](https://modrinth.com/mod/fabric-api) |
| 1.21.11 | 0.18.4 or newer | [Fabric API](https://modrinth.com/mod/fabric-api) |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Download **Fabric API** and the **Keybind Inventory Clicks jar for your Minecraft version** from the [Releases](https://github.com/scohenpelletier/keybind-minecraft-mod/releases) page.
3. Put both jars in your `.minecraft/mods` folder.
4. Launch Minecraft with the Fabric profile.

## Usage

1. Go to **Options → Controls → Key Binds** and set **Attack/Destroy** and **Use Item/Place Block** to the keys you want.
2. Open any container and use those keys where you'd normally click.

## Limitations

- Only works in container screens. Other menus (pause, options, chat, signs, books) still need the mouse.
- Dragging a scrollbar with a held key depends on mouse movement while the key is down. The scroll wheel works as usual.

## Building from source

Requires **JDK 25**.

```
git clone https://github.com/scohenpelletier/keybind-minecraft-mod.git
cd keybind-minecraft-mod
./gradlew build
```

The jars are created in:
- `build/libs/keybind-mod-<version>+26.1-26.4.jar` (Minecraft 26.1–26.4)
- `1.21.11/build/libs/keybind-mod-<version>+1.21.11.jar` (Minecraft 1.21.11)

Use the jars **without** `-sources` in the name.

To test in a development client:
```
./gradlew runClient              # 26.x
./gradlew :1.21.11:runClient     # 1.21.11
```

## How it works

The mod uses [Mixin](https://github.com/SpongePowered/Mixin) to hook Minecraft's container screen code. When the Attack or Use key is pressed, released or held while the mouse moves, it sends the screen the same click, release or drag event a real mouse button would. A single codebase builds for both obfuscated (1.21.11) and unobfuscated (26.x) Minecraft.

## License

See [LICENSE](LICENSE).
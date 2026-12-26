[![Discord link to the "LopyMine's Project" discord server](https://cdn.modrinth.com/data/cached_images/21f178aff2b64844fefeaf94a3a3a418440fd43f.png)](https://discord.gg/NZzxdkrV4s) [![Github Link-Banner](https://cdn.modrinth.com/data/cached_images/d87060a9e4522786e45b4b54d10853a1b4a91b10.png)](https://github.com/LopyMine/specific-slots) [![Support Link-Banner Boosty](https://cdn.modrinth.com/data/cached_images/dce91fef079649dee277c52a998fc068e745e99e.png)](123)

[![CurseForge Link-Banner](https://cdn.modrinth.com/data/cached_images/c39affcb732c8b1a4fe189e79898c686da3d63e2.png)](https://www.curseforge.com/minecraft/mc-mods/specific-slots) [![Modrinth Link-Banner](https://cdn.modrinth.com/data/cached_images/9991553f6a20e5105b9b153b8d817bc3630c18a8.png)](https://modrinth.com/mod/specific-slots)

## Description

**Specific Slots** — Client-side mod which allows you to give every item its own slot in your inventory! Choose once where your sword, pickaxe, food and blocks belong, and empty slots will show you what is missing.

![Showcase](https://cdn.modrinth.com/data/cached_images/dc10f653ac0872e12d977c0f45114e0f9aa12502.png)

These shadows are also shown right in your hotbar, and in chests, furnaces and other containers:

![Showcase](https://cdn.modrinth.com/data/cached_images/118c6b2b75c9e5a5a3e37961746c373debc3b274.png)

## Shadow Styles

There are three styles of shadows. The mod makes them by itself from the item, so **items from other mods work too!**

| Generated | Outline | Ghost |
|:---:|:---:|:---:|
| ![Generated](https://cdn.modrinth.com/data/cached_images/c94fab5e598f9f578cf9ba7fe540bee9130259db.png) | ![Outlines](https://cdn.modrinth.com/data/cached_images/57d0252296e93cddb1272693a5751195bcfc54bb.png) | ![Ghost](https://cdn.modrinth.com/data/cached_images/975ac03a99cf74de9ebc638a650c6f23c213473c.png) |
| Dark silhouette with a few shades | Thin lines, like the icons of empty armor slots | The item itself, translucent and colorless |

## Profiles

Mining, building or fighting? Make a profile for each of them! Press `K` to open the profiles screen.

On this screen you can:
- Create/Delete/Select/Change profiles
- Set a profile as default, or assign it to the current world/server (it will be switched automatically when you join)
- Pin a style and opacity to an individual profile
- Export/Import a profile, so you share your profile to your friends as text
- And etc.

![Showcase](https://cdn.modrinth.com/data/cached_images/67d962fc1c5989c22e3e8355a11b18198c22f79c.png)

## Profile Editor

Double click to an profile and open **Profile Editor Screen**! There you can take an item on the right and put it into a slot on the left. Hold the mouse button to fill several slots at once, or press `From Inventory` to copy everything you have now:

![Editor](https://cdn.modrinth.com/data/cached_images/db375ac2ae695183ba4ae4ccb3c4da4b59299564.png)

Armor and offhand slots can be changed too, their shadows will just replace the vanilla icons.

Want to use any item in the slot? **Ctrl + click** it! The slot gets an eye icon, and any item will be fine there: only the shadow is left, so that you can disable slot warnings and sorting (see below about them).

## Shadow Tuning

Want lighter shadows or thicker outlines? You can change them on a special screen and see the result on all items at once:

![Showcase](https://cdn.modrinth.com/data/cached_images/ff5ce292991d6d6d60addf64244e3d2771d64ec1.png)

![Showcase](https://cdn.modrinth.com/data/cached_images/57c9491fa2803f8c85e0ac2c78f186edf6874b51.png)

## Wrong Items and Sorting

Items lying in someone else's slot can be highlighted, and their tooltip will tell which item should be there in this slot.

The button in the corner will put everything back in place, and the number on it shows how many items can be moved. You can move the button with the middle mouse button and (in config menu) make it smaller or turn it off and sort with a key instead.

Both of these features can be changed/disabled in mod's configuration screen, so don't worry if you don't like it.

![Showcase](https://cdn.modrinth.com/data/cached_images/873aa96201463548a565da5c7b1c29b55a28893f.png)

### Sorting of Picked Up Items

The mod also can put every item you pick up right into its slot! It is **turned off by default**. Choose in the settings when items are moved: when you are standing (less issues on servers), or right away picking up.

![Showcase](https://cdn.modrinth.com/data/cached_images/aa4eaa742a8aff1ed87c87f51ba56fd9b0757821.png)

> [WARNING]
> On servers it also has to be allowed separately with the `Allow On This Server` option. Some servers forbid automation, and some anti-cheats do not like inventory clicks, so check the rules first!

## Configuration

As said, every feature in this mod can be configured in the mod settings:

![Showcase](https://cdn.modrinth.com/data/cached_images/48bdc93b402154b01109548b35406b5c5a43c69a.png)

## Resource Packs

Resource packs can replace the shadow of any item. It useful, if you want quite more details to your shadows.

<details>
<summary> Paths to the textures </summary>

| Style | Path |
|---|---|
| Generated | `assets/specific_slots/textures/shadow/<namespace>/<item>.png` |
| Outline | `assets/specific_slots/textures/outline/<namespace>/<item>.png` |

For example, `assets/specific_slots/textures/outline/minecraft/diamond_sword.png`.

or `assets/specific_slots/textures/outline/create/wrench.png`.

!Only the transparency of the texture is used, the color is taken from the settings!

</details>

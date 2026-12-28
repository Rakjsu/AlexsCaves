<p align="center"><img src="docs/banner.png" alt="Alex's Caves: Resurfaced"></p>

<div align="center">

![Minecraft 26.4.1](https://img.shields.io/badge/Minecraft-26.4.1-5b8731?style=flat-square) ![NeoForge](https://img.shields.io/badge/NeoForge-26.4.1.3--beta-d7742f?style=flat-square) ![Beta](https://img.shields.io/badge/status-beta-c43c3c?style=flat-square) ![License LGPL](https://img.shields.io/badge/license-LGPL-7c3cc4?style=flat-square)

**Six rare cave biomes, back on the surface for Minecraft 26.4.1.**

</div>

> [!IMPORTANT]
> This is an **unofficial fork** of [Alex's Caves](https://github.com/AlexModGuy/AlexsCaves). It is not made or supported by the authors of the original mod. Please report problems of this version [here](https://github.com/Rakjsu/AlexsCaves/issues), never to them.

> [!WARNING]
> This is the **beta for Minecraft 26.4.1**, on a NeoForge that is in beta too. **Back up your world first.** The stable version is the one for [1.21.1](https://github.com/Rakjsu/AlexsCaves/tree/correcoes-1.21.1).

## The caves

<table>
<tr>
<td width="50%"><img src="docs/magnetic_caves.jpg" alt="Magnetic Caves"><br><b>Magnetic Caves</b><br>Neodymium crystals that pull and push metal.</td>
<td width="50%"><img src="docs/primordial_caves.jpg" alt="Primordial Caves"><br><b>Primordial Caves</b><br>A lost jungle where dinosaurs still live.</td>
</tr>
<tr>
<td width="50%"><img src="docs/toxic_caves.jpg" alt="Toxic Caves"><br><b>Toxic Caves</b><br>Acid, uranium and what was left of an old industry.</td>
<td width="50%"><img src="docs/abyssal_chasm.jpg" alt="Abyssal Chasm"><br><b>Abyssal Chasm</b><br>A trench under the ocean, home of the Deep Ones.</td>
</tr>
<tr>
<td width="50%"><img src="docs/forlorn_hollows.jpg" alt="Forlorn Hollows"><br><b>Forlorn Hollows</b><br>Pure darkness. Something is watching.</td>
<td width="50%"><img src="docs/candy_cavity.jpg" alt="Candy Cavity"><br><b>Candy Cavity</b><br>Everything is candy, including who attacks you.</td>
</tr>
</table>

## What this fork changes

- **Fewer crashes:** saving, joining servers, generating lakes, totems, distant beholders and more.
- **Fewer lost or duplicated items:** gauntlet weapons, potted plants, magnetrons through portals, liquids and drains.
- **Better worlds:** cave maps point inside their biome, ruins are no longer dry under water, rivers and worms generate where they should.
- **Better mobs:** giants walk down slopes, tamed dinosaurs obey, invisible mobs are really invisible.
- **Better multiplayer:** you see the raygun beam, the shield and the radiation of the other players.
- **Books:** the whole cave compendium in Brazilian Portuguese and Spanish, with no drawing over the text.

Every change is in the [commit history](https://github.com/Rakjsu/AlexsCaves/commits/26.4).

## Install

1. Minecraft **26.4.1** with **NeoForge** 26.4.1.3-beta or newer.
2. Put the jar from the [releases](https://github.com/Rakjsu/AlexsCaves/releases) in your `mods` folder. **Citadel is not needed:** what the mod used from it is now inside the mod.
3. Remove the original Alex's Caves: both use the `alexscaves` id.

Worlds from 1.21.1 open here, with their blocks, items, tamed creatures, Deep One reputation and cave book. Minecraft converts the world and it cannot go back, so keep a copy.

To build it, run `gradlew assemble` with Java 25 installed.

## Not there yet

- The capes of the original developers and contributors.
- Dispensers do not seal a Candicorn.
- The fog does not open up while the face of the Watcher is on screen.
- Magnetic levitation rails, when the "Minecart Improvements" experiment is on.

## Credits and license

Alex's Caves, its art and its sounds are the work of **Alexthe668**, **Noonyeyz** and its contributors. All the love for these caves belongs to them. The library inside this version is adapted from [Citadel](https://github.com/AlexModGuy/Citadel), by **Alexthe666**, and its 26.4 port by **FerikHelix**.

[GNU Lesser General Public License 3.0](COPYING.LESSER), the same as the original mod.

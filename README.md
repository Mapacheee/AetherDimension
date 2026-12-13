# Aether Archipelago

**[Download source ZIP](https://github.com/Mapacheee/AetherDimension/archive/refs/heads/main.zip)** · [Installation](#installation) · [Island biomes](#island-biomes) · [Photo route](PHOTO-ROUTE.md) · [Sky layers](#sky-layers) · [Landmarks](#landmarks)

Start at Dawn Shrine and follow the southern walkway to the cloud bridge. Twelve spans carry you over the lower islands to the pools of Silver Court. Below the bridge, trees cling to narrow ledges. High above it, ice spires and amethyst ridges break through the clouds.

![View from a flowering canopy across the windmill bridge, with ice spires above and rolling islands below](previews/archipelago.png)

*The windmill bridge in the original archipelago. The [photo route](PHOTO-ROUTE.md) covers all nine island biomes in the current generation.*

## Installation

This [Iris World Gen](https://github.com/VolmitSoftware/Iris) pack uses blocks from [Minecraft Java Edition 26.4](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4). Generation was tested on Canvas 26.4 build 1061, Java 25 and a locally adapted Iris 4.3.8 build. Use an Iris build that supports your server version and floating child biomes. The source ZIP contains the pack and authoring tools only.

1. Extract the source ZIP. Copy `biomes`, `dimensions`, `generators`, `objects` and `regions` from the extracted project into `plugins/Iris/packs/aether/`. Check for `plugins/Iris/packs/aether/dimensions/aether.json`.
2. Restart the server. Run `/iris pack validate pack=aether` and resolve any warnings before generating terrain.
3. On a server with runtime world creation, choose an unused world name and run the command below. The sample seed matches the photo route. Changing the seed moves the islands around the fixed landmarks.

   ```text
   /iris create name=aether_elysium type=aether seed=66202314
   ```

4. Wait for Iris to finish. Confirm the world with `/iris worlds`. On the tested setup, an operator can enter in spectator mode and land above the lodestone with these commands.

   ```text
   /minecraft:gamemode spectator
   /minecraft:execute in iris:aether_elysium run minecraft:tp @s 8.5 203 8.5
   ```

Iris can pin a copy of the pack to an existing world. Use a new dimension for this terrain revision to avoid mixing old and new generation. The pack does not replace the Overworld. Portals, custom encounters and return mechanics are separate server features.

## Island biomes

| Biome | What to look for |
| --- | --- |
| [Zephyr Meadows](biomes/meadow.json) | Cornflowers, pale cliffs and small wayside ruins beneath flowering trees. |
| [Mist Reefs](biomes/lagoon.json) | Ferns and willows surround spring pools set into prismarine ledges. |
| [Amber Mesas](biomes/amber.json) | Sunlit golden crowns above bands of terracotta and sandstone. |
| [Aurora Gardens](biomes/garden.json) | Cherry blossoms and pink petals above hanging roots. |
| [Iolite Ridges](biomes/prism.json) | Purple crystal clusters on calcite slopes and basalt cliffs. |
| [Boreal Spires](biomes/winter.json) | Snowy firs and frost formations above pendants of blue ice. |
| [Skyroot Wilds](biomes/skyroot.json) | Broad teal canopies and roots reaching through the island floor. |
| [Cinderwake Crags](biomes/cinder.json) | Bright ember formations among carved blackstone shelves and basalt spurs. |
| [Aercloud Shoals](biomes/aercloud.json) | Walkable low cloud banks with translucent white and pink undersides. Mind the gaps. |

## Sky layers

[The Firmament](regions/firmament.json) selects one of four sky profiles. All four can generate Aercloud Shoals at heights 9–19. Above them, each profile has its own sequence of island biomes.

| Sky profile | Lower · 58–89 | Middle · 128–157 | Upper · 243–257 |
| --- | --- | --- | --- |
| [Auroral Sky](biomes/auroral_sky.json) | Cinderwake Crags | Aurora Gardens | Boreal Spires |
| [Eastern Sky](biomes/eastern_sky.json) | Cinderwake Crags | Amber Mesas | Aurora Gardens |
| [Northern Sky](biomes/northern_sky.json) | Iolite Ridges | Skyroot Wilds | Boreal Spires |
| [Western Sky](biomes/western_sky.json) | Mist Reefs | Zephyr Meadows | Iolite Ridges |

The numbers are placement ranges in blocks above the generator's base surface. Peaks rise above these ranges and rock, roots and ice extend below them. A profile can leave open sky at any given location.

## Landmarks

From the upper dock, head northwest along the spruce bridge. On the far bank, follow the dirt path around the wheat field to the north entrance of **Zephyr Windmill**. The ladder inside connects the workshop, the map room and the lookout.

From Dawn Shrine, walk south through Zenith Shrine. Follow the cloud bridge southwest, then take the turn around the tree to the stairs of Silver Court. The four new sites are explorable buildings. A server can add its own encounters inside them.

| Landmark | Anchor (X, Y, Z) | Approach |
| --- | --- | --- |
| Silver Court | `-280 201 196` | Take the southern stairs between the reflecting pools and calcite columns. |
| Bronze Hollow | `384 202 -304` | Look for the copper entrance on the south side. |
| Helios | `-448 202 -352` | Find the golden canopy and descend to the southern entrance at Y 191. |
| Frostglass Observatory | `272 203 336` | Look through the ice arches toward the frozen orrery. |

<details>
<summary>Show coordinates for the original 13 landmarks and paths</summary>

The coordinates are object anchors in [the dimension file](dimensions/aether.json). Paths can share an anchor with a nearby building. Some anchors lie inside solid blocks or over open air.

| Landmark | X | Y | Z | Field notes |
| --- | ---: | ---: | ---: | --- |
| Upper Dock | 0 | 201 | 0 | White quartz landing lit by sea lanterns. |
| Candle Path | 0 | 201 | 0 | The lantern bridge starts at the northwest corner of the dock. |
| Zephyr Windmill | -101 | 214 | -62 | Look for yellow-tipped sails and a copper roof. |
| Dawn Shrine | 8 | 201 | 8 | Quartz, calcite and a central lodestone. |
| Shrine Walkways | 8 | 201 | 8 | Two bridges lead east and south from Dawn Shrine. |
| Aurora Shrine | 40 | 201 | 8 | Dark prismarine and pearlescent froglights. |
| Zenith Shrine | 8 | 201 | 40 | Oxidized copper and ochre froglights. |
| Lower Dock | 0 | 95 | 0 | A small diorite landing beneath a willow. |
| Twin Falls | 126 | 212 | -82 | Two cascades feed a series of pools lined with prismarine. |
| Wind Gate | 202 | 149 | 87 | A mossy arch between two islands with cherry trees. |
| Cloud Arch | 688 | 218 | 64 | A quartz arch above a lantern-lined avenue. |
| Skyroot Grove | 336 | 215 | 688 | A giant tree with five crowns and exposed roots. |
| Sky Prism | 688 | 216 | 688 | Five crystals rise from a basin crossed by quartz paths. |

</details>

## Building the pack

Run `java tools/Firmament.java` with Java 25 from the repository root to regenerate the objects under `objects/firmament/`. Run `node tools/check.mjs` to check references, object palettes, the landing and approach paths. To package just the committed Iris resources, run the following from the same directory.

```shell
git archive --format=zip --output=aether.zip HEAD biomes dimensions generators objects regions
```

The cloud banks, tree silhouettes and temple layouts draw inspiration from [The Aether](https://aether.wiki.gg/wiki/The_Aether/The_Aether) and its [Silver Dungeon](https://aether.wiki.gg/wiki/The_Aether/Silver_Dungeon). The structures here use vanilla blocks and original Iris objects.

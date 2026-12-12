# Aether Archipelago

![View from a flowering canopy across the windmill bridge, with ice spires above and rolling islands below](previews/archipelago.png)

**[Download aether.zip](https://github.com/Mapacheee/AetherDimension/releases/latest/download/aether.zip)** · [Installation](#installation) · [Island biomes](#island-biomes) · [Sky layers](#sky-layers) · [Landmarks](#landmarks)

A floating dimension for Minecraft Java Edition, built with [Iris World Gen](https://github.com/VolmitSoftware/Iris). From the dock, a lantern bridge leads to a windmill overlooking the lower islands. Farther out, waterfalls spill between shelves of moss and a giant cherry tree rises above the clouds.

## Installation

The pack ID is `aether`. The sample seed `66202314` places the three shrines and the windmill above the lower islands. With a different seed, the surrounding terrain changes while the landmark coordinates stay fixed.

1. With Iris running, download the pack as a server operator.

   ```text
   /iris download link=https://github.com/Mapacheee/AetherDimension/releases/latest/download/aether.zip
   ```

   For a manual install, extract [aether.zip](https://github.com/Mapacheee/AetherDimension/releases/latest/download/aether.zip) into `plugins/Iris/packs/aether/`. Check that `dimensions/aether.json` sits directly inside that folder.

2. Restart the server, then check that Iris can load the dimension.

   ```text
   /iris pack validate pack=aether
   ```

3. Choose the world setup that fits your server.

### Additional world

On servers that support creating a world at runtime, use an unused name. Wait for creation to finish before teleporting.

```text
/iris create name=skylands type=aether seed=66202314
/iris tp skylands
```

### Dedicated server

Tested on **Luminol 26.1.2 with Iris 4.3.8 and Java 25**. Iris flags this Luminol build as unsupported. The server generated the archipelago on restart, but creating an additional world at runtime failed.

> [!WARNING]
> The command below replaces the primary Overworld on restart. Use a fresh server for this setup. Back up any existing world before replacing it.

```text
/iris replace minecraft:overworld type=aether seed=66202314
```

Wait for Iris to confirm that the replacement is staged. Restart once, then check the loaded world with `/iris worlds`.

[Installing Iris](https://github.com/VolmitSoftware/docs/blob/master/iris/01-installation-platforms.md) · [Creating and replacing worlds](https://github.com/VolmitSoftware/docs/blob/master/iris/02-getting-started.md)

## Island biomes

| Biome | What to look for |
| --- | --- |
| [Zephyr Meadows](biomes/meadow.json) | Cornflowers and white bluets between birches and willows. Pale calcite cliffs mark the edges. |
| [Mist Reefs](biomes/lagoon.json) | Moss and ferns cover clay and tuff. Look for amethyst among the willows and prismarine under the ledges. |
| [Amber Mesas](biomes/amber.json) | Dandelions, birches and golden canopies above bands of terracotta and sandstone. |
| [Aurora Gardens](biomes/garden.json) | Cherry blossoms, pink petals and lilies of the valley. Roots hang beneath the mossy shelves. |
| [Iolite Ridges](biomes/prism.json) | Amethyst buds on white calcite, with purple crystals hanging from dark basalt cliffs. |
| [Boreal Spires](biomes/winter.json) | Snow-covered firs, packed ice and blue ice formations on the underside of the peaks. |

## Sky layers

[The Firmament](regions/firmament.json) mixes four sky biomes. Each selects a different set of islands at three heights. Look for golden trees in the middle layer of Eastern Sky, or climb above the meadows in Western Sky to find amethyst.

| Sky biome | Lower · 52–96 | Middle · 114–164 | Upper · 233–261 |
| --- | --- | --- | --- |
| [Auroral Sky](biomes/auroral_sky.json) | Zephyr Meadows | Aurora Gardens | Boreal Spires |
| [Eastern Sky](biomes/eastern_sky.json) | Mist Reefs | Amber Mesas | Aurora Gardens |
| [Northern Sky](biomes/northern_sky.json) | Iolite Ridges | Zephyr Meadows | Boreal Spires |
| [Western Sky](biomes/western_sky.json) | Mist Reefs | Zephyr Meadows | Iolite Ridges |

The numbers are placement ranges in blocks above the generator's base surface. Peaks rise above these ranges and rock, roots and ice extend below them.

## Landmarks

From the upper dock, head northwest along the spruce bridge. On the far bank, follow the dirt path around the wheat field to the north entrance of **Zephyr Windmill**. The ladder inside connects the workshop, the map room and the lookout.

<details>
<summary>Show coordinates for all 13 landmarks and paths</summary>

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

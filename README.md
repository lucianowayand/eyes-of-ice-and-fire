# Eyes of Ice and Fire

### Description
Took me some time to discover that there were bigger dragons lurking in the depths, and now that I found that out I'm crazy about them! Sadly there wasn't an easy way to find those dragons, now there is! This mod adds items similar to eyes of ender that help you locate nearby dragons from the Ice and Fire mod.

This is not the same mod as Eye of Dragons but it is my attempt to bring it to the most recent version of Minecraft.

### Requirements
* Ice and Fire
* Citadel

### Crafting
The eyes are crafted by combining an Ender Pearl with a bottle of dragon blood. The used blood vial will determine what kind of dragon the eyes will seek. It searches for entities inside your render distance and it may not find any dragons around depending on how far you are from one and your render distance size. As with the vanilla eyes of ender, it may break, so make sure to bring more than one on your adventures!

### Installation
Ensure you have installed Minecraft Forge for the appropriate Minecraft version.
Download and install the Ice and Fire mod.
Download and install Citadel.
Place the Dragon Seeker mod .jar file in your Minecraft mods folder.

### Usage
Equip the eye in your inventory.
Right-click to use the eye and it will guide you towards the nearest dragon of the corresponding type within your render distance.
Keep in mind, the eye may break upon use, so bring extras!

### Configuration
In the Forge Mods screen, click **Config** for Eyes of Ice and Fire and set **Minimum Dragon Stage** from 1 to 5. The eyes will only target living, untamed dragons at that stage or higher. Enable **Females Only** to exclude male dragons. The minimum stage defaults to 1, and **Females Only** is off by default. In multiplayer, the server's configuration applies.

### Discovering Dragon Homes
Operators can run `/eiof find-nests [radius]` to scan nearby chunks for living, wild dragons and remember their home positions. Scanning generates any missing terrain permanently, so use a modest radius. The default radius is 256 blocks and the configured maximum is 1000 blocks. Use `/eiof cancel-nest-scan` to stop an active scan.

Run `/eiof nests [radius]` to list remembered homes nearby; it shows up to 20 results. Homes are learned only when a living, wild dragon is found, so no result does not mean there is no nest. When an eye cannot find an eligible dragon but knows of a nearby home, it gives a directional rumor instead.

### Contribution
Feel free to fork the repository and submit pull requests. For major changes, please open an issue first to discuss what you would like to change.

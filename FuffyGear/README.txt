FuffyGear 1.0.0 - Paper 26.4.1

WHAT IT ADDS
Armor:
- helmet: Tidal Crown - Water Breathing while equipped
- chestplate: Titan Chestplate - Strength II while equipped
- leggings: Windrunner Leggings - Speed II while equipped
- boots: Featherfall Boots - cancels fall damage while equipped

Weapons/tools (no hoe or shovel):
- sword, axe, pickaxe, bow, crossbow, mace, trident, spear

COMMANDS
/fg list
/fg give <player> <item>
/fg help

Permission: fuffygear.admin (default: OP)

INSTALL
1. Build this project with JDK 25 and Maven 3.9+:
   mvn package
2. The plugin jar will be in target/fuffygear-1.0.0.jar
3. Put that jar in your server's plugins folder and restart Paper.
4. As an OP, use /fg list and /fg give <yourname> helmet.

NOTES
- Built against Paper API 26.4.1.build.81-alpha.
- Paper 26.4.1 requires Java 25. Your build machine should use JDK 25 too.
- Armor effects refresh every second and stop shortly after unequipping.
- Items are identified with persistent item data, not just their display names.
- This first version uses netherite armor/tools and the native mace, trident and spear materials.

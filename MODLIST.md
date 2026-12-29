# Первый профиль
[Forge 10.13.4.1614](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html). Для каждой строки проверена отметка 1.7.10 в списке файлов CurseForge. Указаны прямые связи, учитываемые сборщиком. Тире означает отсутствие явной связи в нашей модели. Транзитивные зависимости и совместимость во время игры ещё проверяются.

Файл на CurseForge | Дата публикации | Требуется
---|---|---
[`Baubles-1.7.10-1.0.1.10.jar`](https://www.curseforge.com/minecraft/mc-mods/baubles/files/2224857) | 2015-01-17 | —
[`Thaumcraft-1.7.10-4.2.3.5.jar`](https://www.curseforge.com/minecraft/mc-mods/thaumcraft/files/2227552) | 2015-02-17 | baubles
[`Automagy-1.7.10-0.28.2.jar`](https://www.curseforge.com/minecraft/mc-mods/automagy/files/2285272) | 2016-03-04 | thaumcraft
[`ThaumicTinkerer-2.5-1.7.10-164.jar`](https://www.curseforge.com/minecraft/mc-mods/thaumic-tinkerer/files/2232793) | 2015-04-04 | thaumcraft
[`ThaumicExploration-1.7.10-1.1-53.jar`](https://www.curseforge.com/minecraft/mc-mods/thaumic-exploration/files/2263414) | 2015-10-21 | thaumcraft
[`industrialcraft-2-2.2.827-experimental.jar`](https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/2353971) | 2016-12-09 | —
[`appliedenergistics2-rv3-beta-6.jar`](https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2/files/2296430) | 2016-04-27 | —
[`buildcraft-7.1.18.jar`](https://www.curseforge.com/minecraft/mc-mods/buildcraft/files/2334985) | 2016-10-08 | —
[`forestry_1.7.10-4.2.16.64.jar`](https://www.curseforge.com/minecraft/mc-mods/forestry/files/2333823) | 2016-10-02 | —
[`Railcraft_1.7.10-9.12.2.0.jar`](https://www.curseforge.com/minecraft/mc-mods/railcraft/files/2299713) | 2016-05-13 | —
[`BetterQuesting-3.0.328.jar`](https://www.curseforge.com/minecraft/mc-mods/better-questing/files/2950244) | 2020-05-07 | —
[`StandardExpansion-3.0.181.jar`](https://www.curseforge.com/minecraft/mc-mods/better-questing-standard-expansion/files/2950287) | 2020-05-07 | better-questing
[`roguelike-1.7.10-1.5.0b.jar`](https://www.curseforge.com/minecraft/mc-mods/roguelike-dungeons/files/2294894) | 2016-04-19 | —
[`antiqueatlas-1.7.10-4.4.4.jar`](https://www.curseforge.com/minecraft/mc-mods/antique-atlas/files/2454232) | 2017-07-22 | —
[`ironchest-1.7.10-6.0.62.742-universal.jar`](https://www.curseforge.com/minecraft/mc-mods/iron-chests/files/2230908) | 2015-03-22 | —
[`InventoryTweaks-1.59-dev-152.jar`](https://www.curseforge.com/minecraft/mc-mods/inventory-tweaks/files/2210792) | 2014-08-06 | —
[`BiblioCraft[v1.11.7][MC1.7.10].jar`](https://www.curseforge.com/minecraft/mc-mods/bibliocraft/files/2423369) | 2017-05-22 | —

[CodeChickenCore 1.0.7.48](https://www.curseforge.com/minecraft/mc-mods/codechickencore/files/3293859) | — | CodeChickenLib 1.1.3.141
[NEI 1.0.5.120](https://www.curseforge.com/minecraft/mc-mods/notenoughitems/files/2302312) | — | CodeChickenCore

[CodeChickenLib](https://chickenbones.net/maven/codechicken/CodeChickenLib/1.7.10-1.1.3.141/CodeChickenLib-1.7.10-1.1.3.141-universal.jar) ставится отдельно через tools/prepare.py по HTTPS. Версия указана в dependencies.info CodeChickenCore. SHA-256 закреплён в скрипте. Damage Indicators и Dynamic Lights оставлены для клиентских тестов.

## Очередь проверки

- Ядро 2014–2016. Исключения по дате публикации — исправления BiblioCraft и Antique Atlas 2017 года и парные выпуски Better Questing 3 и Standard Expansion 2020 года под старую игру. Их выбрали для совместного теста редактора и заданий. AE2 rv3 beta и Inventory Tweaks dev требуют проверки переноса вещей в нестандартных GUI.
- [Biomes O’ Plenty 2.1.0.2027](https://www.curseforge.com/minecraft/mc-mods/biomes-o-plenty/files/2308122) проверить на новом мире до постоянного сохранения. Сравнить плотность структур Chocolate Quest и Roguelike Dungeons. Для Mystcraft проверить ID измерений, для Mo’ Creatures — Custom Mob Spawner и появление существ в новых биомах.
- Thaumic Horizons, Thaumic Bases, Witching Gadgets, Gadomancy вводить по одному. Проверить вкладки исследований, уникальность ключей и доступность рецептов без исключённых модов. Для Witching Gadgets проверить Traveller’s Gear.
- Advanced Solar Panels, GraviSuite и Electro-Magic Tools проверить на API IC2 827, зарядке и разрядке. До этого измерить скорость первой генерации EU. Для Forestry и IC2 сравнить частоту меди и олова, при дублировании оставить один генератор каждой руды.
- Carpenter’s Blocks и MrCrayfish’s Furniture проверить на синхронизацию после повторного входа. Пока без новых блоков в постоянном мире.

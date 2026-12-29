# WinterChronicles · 0.5.1-alpha

Зимнее выживание на Minecraft 1.7.10 с Forge 10.13.4.1614 и Java 8. Сюжета нет. Развивай мастерскую IC2, исследуй Thaumcraft или укрась дом. Книга Better Questing содержит 208 заданий в 17 независимых разделах. На открытой суше Верхнего мира новые чанки сразу покрываются снегом в любой сезон. Подробности в [DESIGN.md](DESIGN.md).

## Запуск в Pinecone MC

1. Скачай архив и оставь его в исходном виде. [WinterChronicles для Pinecone MC](https://github.com/shxlny/WinterChronicles/raw/refs/heads/main/releases/WinterChronicles-0.5.1-alpha-PineconeMC.mrpack)
2. В Pinecone MC открой «Добавить сборку» → «Импорт», выбери скачанный файл и подтверди импорт. Лаунчер загрузит Forge, 32 мода и CodeChickenLib.
3. Pinecone MC 12.0.0 может показать предупреждение «Easy There!» о прямых загрузках. У архива из этого репозитория SHA-256 `47331fe502ad36a4f44750d2a416e89096eca24392d3c34fd7ac05e8c6a90187`. Сторонние моды загружаются с CDN CurseForge, CodeChickenLib — с сайта автора.
4. Выбери WinterChronicles и нажми «Играть». Для первого запуска нужен настроенный аккаунт. Включи автоматический выбор и скачивание Java в Pinecone MC, если он ещё не настроен. Сборке нужна Java 8 x64.

### Pinecone MC 11.1.1 не скачивает метаданные Minecraft и Forge

1. В главном окне открой «Параметры» → «Сервисы» (Services).
2. В разделе PineconeMC сними «Выбирать серверы автоматически» (Choose servers automatically) и нажми «Установить серверы GitHub (новые)» (Set servers to GitHub (new)). В поле «Сервер метаданных» появится `https://pineconemc.github.io/meta/v1/`.
3. Сохрани параметры, полностью перезапусти лаунчер и повтори импорт. Если экземпляр WinterChronicles уже появился, запусти его.
4. Если ошибка повторится с новым зеркалом, задай `https://meta.prismlauncher.org/v1/` в том же поле «Сервер метаданных», перезапусти лаунчер и попробуй ещё раз.

Minecraft 1.7.10 и Forge 10.13.4.1614 указаны в архиве. Оба зеркала проверены по метаданным этих версий и LWJGL 2.

### Локальный профиль для ошибки метаданных

Если оба зеркала дают ту же ошибку, скачай набор восстановления и распакуй весь архив в отдельную папку. [Набор для Pinecone MC](https://raw.githubusercontent.com/shxlny/WinterChronicles/main/releases/WinterChronicles-0.5.1-alpha-PineconeMC-Recovery-v3.zip)

1. Запусти в распакованной папке `Prepare-WinterChronicles.cmd`. Он скачает 33 зависимости с CDN CurseForge и сайта автора CodeChickenLib, сверит размеры и SHA-512 и создаст `WinterChronicles-0.5.1-Pinecone-READY.zip`.
2. В Pinecone MC выбери «Добавить экземпляр» → «Импорт» и укажи получившийся `READY.zip`. Затем запусти новый экземпляр WinterChronicles под Java 8 x64.

Если первая версия набора остановилась на BiblioCraft, замени `prepare.ps1` в уже распакованной папке и снова запусти `Prepare-WinterChronicles.cmd`. Скрипт продолжит загрузку, используя проверенные файлы из `downloads`. [Обновлённый prepare.ps1](https://raw.githubusercontent.com/shxlny/WinterChronicles/main/tools/pinecone-recovery/prepare.ps1)

В новом профиле уже находятся локальные описания Minecraft 1.7.10, Forge 10.13.4.1614 и LWJGL 2 из зеркала Pinecone. На первом старте лаунчер скачает файлы игры и библиотеки. Старые экземпляры и общие настройки лаунчера сохраняются.

### Тайм-аут на `log4j-api` и `log4j-core` с ElyPrism

Нажми Abort и открой папку экземпляра WinterChronicles из лаунчера. Найди каталог с `mmc-pack.json` и папкой `patches`. Если открылась `.minecraft`, поднимись на один уровень. Закрой Pinecone MC, скопируй из ZIP в каталог экземпляра папки `libraries` и `patches` и подтверди замену `patches/net.minecraft.json`. Запусти тот же экземпляр. Pinecone загрузит оба JAR Log4j с диска. [Автономное исправление](https://github.com/shxlny/WinterChronicles/releases/download/pinecone-log4j-offline-0.5.1/WinterChronicles-0.5.1-alpha-PineconeMC-Log4j-Offline.zip)

Для повторной сборки исправления запусти `py -3 tools/pinecone_recovery.py --offline-log4j`. Скрипт загружает две версии `2.0-beta9-fixed` с Prism Launcher, сверяет SHA-256 и добавляет лицензии и уведомления из исходных JAR.

## Импорт в CurseForge на Windows
1. Скачай профиль WinterChronicles-0.5.1-alpha.zip из чата или собери его по инструкции ниже. Архив исходников GitHub не подходит для импорта.
2. В CurseForge → Minecraft → Import выбери ZIP профиля без распаковки. Для сплошного снежного покрова создай новый мир. В старом сохранении снежными будут впервые созданные чанки.
3. **До первого запуска** открой каталог профиля через меню CurseForge. Установи CodeChickenLib одним из двух способов.
   - Вручную скачай [CodeChickenLib 1.1.3.141 с сайта автора](https://chickenbones.net/maven/codechicken/CodeChickenLib/1.7.10-1.1.3.141/CodeChickenLib-1.7.10-1.1.3.141-universal.jar) в подпапку `mods/1.7.10`. При необходимости создай её. SHA-256 файла равен `49131e1960b8a968bdaf7806e595a73a9e96f7db1c128aaeb7b25a6a13c2788c`.
   - Или из корня репозитория запусти `py -3 tools/prepare.py "D:\Minecraft\Instances\WinterChronicles\mods"`, подставив свой путь. Python 3.10+ проверит 32 сторонних файла по именам, размерам, SHA-256 и CRC, затем скачает библиотеку по HTTPS. Если лаунчер переименовал файл, сравни его с [MODLIST.md](MODLIST.md) и pack/mods.json.
4. Проверь наличие `mods/WinterChronicles-0.5.1.jar` из ZIP. Выбери актуальную Java 8 x64, начни с 5 ГБ памяти на ПК с 16 ГБ. Для разнообразных заснеженных биомов выбери тип мира Biomes O’ Plenty. Обычный тип мира тоже поддерживается.
5. В настройках управления найди Better Questing и назначь свободную клавишу открытия книги. Награду забери в задании. Чтобы развернуть подарок, возьми его в руку и нажми ПКМ. Подарок за день выдаётся при входе. Чтобы посмотреть все 31 день, собери адвент-календарь из бумаги, красной шерсти и золотого самородка, возьми его в руку и нажми ПКМ.

Для совместной игры нужны одинаковые моды и конфигурации. На выделенном сервере исключи Inventory Tweaks, Dynamic Lights и Damage Indicators. Скопируй config из overrides перед созданием мира. Игроки могут объединиться в группу Better Questing. Не открывай старую сборку в интернет без отдельной проверки безопасности.

## Праздничные украшения

- В разделе книги «Огни зимнего дома» собраны восемь заданий с подсказками по рецептам.
- Электрическая гирлянда разворачивается по направлению взгляда. Подай питание от генератора IC2 или через изолированный медный провод низкого напряжения. Сегменты потребляют по 1 EU в секунду и подключаются к сети по отдельности.
- Во вкладке «Зимние огни» Таумономикона открой морозную звезду после нитора. Чтобы создать более яркий фонарь северного сияния, изучи наполнение и собери алтарь.

## Сборка профиля из исходников

Нужны Git, Python 3.10+ и JDK 8. Команды для PowerShell

```powershell
git clone https://github.com/shxlny/WinterChronicles.git
cd WinterChronicles
$env:WC_JDK = 'C:\Java\jdk8'
py -3 tools/quests.py
py -3 tools/build.py
py -3 -m unittest discover -s tools
```

Укажи реальную папку JDK. Linux использует WC_JDK или run/jdk. Скрипт проверяет SHA-256 Forge, официальных клиента и сервера Minecraft, SpecialSource, IC2 и Thaumcraft, компилирует мод с именами SRG и создаёт JAR и ZIP в dist. Нужен интернет при первой сборке. Сторонние JAR остаются в локальном кеше run. Для экспорта архива Pinecone MC запусти `py -3 tools/pinecone.py`. Для проверки экспорта книги после остановки тестового мира выполни `py -3 tools/verify_world.py "D:\Minecraft\world"`.

[Результаты проверок и ограничения](PROGRESS.md) · [Моды и источники](MODLIST.md)

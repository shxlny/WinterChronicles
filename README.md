# WinterChronicles · 0.4.0-alpha

Зимнее выживание на Minecraft 1.7.10 с Forge 10.13.4.1614 и Java 8. Сюжета нет. Развивай мастерскую IC2, исследуй Thaumcraft или укрась дом. Книга Better Questing содержит 200 заданий в 16 независимых разделах. На открытой суше Верхнего мира новые чанки сразу покрываются снегом в любой сезон. Подробности в [DESIGN.md](DESIGN.md).

## Установка на Windows
1. Скачай профиль WinterChronicles-0.4.0-alpha.zip из чата или собери его по инструкции ниже. Архив исходников GitHub не подходит для импорта.
2. В CurseForge → Minecraft → Import выбери ZIP профиля без распаковки. Для сплошного снежного покрова создай новый мир. В старом сохранении снежными будут впервые созданные чанки.
3. **До первого запуска** открой каталог профиля через меню CurseForge. Установи CodeChickenLib одним из двух способов.
   - Вручную скачай [CodeChickenLib 1.1.3.141 с сайта автора](https://chickenbones.net/maven/codechicken/CodeChickenLib/1.7.10-1.1.3.141/CodeChickenLib-1.7.10-1.1.3.141-universal.jar) в подпапку `mods/1.7.10`. При необходимости создай её. SHA-256 файла равен `49131e1960b8a968bdaf7806e595a73a9e96f7db1c128aaeb7b25a6a13c2788c`.
   - Или из корня репозитория запусти `py -3 tools/prepare.py "D:\Minecraft\Instances\WinterChronicles\mods"`, подставив свой путь. Python 3.10+ проверит 32 сторонних файла по именам, размерам, SHA-256 и CRC, затем скачает библиотеку по HTTPS. Если лаунчер переименовал файл, сравни его с [MODLIST.md](MODLIST.md) и pack/mods.json.
4. Проверь наличие `mods/WinterChronicles-0.4.0.jar` из ZIP. Выбери актуальную Java 8 x64, начни с 5 ГБ памяти на ПК с 16 ГБ. Для разнообразных заснеженных биомов выбери тип мира Biomes O’ Plenty. Обычный тип мира тоже поддерживается.
5. В настройках управления найди Better Questing и назначь свободную клавишу открытия книги. Награду забери в задании. Чтобы развернуть подарок, возьми его в руку и нажми ПКМ. Встроенный календарь выдаёт подарок при входе и пишет номер дня в чат.

Для совместной игры нужны одинаковые моды и конфигурации. На выделенном сервере исключи Inventory Tweaks, Dynamic Lights и Damage Indicators. Скопируй config из overrides перед созданием мира. Игроки могут объединиться в группу Better Questing. Не открывай старую сборку в интернет без отдельной проверки безопасности.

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

Укажи реальную папку JDK. Linux использует WC_JDK или run/jdk. Скрипт проверяет SHA-256 Forge, официального сервера Minecraft и SpecialSource, компилирует мод с именами SRG и создаёт JAR и ZIP в dist. Нужен интернет при первой сборке. Сторонние JAR остаются в локальном кеше run. Для проверки экспорта книги после остановки тестового мира выполни `py -3 tools/verify_world.py "D:\Minecraft\world"`.

[Результаты проверок и ограничения](PROGRESS.md) · [Моды и источники](MODLIST.md)

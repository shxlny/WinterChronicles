# WinterChronicles
Сначала прочитай PROGRESS.md, DESIGN.md и MODLIST.md. Пиши по-русски.
Цель — Forge 10.13.4.1614, MC 1.7.10, Java 8 x64. Исключены Blood Magic, Botania, Twilight Forest.
Используй авторские источники. Никогда не коммить сторонние JAR, токены, миры и логи.
Меняй pack/mods.json вместе с MODLIST.md. Запускай python tools/build.py и python -m unittest discover -s tools.
Разделяй проверку метаданных, импорт, клиент и выделенный сервер. Записывай результаты и блокеры в PROGRESS.md. Делай небольшие коммиты.
До реализации согласуй механики собственного мода. Без сюжетной линии. Новогодняя атмосфера и необязательные задания, обычные рецепты доступны сразу.

Квесты редактируй в pack/quests.txt, затем python tools/quests.py. Укажи WC_JDK для JDK 8. Сверяй сохранённую книгу через tools/verify_world.py. Тестовый WinterProbe не включай в сборку.

Обновляя состав модов, сверяй pack/coverage.json. Для целей Thaumcraft обновляй одновременно мод и книгу.

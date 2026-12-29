# WinterChronicles · 0.1.0-alpha

Зимняя RPG-сборка для Minecraft 1.7.10. Первый технический профиль для проверки магии, промышленности и совместной игры. Авторская история и мод пока в проектировании.

## Windows

1. В актуальном приложении CurseForge открой Minecraft → Import → выбери WinterChronicles-0.1.0-alpha.zip без распаковки. Используй новый профиль. Приложение скачает файлы проектов и Forge по manifest.json. Если файл недоступен, сверь его с MODLIST.md. Не заменяй автоматически на последнюю версию.
2. Выбери актуальную Java 8 x64 для этого профиля. При 16 ГБ памяти начни с 4096 МБ. Проверь Forge 10.13.4.1614 и русский язык.
3. Создай временный обычный мир. Выполни проверки из PROGRESS.md. Старые моды пока проверяй локально, без открытия сервера в интернет.

## Сборка из Git

Из корня проекта с Python 3.10+ без пакетов pip выполни в PowerShell

```powershell
py -3 tools/build.py
py -3 -m unittest discover -s tools
```

ZIP появится в dist. Для проверки имён, размеров и CRC после импорта выполни
`py -3 tools/build.py "D:\Minecraft\Instances\WinterChronicles\mods"`, подставив свой путь.
Проверка не удостоверяет происхождение файлов. Используй только источники из MODLIST.md.

Если получен Git bundle, восстанови историю в пустой каталог. Для публикации через GitHub CLI с правами создания репозиториев выполни последние две команды только при отсутствии удалённого проекта.

```powershell
git clone WinterChronicles.bundle WinterChronicles
cd WinterChronicles
git remote rename origin bundle
gh repo create WinterChronicles --private --source=. --remote=origin --push
```

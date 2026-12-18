# Астроника

Официальный сайт независимого проекта Астроника. Создатель — **Kitrr1x (Кит)**.

Сайт написан на Java и собирается движком [Линотип](https://github.com/PaCcBeTu3aKaT/Linotype). HTML, CSS и JavaScript — генерируемые файлы, не исходники.

[Открыть сайт](https://paccbetu3akat.github.io/Astronika/)

## Сборка

Требуется JDK 27. Клонируйте оба репозитория в соседние каталоги.

```bash
git clone https://github.com/PaCcBeTu3aKaT/Astronika.git
git clone https://github.com/PaCcBeTu3aKaT/Linotype.git
git -C Linotype checkout d34466d1bbf559846669d53ba2b602b93f2395f1
cd Astronika
bash ./gradlew check :website:generateSite
```

В Windows вместо `bash ./gradlew` используется `gradlew.bat`. Для другой папки движка предусмотрен параметр `-PlinotypeDir=путь`. Результат находится в `website/build/site/`. GitHub Actions автоматически получает зафиксированный коммит движка, проверяет сайт, синхронизирует сведения о выпусках и публикует результат через GitHub Pages.

### Браузерные проверки

Отдельный модуль Java 27 использует Playwright Java для проверки всех страниц, внутренних ссылок, тем, схемы, адаптивности и сенсорного управления. Он не требуется для обычной сборки сайта.

```bash
bash ./gradlew -PbrowserChecks=true :browser-checks:installBrowsers
bash ./gradlew -PbrowserChecks=true :browser-checks:run
```

Для сохранения скриншотов добавьте `-PpreviewDir=путь`. При использовании установленного Chromium можно указать его исполняемый файл через `CHROMIUM_PATH`. Python и BeautifulSoup больше не требуются.

Версия сайта: 0.4.1 Alpha. Версия движка: 0.4.1 Alpha (указанный выше коммит). Разработка движка ведётся в отдельном репозитории. Предыдущие исходники остаются в истории Git.

## Контакты

Discord: `@kitrr1x`. Ошибки сайта — [Issues](https://github.com/PaCcBeTu3aKaT/Astronika/issues), ошибки движка — [Linotype Issues](https://github.com/PaCcBeTu3aKaT/Linotype/issues).

# Лабораторна робота №5. Оптимізатор динамічного каталогу та цінових стратегій

Виконав студент групи ІО-41 Манченко Олександр.

## Розрахунок варіанта

Номер залікової книжки 4115. Остача від ділення на 3 дорівнює 2 (`4115 % 3 = 2`).

## Опис проєкту

Java-репозиторій зберігає ціни трьох товарів. Читання ціни займає 150–250 мс. Для невідомого ідентифікатора метод повертає `@Nullable BigDecimal`. Kotlin-сервіс паралельно читає ціни на віртуальних потоках, підставляє резервну ціну для відсутніх значень і повертає кількість оброблених позицій, суму та назву категорії. Повторний ідентифікатор рахується як окрема позиція.

Java-клієнт `ua.kpi.comsys.java.HybridApp` викликає `StoreExtensionsKt.storeHeader(repo)` і метод сервісу `calculateBatchValueAsync(ids)`. Статичний виклик із Java також доступний як `ProductCatalogOptimizer.calculateBatchValueAsync(repo, ids)`. Для виклику з одним лише списком на екземплярі сервісу резервна ціна дорівнює 10, категорія – `ALL`. У корутинному методі назву категорії задає `ProductBatchQuery`.
 
## Запуск тестів і програми

Установіть JDK 25 і задайте `JAVA_HOME` як шлях до каталогу JDK. Відкрийте термінал у папці цього README. Перший запуск завантажує Gradle та залежності через інтернет.

| Дія | Windows PowerShell | Linux або macOS |
| --- | --- | --- |
| Тести JUnit 5 | `.\gradlew.bat test` | `./gradlew test` |
| Повна збірка | `.\gradlew.bat clean build` | `./gradlew clean build` |
| Запуск програми | `.\gradlew.bat -q run` | `./gradlew -q run` |

Якщо потрібно надати право на запуск у Linux або macOS, виконайте `chmod +x gradlew`. Звіт про тести міститься у `build/reports/tests/test/index.html`.

## Контрольний приклад

Для ідентифікаторів 101, 102 і 999 сума складає `149.90 + 79.50 + 10 = 239.40`. Код 999 відсутній у репозиторії, тому третій доданок є резервною ціною.

```text
<< STORE: KPI-COMSYS-MAIN >>
PricingSummary[processedCount=3, totalCatalogValue=239.40, categories=[ALL]]
```

## Перевірка байткоду

Після збірки перевірте клас Kotlin за допомогою `javap` із JDK 25.

Windows PowerShell:

```powershell
& "$env:JAVA_HOME/bin/javap.exe" -v -classpath build/classes/kotlin/main ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer | Select-String "major version"
```

Linux або macOS:

```sh
"$JAVA_HOME/bin/javap" -v -classpath build/classes/kotlin/main ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer | grep 'major version'
```

Для Java 25 результат – `major version: 69`.

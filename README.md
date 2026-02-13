# Яндекс.Диск API-автотесты

[![Java](https://img.shields.io/badge/Java-11-blue)](https://adoptium.net/)
[![JUnit5](https://img.shields.io/badge/JUnit-5.10.2-green)](https://junit.org/junit5/)
[![REST Assured](https://img.shields.io/badge/REST%20Assured-5.4.0-orange)](https://rest-assured.io/)
[![Allure](https://img.shields.io/badge/Allure-2.27.0-red)](https://qameta.io/allure-report/)
[![Jackson](https://img.shields.io/badge/Jackson-2.17.1-grey)](https://github.com/FasterXML/jackson)
[![Maven](https://img.shields.io/badge/Maven-3.9.12-yellow)](https://maven.apache.org/)

Проект автотестов для REST API Яндекс.Диска. Реализованы основные сценарии работы с файлами и папками: получение информации, создание, копирование, удаление, загрузка.

## 📋 Содержание

- [Технологии](#технологии)
- [Структура проекта](#структура-проекта)
- [Подготовка к запуску](#подготовка-к-запуску)
- [Запуск тестов](#запуск-тестов)
- [Allure отчет](#allure-отчет)
- [Реализованные тесты](#реализованные-тесты)

## 🛠 Технологии

- **Java 11** - язык программирования
- **JUnit 5** - тестовый фреймворк
- **REST Assured** - тестирование REST API
- **Allure** - отчетность
- **Jackson** - работа с JSON
- **Maven** - сборка проекта

## 📁 Структура проекта

```
yandex-disk-api-tests/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── yandex/
│   │               └── disk/
│   │                   ├── client/        # API клиенты
│   │                   ├── config/        # Конфигурация
│   │                   ├── model/         # POJO модели (Link)
│   │                   └── assertion/     # Кастомные ассерты с Allure
│   └── test/
│       └── java/
│           └── com/
│               └── yandex/
│                   └── disk/
│                       └── tests/         # Тестовые классы
├── .gitignore
├── pom.xml
└── README.md
```

## 🔑 Подготовка к запуску

### 1. Получение OAuth-токена

1. Зарегистрируйте приложение на [oauth.yandex.ru](https://oauth.yandex.ru/)
2. В разделе **Доступ к данным** выберите права:
   - `cloud_api:disk.read` - чтение
   - `cloud_api:disk.write` - запись
   - `cloud_api:disk.info` - информация о Диске 
   - `cloud_api:disk.app_folder` - папке приложения на Диске
3. Скопируйте **ClientID**
4. Перейдите по ссылке:
   ```
   https://oauth.yandex.ru/authorize?response_type=token&client_id=<ваш_client_id>
   ```
5. Подтвердите доступ
6. Скопируйте полученный токен

### 2. Настройка токена

**Вариант А - через переменную окружения:**
```bash
# Windows (CMD)
set YANDEX_DISK_TOKEN=AQAAAAA...

# Windows (PowerShell)
$env:YANDEX_DISK_TOKEN="AQAAAAA..."

# Linux/Mac
export YANDEX_DISK_TOKEN=AQAAAAA...
```

**Вариант Б - через файл конфигурации:**
1. Скопируйте `config.properties.example` в `config.properties`
2. Вставьте ваш токен:

```properties
YANDEX_DISK_TOKEN=AQAAAAA...
```

## 🚀 Запуск тестов

### Через Maven:
```bash
mvn clean test
```

### Через IDE:
Запустите любой тестовый класс или метод через IDEA/Eclipse

## 📊 Allure отчет

### Генерация отчета:
```bash
# Собрать отчет
mvn allure:report

# Открыть в браузере
mvn allure:serve
```

### Пример отчета:
- Общая статистика прохождения тестов
- Детальные шаги каждого теста
- Вложения с телом запросов и ответов
- Графики и история запусков

## ✅ Реализованные тесты

| HTTP метод | Эндпоинт | Тестовый класс | Сценарий |
|-----------|----------|----------------|----------|
| **GET** | `/disk` | `DiskInfoTest` | Получение информации о диске |
| **GET** | `/disk/resources` | `FolderTest` | Получение метаинформации о папке |
| **GET** | `/disk/resources/upload` | `UploadFileTest` | Получение ссылки для загрузки |
| **GET** | `/disk/resources/files` | `FilesListTest` | Плоский список файлов с пагинацией |
| **PUT** | `/disk/resources` | `FolderTest` | Создание новой папки |
| **POST** | `/disk/resources/copy` | `CopyMoveTest` | Копирование папки |
| **DELETE** | `/disk/resources` | `FolderTest` | Удаление папки |

### 📌 Детальное описание:

#### `DiskInfoTest`
- ✅ Получение информации о диске (200)
- ✅ Проверка обязательных полей (`total_space`, `used_space`, `trash_size`)
- ✅ Корректность значений (положительные числа)

#### `FolderTest`
- ✅ Создание новой папки
- ✅ Создание папки по существующему пути (409)
- ✅ Удаление существующей папки
- ✅ Удаление несуществующей папки (404)
- ✅ Получение информации о папке

#### `CopyMoveTest`
- ✅ Копирование пустой папки
- ✅ Копирование с перезаписью
- ✅ Копирование несуществующего ресурса (404)
- ✅ Перемещение через copy + delete

#### `UploadFileTest`
- ✅ Получение ссылки для загрузки файла
- ✅ Проверка структуры ответа (href, method)
- ✅ Загрузка в несуществующую папку (409)

#### `FilesListTest`
- ✅ Пагинация с разными лимитами (1, 5, 10, 20, 50)
- ✅ Пагинация с offset (параметризованные тесты)

## 🎯 Особенности реализации

- **Кастомные ассерты** — каждый шаг проверки логируется в Allure (`@Step`)
- **Allure шаги** — детализация выполнения тестов через `Allure.step()`
- **Чистка данных** — автоматическое удаление тестовых папок после каждого теста (`@AfterEach`)
- **Параметризация** — тесты с разными наборами данных (`@ParameterizedTest`, `@ValueSource`, `@CsvSource`)
- **Уникальные имена** — избегание конфликтов при параллельном запуске (`System.currentTimeMillis()`)
- **URL-кодирование** — ручное кодирование путей для корректной работы API

## 📦 Зависимости

Все зависимости управляются через Maven:

```xml
<!-- JUnit 5 - тестирование -->
<!-- REST Assured - HTTP клиент -->
<!-- Allure - отчетность -->
<!-- Jackson - JSON парсинг -->
```
## 👤 Контакты

По вопросам и предложениям:

- **GitHub**: [@proximacentauri11](https://github.com/proximacentauri11)
- **Telegram**: [@proximacentauri1](https://t.me/proximacentauri1)
- **Email**: dfalin1993@gmail.com

---


---
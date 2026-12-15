# EsteMagnet — Интернет-магазин фотомагнитов со своими фото

Простой и современный интернет-магазин для заказа фотомагнитов с загрузкой и кадрированием собственных фотографий (без онлайн-оплаты — оформление заявки с подтверждением менеджером).

## Стек технологий
- **Frontend:** Vue 3, Vite, TypeScript, Pinia, Vue Router, Tailwind CSS v4
- **Backend:** Java 21, Spring Boot 3.4, Spring Data JPA, Flyway
- **Database:** PostgreSQL 16

## Основной функционал
1. **Витрина и каталог** — форматы магнитов (5×5 см, 6.5×6.5 см, 6.5×9 см Polaroid, гибкие 10×10 см, магнит-пазл, подарочный набор).
2. **Онлайн-конструктор магнитов** (`/create/:slug`):
   - выбор формата, размера набора (6 / 9 / 12 / 18 шт.), покрытия (глянец / матовый) и белой рамки Polaroid;
   - загрузка сразу нескольких фотографий (drag & drop);
   - интерактивное кадрирование, зум, поворот на 90° и фильтры на HTML5 Canvas;
   - превью набора «на холодильнике» и автозаполнение оставшихся слотов.
3. **Корзина** — выдвижная панель с сохранением в `localStorage` и расчётом суммы.
4. **Оформление заказа без оплаты** (`/checkout`) — сохраняет заказ, позиции и загруженные фото в PostgreSQL и выдаёт номер заказа (`EM-2026-XXXX`).
5. **Панель заказов (Админка)** (`/admin`) — просмотр всех заказов, смена статусов (`NEW`, `CONFIRMED`, `IN_PRODUCTION`, `READY`, `COMPLETED`, `CANCELLED`) и скачивание готовых откадрированных фото для печати.

## Запуск проекта

### 1. Запустите PostgreSQL
Через Docker Compose:
```bash
docker compose up -d
```
Или локально в PostgreSQL создайте базу `estemagnet` (пользователь `estemagnet`, пароль `estemagnet_secret`) — либо переопределите переменные окружения `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

### 2. Запустите Backend (Spring Boot)
```bash
cd backend
JAVA_HOME=/opt/homebrew/opt/openjdk@21 gradle bootRun
```
Backend поднимется на `http://localhost:8080`, Flyway автоматически создаст таблицы и наполнит каталог 6 товарами.

### 3. Запустите Frontend (Vue 3)
```bash
cd frontend
npm install
npm run dev
```
Откройте `http://localhost:5173`.

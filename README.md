# URL Shortener Service

## Фронтенд: https://dmitrygavelya.github.io/url-shortener
## Основной сервер: https://url-shortener.ru
## Swagger документация: https://url-shortener.ru/swagger-ui/index.html

## Описание

Сервис для сокращения длинных URL-адресов с веб-интерфейсом и REST API. 
Позволяет преобразовывать длинные ссылки в короткие и регулировать их длину.

## Возможности
- **Сокращение URL** - преобразование длинных ссылок в короткие коды
- **Выбор длины** - настройка длины короткого кода (5-10 символов)
- **Мгновенные редиректы** - быстрый переход по коротким ссылкам (Благодаря кешированию с помощью Redis)
- **Сохранение состояния сервиса** - после перезапуска сервера данные сохраняются (PostgreSQL как основная БД)
- **Возможность масштабирования** - запуск нескольких реплик приложения

## Технологии

- **Backend**: Java 17, Spring Boot, PostgreSQL, Redis, Flyway, Maven, Swagger, Logger
- **Tests**: Junit, Mockito, Jacoco, Testcontainers
- **Infrastructure**: Docker, Docker Compose, Nginx, SSL
- **CI/CD**: GitHub Actions
- **Deploy**: HostVDS

### 1. Запуск в production
```
git clone https://github.com/DmitryGavelya/url-shortener-service
cd url-shortener-service
```

## Создайте файл `.env` в корне проекта и укажите в следующем виде:
```
REDIS_PASSWORD=...
POSTGRES_DB=...
POSTGRES_USER=...
POSTGRES_PASSWORD=...
```

## Запуск контейнеров:

```
docker compose up -d
```

## Настройка безопасности (фаервол)

- Порты 80 и 443 должны быть открыты для доступа извне (для nginx)
- SSH (порт 22) должен быть открыт для администратора
- Порты PostgreSQL и Redis по умолчанию закрыты для всех
- 
```
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw deny 5432
sudo ufw deny 6379
sudo ufw allow from 93.175.4.195 to any port 5432
sudo ufw allow from 93.175.4.195 to any port 6379
sudo ufw enable
```

## Подключение к БД происходит через ssh

## 2. Запуск локально

# Запуск баз данных

Запустить docker-compose локально для Redis, PostgreSQL
```
docker compose -f docker-compose-dev.yml up -d
```
Запустить Spring Boot локально 
```
mvn spring-boot:run
```

## 3. Запуск фронтенда

## Склонировать репозиторий и запустить
```
git clone https://github.com/DmitryGavelya/url-shortener.git
cd frontend
npm install
npm start
```

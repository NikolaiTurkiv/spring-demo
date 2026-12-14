# Sentiment API

Учебное REST API на Java 21 и Spring Boot. Принимает короткий текст и возвращает тональность, числовую оценку и количество учтённых слов.

## API

`GET /api/sentiment?text=...`

```sh
curl "http://localhost:8080/api/sentiment?text=I%20love%20this%20project"
```

Ответ:

```json
{"text":"I love this project","sentiment":"positive","score":1,"matchedTokens":1}
```

Также доступен `POST /api/sentiment` с JSON-телом `{"text":"..."}`. Пустой текст и текст длиннее 2000 символов отклоняются.

Для локального запуска собери контейнер и запусти его:

```sh
docker build -t spring-demo:local .
docker run --rm -p 8080:8080 spring-demo:local
```

## Kubernetes и мониторинг

Манифесты в `k8s/` описывают Deployment с тремя репликами, Service, Ingress, HPA и сбор метрик через Prometheus Operator. HPA масштабирует приложение от 3 до 5 реплик при целевой загрузке CPU 70%. Конфигурация Prometheus/Grafana и ConfigMap дашборда также находятся в `k8s/`.

Служебные endpoints приложения: `/actuator/health` и `/actuator/prometheus`.

## Структура проекта

- `src/main/java/` — REST API и обработка тональности.
- `src/main/resources/application.yaml` — настройки Spring Boot Actuator и метрик.
- `Dockerfile` — многоступенчатая сборка образа с сокращённой Java runtime.
- `k8s/spring-demo.yaml` — приложение и ресурсы Kubernetes.
- `k8s/service-monitor.yaml` — обнаружение метрик Prometheus Operator.
- `k8s/monitoring-values.yaml` — параметры Helm chart мониторинга.
- `k8s/grafana.yaml` — текстовая конфигурация дашборда Grafana.

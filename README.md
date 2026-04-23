![Imagem](https://drive.google.com/uc?export=view&id=1Acw9MF_0sZGEXGTHdDe9oQh3nlMhdL04)

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring%20AI-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)
![Microsserviços](https://img.shields.io/badge/Microsserviços-0052CC?style=for-the-badge)
![H2 Database](https://img.shields.io/badge/H2%20Database-4479A1?style=for-the-badge)
![Gradle](https://img.shields.io/badge/Gradle-02303A.svg?style=for-the-badge&logo=Gradle&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-BC0404.svg?style=for-the-badge&logo=lombok&logoColor=white)

## Plataforma de recomendação de restaurantes

Desenvolvida com arquitetura de microsserviços, Spring Boot 4, Spring Cloud e Spring AI. O sistema sugere restaurantes com base no perfil do usuário e gera sugestões narrativas via inteligência artificial.

***

## 🧩 Serviços

### Eureka Server — `porta 8761`
Servidor de descoberta de serviços. Todos os microserviços se registram automaticamente ao subir. O painel de monitoramento fica disponível em `http://localhost:8761`.

### RestaurantService — `porta 8081`
Gerencia o catálogo de restaurantes com filtros por categoria, localização e avaliação mínima. Popula dados de seed automaticamente ao iniciar.

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/restaurants` | Lista todos os restaurantes |
| GET | `/restaurants?category=JAPANESE&location=São Paulo` | Filtra por categoria e localização |
| GET | `/restaurants?minRating=4.5` | Filtra por avaliação mínima |
| GET | `/restaurants/{id}` | Busca restaurante por ID |
| POST | `/restaurants` | Cadastra novo restaurante |
| PUT | `/restaurants/{id}` | Atualiza restaurante |
| DELETE | `/restaurants/{id}` | Remove restaurante |

### UserService — `porta 8082`
Gerencia usuários e suas preferências gastronômicas (culinária, faixa de preço e localização).

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/users` | Lista todos os usuários |
| GET | `/users/{id}` | Busca usuário por ID |
| POST | `/users` | Cadastra novo usuário |
| PUT | `/users/{id}` | Atualiza usuário |
| PATCH | `/users/{id}/preferences` | Atualiza somente as preferências |
| DELETE | `/users/{id}` | Remove usuário |

### RecommendationService — `porta 8083`
Orquestra a geração de recomendações personalizadas. Consulta o `user-service` e o `restaurant-service` via Load Balancer, envia um prompt ao Groq (Spring AI) e publica o evento no RabbitMQ.

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/recommendations/user/{userId}` | Gera recomendação personalizada para o usuário |
| POST | `/recommendations/ai` | Gera sugestão livre com contexto enviado no body |

**Body do POST `/recommendations/ai`:**
```json
{
  "context": "quero japonês barato em São Paulo"
}
```

***

## ⚙️ Requisitos Técnicos Implementados

| Requisito | Implementação |
|-----------|---------------|
| Netflix Eureka | `eureka-server` + `@EnableEurekaServer`; todos os serviços com `spring-cloud-starter-netflix-eureka-client` |
| Spring Retry | `@EnableRetry` + `@Retryable` nos clients e no `RecommendationService` |
| Exponential Backoff | `@Retryable(multiplier = 2.0, delay = 1000, maxDelay = 10000)` + `RetryTemplate` programático no `AppConfig` |
| Spring AI | `ChatClient.Builder` com modelo Groq configurado no `application.yml` |
| Spring Cloud LoadBalancer | `@LoadBalanced RestTemplate` no `AppConfig` resolvendo `http://restaurant-service` e `http://user-service` |
| RabbitMQ (mensageria assíncrona) | `recommendation-service` publica `RecommendationEvent`; `user-service` consome via `@RabbitListener` |

***

## 🔁 Estratégia de Retry com Exponential Backoff

Todos os clients do `recommendation-service` usam `@Retryable` com backoff exponencial:

```
Tentativa 1 → falha → aguarda 1000ms
Tentativa 2 → falha → aguarda 2000ms  (×2)
Tentativa 3 → falha → aguarda 4000ms  (×2, cap 10000ms)
                    → lança exceção
```

***

## 📨 Mensageria com RabbitMQ

Após gerar cada recomendação, o `recommendation-service` publica um evento assíncrono:

```json
{
  "userId": 1,
  "userName": "Gabriel",
  "restaurantNames": ["Sushi Hiroshi", "Temakeria Paulista"],
  "occurredAt": "2026-04-23T08:43:44"
}
```

O `user-service` consome esse evento via `@RabbitListener` e o registra no log. A falha no RabbitMQ **não interrompe** a resposta ao cliente — é tratada com `try/catch` no `publishEvent()`.

| Configuração | Valor |
|---|---|
| Exchange | `recommendation.exchange` (TopicExchange) |
| Fila | `recommendation.created` (durable) |
| Routing Key | `recommendation.key` |
| Converter | `JacksonJsonMessageConverter` (Spring AMQP 4.0) |

***

## 🤖 Configuração do Modelo de IA (Groq)

O `recommendation-service` utiliza a API do **Groq** como provider de inteligência artificial via Spring AI. O Groq oferece inferência de alta velocidade com modelos open-source de última geração.

| Parâmetro | Valor |
|---|---|
| Provider | Groq (`https://api.groq.com/openai`) |
| Modelo | `llama-3.3-70b-versatile` |
| Temperature | `0.7` |
| Max Tokens | `600` |

### Por que esses valores?

- **`llama-3.3-70b-versatile`** — modelo da Meta com 70 bilhões de parâmetros, otimizado para tarefas de linguagem natural como recomendações e geração de texto contextualizado.
- **`temperature: 0.7`** — equilíbrio entre criatividade e coerência nas sugestões. Valores mais altos (>0.9) geram respostas mais criativas porém menos precisas; valores mais baixos (<0.5) geram respostas mais determinísticas.
- **`max-tokens: 600`** — suficiente para uma sugestão narrativa completa em até 3 parágrafos sem desperdiçar tokens desnecessários.

## 🚀 Como Executar

### Pré-requisitos

- Java 21
- Docker (para o RabbitMQ) ou RabbitMQ instalado localmente
- Chave de API do Groq: `https://console.groq.com`

### 1. Subir o RabbitMQ

```bash
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3-management
```

Painel disponível em `http://localhost:15672` — usuário `guest`, senha `guest`.

### 2. Configurar a API Key do Groq

```powershell
# Windows PowerShell
$env:GROQ_API_KEY = "gsk_sua_chave_aqui"
```

```bash
# Linux / macOS
export GROQ_API_KEY="gsk_sua_chave_aqui"
```

### 3. Iniciar os serviços na ordem correta

Abra um terminal para cada serviço:

```bash
# Terminal 1 — sempre primeiro
cd eureka-server
./gradlew bootRun

# Terminal 2
cd restaurant-service
./gradlew bootRun

# Terminal 3
cd user-service
./gradlew bootRun

# Terminal 4 — por último
cd recommendation-service
./gradlew bootRun
```

### 4. Verificar o Eureka Dashboard

Acesse `http://localhost:8761` e confirme que os três serviços aparecem como `UP` antes de realizar requisições ao `recommendation-service`.

***

## 🧪 Testando com Insomnia

### Recomendação personalizada
```
GET http://localhost:8083/recommendations/user/1
```

### Sugestão livre via IA
```
POST http://localhost:8083/recommendations/ai
Content-Type: application/json

{
  "context": "quero um restaurante italiano romântico em São Paulo"
}
```

### Exemplo de resposta
```json
{
  "userId": 1,
  "userName": "Gabriel",
  "restaurants": [
    {
      "id": 3,
      "name": "Trattoria Bella Napoli",
      "category": "ITALIAN",
      "location": "São Paulo",
      "rating": 4.8,
      "priceRange": "MEDIUM"
    }
  ],
  "aiSuggestion": "Com base no seu perfil, a Trattoria Bella Napoli é uma excelente escolha..."
}
```

***

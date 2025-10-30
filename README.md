# 🔗 URL Shortener Service

> Serviço RESTful de encurtamento de URLs desenvolvido com Java 21, Spring Boot 3 e MySQL

![Java](https://img.shields.io/badge/Java-21-orange?style=flat&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen?style=flat&logo=spring)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=flat&logo=mysql)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat&logo=docker)

---

## 📋 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades](#-funcionalidades)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Pré-requisitos](#-pré-requisitos)
- [Instalação e Execução](#-instalação-e-execução)
- [Endpoints da API](#-endpoints-da-api)
- [Exemplos de Uso](#-exemplos-de-uso)
- [Estrutura do Banco de Dados](#-estrutura-do-banco-de-dados)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Melhorias Futuras](#-melhorias-futuras)

---

## 🎯 Sobre o Projeto

Este projeto implementa um **serviço de encurtamento de URLs** similar ao Bitly ou TinyURL. Ele permite criar, recuperar, atualizar e deletar URLs curtas, além de rastrear estatísticas de acesso.

### Problema Resolvido
URLs longas são difíceis de compartilhar e memorizar. Este serviço gera códigos curtos e únicos (6 caracteres) que redirecionam para URLs originais, facilitando o compartilhamento em redes sociais, mensagens e documentos.

---

## ✨ Funcionalidades

- ✅ **Criar URL curta** - Gera código único de 6 caracteres alfanuméricos
- ✅ **Recuperar URL original** - Busca URL original pelo código curto
- ✅ **Atualizar URL** - Modifica a URL de destino mantendo o código
- ✅ **Deletar URL** - Remove URLs do sistema
- ✅ **Estatísticas de acesso** - Rastreia quantas vezes cada URL foi acessada
- ✅ **Validação de entrada** - Garante URLs válidas com protocolo HTTP/HTTPS
- ✅ **Tratamento de erros** - Retorna mensagens claras e status codes apropriados
- ✅ **Códigos únicos** - Usa SecureRandom para evitar colisões
- ✅ **Persistência** - Dados armazenados em MySQL com JPA/Hibernate

---

## 🛠️ Tecnologias Utilizadas

### Backend
- **Java 21** - Linguagem de programação
- **Spring Boot 3.2.0** - Framework web
- **Spring Data JPA** - Abstração de persistência
- **Hibernate** - ORM (Object-Relational Mapping)
- **Bean Validation** - Validação de dados
- **Lombok** - Redução de boilerplate code

### Banco de Dados
- **MySQL 8.0** - Banco de dados relacional
- **HikariCP** - Connection pool de alta performance

### DevOps
- **Docker & Docker Compose** - Containerização
- **Maven** - Gerenciamento de dependências e build

---

## 🏗️ Arquitetura

O projeto segue uma **arquitetura em camadas** (Layered Architecture):

```
┌─────────────────────────────────────┐
│         Controller Layer            │  ← REST Endpoints (HTTP)
│      (UrlController.java)           │
├─────────────────────────────────────┤
│          Service Layer              │  ← Regras de Negócio
│       (UrlService.java)             │     - Geração de códigos
│                                     │     - Validações
├─────────────────────────────────────┤
│        Repository Layer             │  ← Acesso a Dados (JPA)
│     (UrlRepository.java)            │
├─────────────────────────────────────┤
│         Database Layer              │  ← MySQL
│           (urls table)              │
└─────────────────────────────────────┘
```

### Padrões de Projeto Utilizados

- **Repository Pattern** - Abstração do acesso a dados
- **DTO Pattern** - Transferência de dados entre camadas
- **Dependency Injection** - Inversão de controle via Spring
- **Global Exception Handler** - Tratamento centralizado de erros

---

## 📦 Pré-requisitos

- **Java 21** ou superior
- **Maven 3.8+**
- **Docker e Docker Compose** (para rodar o MySQL)
- **Git**

### Verificar versões instaladas:

```bash
java -version    # Deve mostrar Java 21
mvn -version     # Deve mostrar Maven 3.8+
docker --version # Para rodar MySQL em container
```

---

## 🚀 Instalação e Execução

### Opção 1: MySQL no Docker + Aplicação Local (Recomendado para desenvolvimento)

```bash
# 1. Clone o repositório
git clone https://github.com/seu-usuario/url-shortener.git
cd url-shortener

# 2. Inicie apenas o MySQL via Docker
docker-compose up -d mysql

# 3. Execute a aplicação com Maven
mvn spring-boot:run
```

### Opção 2: Tudo com Docker

```bash
# 1. Clone o repositório
git clone https://github.com/seu-usuario/url-shortener.git
cd url-shortener

# 2. Execute tudo com Docker Compose
docker-compose up --build
```

### Opção 3: MySQL Local

Se você já tem MySQL instalado localmente:

```bash
# 1. Certifique-se de que o MySQL está rodando
sudo systemctl start mysql

# 2. Execute a aplicação
mvn spring-boot:run
```

A aplicação estará disponível em: **http://localhost:8080**

---

## 📡 Endpoints da API

### Base URL
```
http://localhost:8080
```

---

### 1️⃣ Criar URL Curta

**POST** `/shorten`

Cria uma nova URL curta com código único gerado automaticamente.

**Request Body:**
```json
{
  "url": "https://www.example.com/alguma/url/muito/longa"
}
```

**Response:** `201 Created`
```json
{
  "id": "1",
  "url": "https://www.example.com/alguma/url/muito/longa",
  "shortCode": "aB3xY9",
  "createdAt": "2025-10-15T18:30:00",
  "updatedAt": "2025-10-15T18:30:00"
}
```

**Regras de Validação:**
- URL não pode estar vazia
- URL deve começar com `http://` ou `https://`

**Erros Possíveis:**
- `400 Bad Request` - URL inválida ou vazia
  ```json
  {
    "url": "URL deve começar com http:// ou https://"
  }
  ```

---

### 2️⃣ Recuperar URL Original

**GET** `/shorten/{shortCode}`

Retorna a URL original e **incrementa automaticamente o contador de acessos**.

**Exemplo:**
```
GET /shorten/aB3xY9
```

**Response:** `200 OK`
```json
{
  "id": "1",
  "url": "https://www.example.com/alguma/url/muito/longa",
  "shortCode": "aB3xY9",
  "createdAt": "2025-10-15T18:30:00",
  "updatedAt": "2025-10-15T18:30:00"
}
```

**Erros Possíveis:**
- `404 Not Found` - Código curto não encontrado
  ```json
  {
    "message": "URL curta não encontrada"
  }
  ```

---

### 3️⃣ Atualizar URL

**PUT** `/shorten/{shortCode}`

Atualiza a URL de destino mantendo o mesmo código curto.

**Request Body:**
```json
{
  "url": "https://www.novo-destino.com"
}
```

**Response:** `200 OK`
```json
{
  "id": "1",
  "url": "https://www.novo-destino.com",
  "shortCode": "aB3xY9",
  "createdAt": "2025-10-15T18:30:00",
  "updatedAt": "2025-10-15T18:35:00"
}
```

**Observação:** O campo `updatedAt` é atualizado automaticamente.

**Erros Possíveis:**
- `400 Bad Request` - URL inválida
- `404 Not Found` - Código curto não encontrado

---

### 4️⃣ Deletar URL

**DELETE** `/shorten/{shortCode}`

Remove permanentemente uma URL curta do sistema.

**Exemplo:**
```
DELETE /shorten/aB3xY9
```

**Response:** `204 No Content`

Nenhum conteúdo é retornado em caso de sucesso.

**Erros Possíveis:**
- `404 Not Found` - Código curto não encontrado

---

### 5️⃣ Obter Estatísticas

**GET** `/shorten/{shortCode}/stats`

Retorna estatísticas de acesso da URL (não incrementa o contador).

**Exemplo:**
```
GET /shorten/aB3xY9/stats
```

**Response:** `200 OK`
```json
{
  "id": "1",
  "url": "https://www.example.com",
  "shortCode": "aB3xY9",
  "createdAt": "2025-10-15T18:30:00",
  "updatedAt": "2025-10-15T18:30:00",
  "accessCount": 42
}
```

**Erros Possíveis:**
- `404 Not Found` - Código curto não encontrado

---

## 🧪 Exemplos de Uso

### Usando cURL

```bash
# 1. Criar URL curta
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://www.google.com"}'

# Resposta: {"id":"1","url":"https://www.google.com","shortCode":"aB3xY9",...}

# 2. Buscar URL original (substitua aB3xY9 pelo código retornado)
curl http://localhost:8080/shorten/aB3xY9

# 3. Buscar novamente (incrementa contador)
curl http://localhost:8080/shorten/aB3xY9

# 4. Ver estatísticas
curl http://localhost:8080/shorten/aB3xY9/stats

# Resposta: {...,"accessCount":2}

# 5. Atualizar URL
curl -X PUT http://localhost:8080/shorten/aB3xY9 \
  -H "Content-Type: application/json" \
  -d '{"url":"https://www.github.com"}'

# 6. Deletar URL
curl -X DELETE http://localhost:8080/shorten/aB3xY9

# 7. Tentar buscar URL deletada (retorna 404)
curl http://localhost:8080/shorten/aB3xY9
```

### Testando Validações

```bash
# URL sem protocolo (retorna erro 400)
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"google.com"}'

# Resposta: {"url":"URL deve começar com http:// ou https://"}

# URL vazia (retorna erro 400)
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":""}'

# Resposta: {"url":"URL não pode estar vazia"}

# Código inexistente (retorna erro 404)
curl http://localhost:8080/shorten/naoexiste

# Resposta: {"message":"URL curta não encontrada"}
```

---

## 🗄️ Estrutura do Banco de Dados

### Tabela: `urls`

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| `id` | BIGINT | PK, Auto Increment | Identificador único |
| `url` | VARCHAR(2048) | NOT NULL | URL original |
| `short_code` | VARCHAR(10) | NOT NULL, UNIQUE | Código curto único |
| `created_at` | DATETIME | NOT NULL | Data de criação |
| `updated_at` | DATETIME | NOT NULL | Data da última atualização |
| `access_count` | BIGINT | NOT NULL, DEFAULT 0 | Número de acessos |

### Índices
- **Primary Key:** `id`
- **Unique Index:** `short_code`

### Script SQL de Criação

```sql
CREATE TABLE urls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(10) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    access_count BIGINT NOT NULL DEFAULT 0
);
```

### Exemplo de Dados

```sql
SELECT * FROM urls;
```

| id | url | short_code | created_at | updated_at | access_count |
|----|-----|------------|------------|------------|--------------|
| 1 | https://www.google.com | aB3xY9 | 2025-10-15 18:30:00 | 2025-10-15 18:30:00 | 15 |
| 2 | https://www.github.com | xY7zK2 | 2025-10-15 18:35:00 | 2025-10-15 18:35:00 | 8 |

---

## 📁 Estrutura do Projeto

```
url-shortener/
├── src/
│   ├── main/
│   │   ├── java/com/urlshortener/
│   │   │   ├── controller/
│   │   │   │   └── UrlController.java          # REST Endpoints
│   │   │   ├── service/
│   │   │   │   └── UrlService.java             # Lógica de negócio
│   │   │   ├── repository/
│   │   │   │   └── UrlRepository.java          # Acesso a dados
│   │   │   ├── model/
│   │   │   │   └── Url.java                    # Entidade JPA
│   │   │   ├── dto/
│   │   │   │   ├── CreateUrlRequest.java       # DTO para criação
│   │   │   │   ├── UpdateUrlRequest.java       # DTO para atualização
│   │   │   │   ├── UrlResponse.java            # DTO de resposta
│   │   │   │   ├── UrlStatsResponse.java       # DTO de estatísticas
│   │   │   │   └── ErrorResponse.java          # DTO de erro
│   │   │   ├── exception/
│   │   │   │   ├── UrlNotFoundException.java   # Exception customizada
│   │   │   │   └── GlobalExceptionHandler.java # Handler global
│   │   │   └── UrlShortenerApplication.java    # Classe principal
│   │   └── resources/
│   │       └── application.properties          # Configurações
│   └── test/
│       └── java/com/urlshortener/
│           └── UrlShortenerApplicationTests.java
├── Dockerfile                                   # Build da aplicação
├── docker-compose.yml                           # Orquestração Docker
├── pom.xml                                      # Dependências Maven
├── README.md                                    # Este arquivo
└── GUIA_ENTREVISTA.md                          # Guia para entrevistas
```

---

## 🔄 Melhorias Futuras

### Backend
- [ ] **Autenticação e Autorização** - JWT para proteger endpoints
- [ ] **Rate Limiting** - Limitar requisições por IP/usuário
- [ ] **Expiração de URLs** - TTL (Time To Live) configurável
- [ ] **Customização de códigos** - Permitir códigos personalizados
- [ ] **QR Code** - Geração automática de QR codes
- [ ] **Analytics Avançados** - Geolocalização, dispositivos, navegadores
- [ ] **Cache** - Redis para URLs mais acessadas
- [ ] **Testes** - Cobertura de testes unitários e de integração

### Frontend
- [ ] **Interface Web** - Dashboard para criar e gerenciar URLs
- [ ] **Gráficos** - Visualização de estatísticas
- [ ] **Histórico** - Lista de URLs criadas por usuário
- [ ] **Compartilhamento** - Integração com redes sociais

### DevOps
- [ ] **CI/CD** - Pipeline com GitHub Actions
- [ ] **Cloud Deploy** - AWS/GCP/Azure
- [ ] **Monitoramento** - Prometheus + Grafana
- [ ] **Logs Centralizados** - ELK Stack (Elasticsearch, Logstash, Kibana)
- [ ] **Health Checks** - Endpoint `/actuator/health`

---

## 🧰 Ferramentas Recomendadas

- **IDE:** IntelliJ IDEA, Eclipse, VS Code
- **Cliente HTTP:** Postman, Insomnia, cURL
- **Cliente MySQL:** Beekeeper Studio, DBeaver, MySQL Workbench
- **Controle de Versão:** Git + GitHub/GitLab

---

## 📝 Licença

Este projeto foi desenvolvido para fins educacionais e de portfólio.

---

## 👤 Autor

**Alexander**

- GitHub: [@seu-usuario](https://github.com/seu-usuario)
- LinkedIn: [Seu Nome](https://linkedin.com/in/seu-perfil)
- Email: seu.email@example.com

---

## 🙏 Agradecimentos

Projeto desenvolvido como demonstração de habilidades em:
- Desenvolvimento de APIs RESTful
- Arquitetura em camadas
- Persistência com JPA/Hibernate
- Containerização com Docker
- Boas práticas de desenvolvimento Java/Spring Boot

---

**⭐ Se este projeto foi útil para você, considere dar uma estrela no repositório!**# url-shortener

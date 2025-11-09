# 🎤 Guia de Entrevista - URL Shortener Project

> Guia completo para apresentar o projeto URL Shortener em entrevistas técnicas

---

## 📋 Índice

1. [Apresentação Inicial](#-apresentação-inicial-2-3-minutos)
2. [Decisões Técnicas](#-decisões-técnicas)
3. [Perguntas Comuns e Respostas](#-perguntas-comuns-e-respostas)
4. [Conceitos Importantes](#-conceitos-importantes-para-mencionar)
5. [Demonstração ao Vivo](#-demonstração-ao-vivo)
6. [Perguntas para o Entrevistador](#-perguntas-para-fazer-ao-entrevistador)
7. [Troubleshooting](#-troubleshooting-durante-a-entrevista)

---

## 🎯 Apresentação Inicial (2-3 minutos)

### Script Recomendado

> "Desenvolvi um **serviço RESTful de encurtamento de URLs** usando **Java 21** e **Spring Boot 3**. O sistema permite criar códigos curtos únicos de **6 caracteres** que redirecionam para URLs longas, similar ao Bitly ou TinyURL.
>
> Implementei **operações CRUD completas**: criar, buscar, atualizar e deletar URLs curtas. Também incluí um sistema de **rastreamento de estatísticas** que conta quantas vezes cada URL foi acessada.
>
> Para garantir qualidade, implementei **validações robustas** de entrada, usando Bean Validation para garantir que apenas URLs válidas com protocolo HTTP/HTTPS sejam aceitas. O tratamento de erros é centralizado com um Global Exception Handler que retorna mensagens claras e status codes apropriados.
>
> A arquitetura segue o padrão de **camadas bem definidas**: Controller para endpoints REST, Service para lógica de negócio, Repository para acesso a dados e uma entidade JPA mapeada para MySQL. Usei **DTOs** para separar as representações de dados entre as camadas.
>
> O projeto está completamente **containerizado com Docker**, facilitando o setup e deploy. Posso rodar tudo com um único comando `docker-compose up`."

### Pontos-Chave para Enfatizar

✅ **Tecnologias Modernas** - Java 21, Spring Boot 3, MySQL 8  
✅ **Arquitetura Limpa** - Separação de responsabilidades em camadas  
✅ **Qualidade de Código** - Validações, tratamento de erros, DTOs  
✅ **DevOps Ready** - Docker, fácil de deployar  
✅ **Funcional e Completo** - CRUD + estatísticas + validações

---

## 🤔 Decisões Técnicas

### Por que Spring Boot?

**Resposta:**
> "Escolhi Spring Boot por três razões principais:
>
> 1. **Produtividade** - Com auto-configuração, posso focar na lógica de negócio sem gastar tempo com configurações XML ou boilerplate code
>
> 2. **Ecossistema Maduro** - Spring Data JPA simplifica o acesso a dados, Bean Validation traz validações declarativas, e o Spring MVC já fornece toda infraestrutura REST
>
> 3. **Padrão da Indústria** - É amplamente usado em aplicações enterprise, tem uma comunidade enorme e documentação excelente
>
> Além disso, o Spring Boot facilita testes de integração com `@SpringBootTest` e tem ótima integração com Docker."

---

### Por que MySQL?

**Resposta:**
> "Escolhi MySQL porque:
>
> 1. **Confiabilidade** - É um banco de dados maduro, estável e battle-tested em produção
>
> 2. **ACID Compliance** - Garante consistência dos dados, especialmente importante quando geramos códigos únicos
>
> 3. **Performance** - HikariCP (connection pool padrão do Spring Boot) oferece excelente performance para leitura/escrita
>
> 4. **Familiaridade** - É amplamente usado na indústria e fácil de operar/monitorar
>
> Para este projeto, um banco relacional faz sentido porque temos relacionamentos bem definidos e precisamos de transações ACID. Se a aplicação crescesse muito, poderíamos considerar adicionar cache com Redis para URLs mais acessadas."

---

### Como você garante que os códigos curtos são únicos?

**Resposta:**
> "Implementei uma abordagem de **múltiplas camadas de proteção**:
>
> **Camada 1 - Geração:**
> - Uso `SecureRandom` para gerar códigos alfanuméricos de 6 caracteres
> - Com 62 caracteres possíveis (a-z, A-Z, 0-9), temos 62^6 = ~56 bilhões de combinações
>
> **Camada 2 - Verificação em Loop:**
> ```java
> do {
>     shortCode = generateShortCode();
> } while (urlRepository.existsByShortCode(shortCode));
> ```
> Antes de salvar, verifico se o código já existe no banco
>
> **Camada 3 - Constraint UNIQUE:**
> A coluna `short_code` tem constraint UNIQUE no MySQL, garantindo integridade mesmo em casos raros de condição de corrida
>
> **Para Escala Maior:**
> Se o sistema precisasse escalar para bilhões de URLs, eu consideraria:
> - Geração sequencial com base64 encoding
> - Serviço distribuído de geração de IDs (ex: Twitter Snowflake)
> - Sharding por faixas de códigos"

---

### Como você lidaria com grande volume de acessos?

**Resposta:**
> "Para escalar o sistema, implementaria várias estratégias:
>
> **1. Cache (Redis)**
> - Cache das URLs mais acessadas em memória
> - TTL configurável
> - Reduz latência e carga no banco
>
> **2. Read Replicas**
> - Master para escritas, replicas para leituras
> - 90% das operações são GET, então isso ajuda muito
>
> **3. Connection Pooling**
> - Já uso HikariCP, mas ajustaria tamanho do pool
> - Monitoraria métricas de conexões
>
> **4. Escala Horizontal**
> - Múltiplas instâncias da aplicação atrás de load balancer
> - Stateless por design, então escala facilmente
>
> **5. CDN**
> - Se tivesse frontend, usaria CloudFlare ou similar
> - Reduz latência global
>
> **6. Índices Otimizados**
> - Já tenho índice UNIQUE em `short_code`
> - Adicionaria índices compostos se necessário
>
> **7. Monitoramento**
> - Prometheus para métricas
> - Alertas para latência/erro
> - APM para identificar gargalos"

---

## 💬 Perguntas Comuns e Respostas

### 1. "Como você testaria esta aplicação?"

**Resposta:**
> "Implementaria uma pirâmide de testes completa:
>
> **Testes Unitários (JUnit 5 + Mockito)**
> - Service layer: mockar repository, testar lógica de negócio
> - Validações: testar cenários válidos e inválidos
> - Geração de códigos: garantir unicidade
>
> ```java
> @Test
> void shouldGenerateUniqueShortCode() {
>     when(urlRepository.existsByShortCode(anyString()))
>         .thenReturn(false);
>     String code = urlService.createShortUrl(request).getShortCode();
>     assertThat(code).hasSize(6);
> }
> ```
>
> **Testes de Integração (SpringBootTest + TestContainers)**
> - Endpoints completos com banco real
> - Validar transações e rollback
>
> ```java
> @SpringBootTest
> @AutoConfigureMockMvc
> class UrlControllerIntegrationTest {
>     @Test
>     void shouldCreateAndRetrieveUrl() throws Exception {
>         mockMvc.perform(post("/shorten")...)
>             .andExpect(status().isCreated());
>     }
> }
> ```
>
> **Testes de Carga (JMeter/Gatling)**
> - Simular 1000+ requisições simultâneas
> - Medir latência p50, p95, p99
> - Identificar gargalos de performance"

---

### 2. "E se dois códigos colidirem em produção?"

**Resposta:**
> "A probabilidade é extremamente baixa (1 em 56 bilhões na primeira tentativa), mas implementei três camadas de proteção:
>
> 1. **Loop de verificação** antes de salvar
> 2. **Constraint UNIQUE** no banco de dados
> 3. **Exception handling** para tratar `DataIntegrityViolationException`
>
> Se acontecesse:
> - O loop tentaria novamente automaticamente
> - Se o banco rejeitasse, o GlobalExceptionHandler capturaria
> - Retornaria 500 com mensagem clara, nunca deixaria em estado inconsistente
>
> Para sistemas críticos, consideraria usar IDs distribuídos (Snowflake, UUID) ao invés de geração aleatória."

---

### 3. "Como você protegeria esta API?"

**Resposta:**
> "Implementaria segurança em múltiplas camadas:
>
> **Autenticação & Autorização**
> - Spring Security com JWT
> - Cada URL pertenceria a um usuário
> - Apenas o dono pode atualizar/deletar
>
> **Rate Limiting**
> - Bucket4j ou Redis
> - Limite por IP: 100 req/hora para criar URLs
> - Protege contra abuso
>
> **Validação Avançada**
> - Blacklist de domínios maliciosos
> - Verificar se URL está ativa (HTTP HEAD request)
> - Sanitização de entrada contra XSS
>
> **HTTPS Obrigatório**
> - Força TLS 1.3
> - HSTS headers
>
> **CORS Configurado**
> ```java
> @CrossOrigin(origins = {"https://meuapp.com"})
> ```
>
> **API Keys**
> - Para integrações de terceiros
> - Diferentes quotas por plano"

---

### 4. "Quais métricas você monitoraria em produção?"

**Resposta:**
> "Monitoraria três categorias de métricas:
>
> **1. Métricas de Aplicação**
> - Taxa de criação de URLs (req/s)
> - Latência por endpoint (p50, p95, p99)
> - Taxa de erro (4xx, 5xx)
> - Taxa de colisão de códigos
> - Top URLs mais acessadas
>
> **2. Métricas de Infraestrutura**
> - CPU, memória, disco
> - Threads do Tomcat
> - Connection pool (ativo, idle, esperando)
> - Latência do banco de dados
>
> **3. Métricas de Negócio**
> - Total de URLs criadas
> - Crescimento diário
> - Taxa de conversão (cliques vs criadas)
> - Retenção de usuários
>
> **Ferramentas:**
> - Spring Boot Actuator para métricas
> - Micrometer + Prometheus para coleta
> - Grafana para dashboards
> - PagerDuty para alertas críticos"

---

### 5. "Como você lidaria com URLs expiradas?"

**Resposta:**
> "Implementaria um sistema de TTL (Time To Live):
>
> **1. Adicionar coluna no banco:**
> ```java
> @Column
> private LocalDateTime expiresAt;
> ```
>
> **2. Validar no GET:**
> ```java
> if (url.getExpiresAt() != null && 
>     LocalDateTime.now().isAfter(url.getExpiresAt())) {
>     throw new UrlExpiredException();
> }
> ```
>
> **3. Job Agendado para Limpeza:**
> ```java
> @Scheduled(cron = "0 0 2 * * ?") // 2 AM diariamente
> public void deleteExpiredUrls() {
>     urlRepository.deleteByExpiresAtBefore(LocalDateTime.now());
> }
> ```
>
> **4. Permitir Customização:**
> - Usuário pode escolher: 1 dia, 1 semana, 1 mês, permanente
> - URLs pagas nunca expiram"

---

### 6. "Por que usar DTOs ao invés de retornar a entidade diretamente?"

**Resposta:**
> "DTOs trazem vários benefícios importantes:
>
> **1. Segurança**
> - Evito expor campos sensíveis ou internos
> - Controlo exatamente o que o cliente vê
>
> **2. Flexibilidade**
> - Posso mudar a entidade sem quebrar a API
> - Diferentes DTOs para diferentes casos de uso
>
> **3. Performance**
> - Evito lazy loading exceptions
> - Não serializo relacionamentos desnecessários
>
> **4. Versionamento**
> - Facilita ter v1/UrlResponse e v2/UrlResponse
>
> **Exemplo:**
> ```java
> // Entidade tem mais campos internos
> @Entity
> class Url {
>     private Long id;
>     private String url;
>     private String shortCode;
>     private String internalNotes;  // Não expor!
>     private User owner;            // Não serializar!
> }
> 
> // DTO expõe apenas o necessário
> class UrlResponse {
>     private String id;
>     private String url;
>     private String shortCode;
> }
> ```"

---

### 7. "Como você debugaria um problema de performance em produção?"

**Resposta:**
> "Seguiria uma abordagem sistemática:
>
> **1. Identificar o Gargalo**
> - Verificar dashboards (Grafana)
> - Identificar endpoint lento
> - Verificar logs para erros
>
> **2. Coletar Dados**
> - Thread dumps para ver onde threads estão travadas
> - Heap dumps se há problema de memória
> - Query logs do MySQL para queries lentas
>
> **3. Reproduzir Localmente**
> - Usar dados reais (anonimizados)
> - Profiler (JProfiler, YourKit)
> - Encontrar hotspots
>
> **4. Hipóteses Comuns**
> - N+1 queries? → Adicionar `@EntityGraph`
> - Connection pool esgotado? → Aumentar tamanho
> - Índice faltando? → Analisar EXPLAIN do MySQL
> - Cache miss alto? → Ajustar estratégia de cache
>
> **5. Aplicar Fix e Validar**
> - Deploy gradual (canary)
> - Monitorar métricas
> - Rollback se piorar"

---

### 8. "Você prefere SQL nativo ou JPA/Hibernate?"

**Resposta:**
> "Depende do caso de uso, mas sigo esta regra:
>
> **Usar JPA quando:**
> - ✅ CRUD simples (80% dos casos)
> - ✅ Queries com poucas joins
> - ✅ Vantagens do ORM (cache L2, dirty checking)
> - ✅ Portabilidade entre bancos
>
> **Usar SQL Nativo quando:**
> - ✅ Queries complexas com múltiplas joins
> - ✅ Bulk operations (UPDATE/DELETE massivo)
> - ✅ Funções específicas do banco (window functions)
> - ✅ Performance crítica com tuning fino
>
> **Neste projeto:**
> Uso JPA porque as queries são simples:
> ```java
> findByShortCode(String code)
> existsByShortCode(String code)
> ```
>
> Mas se precisasse de analytics complexo, usaria:
> ```java
> @Query(value = "SELECT ...", nativeQuery = true)
> List<UrlStats> getTopUrlsLast30Days();
> ```"

---

## 🎓 Conceitos Importantes para Mencionar

### 1. Transações

> "Uso `@Transactional` para garantir **atomicidade**. Por exemplo, ao incrementar o contador de acessos, se algo falhar, o rollback é automático. Isso garante consistência dos dados."

```java
@Transactional
public void incrementAccessCount(String shortCode) {
    Url url = urlRepository.findByShortCode(shortCode)
        .orElseThrow(() -> new UrlNotFoundException());
    url.setAccessCount(url.getAccessCount() + 1);
    urlRepository.save(url);
}
```

---

### 2. Dependency Injection

> "Spring gerencia todas as dependências via **injeção de dependência**. Uso `@RequiredArgsConstructor` do Lombok para injeção via construtor, que é a mais recomendada por facilitar testes."

```java
@Service
@RequiredArgsConstructor
public class UrlService {
    private final UrlRepository urlRepository; // Injetado automaticamente
}
```

---

### 3. Bean Validation

> "Uso anotações declarativas para validação, o que torna o código limpo e testável."

```java
@NotBlank(message = "URL não pode estar vazia")
@Pattern(regexp = "^https?://.*", message = "URL deve começar com http:// ou https://")
private String url;
```

---

### 4. Exception Handling

> "Implementei um **handler global** com `@RestControllerAdvice` para centralizar tratamento de erros e garantir respostas consistentes."

```java
@ExceptionHandler(UrlNotFoundException.class)
public ResponseEntity<ErrorResponse> handleUrlNotFound(UrlNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new ErrorResponse(ex.getMessage()));
}
```

---

### 5. RESTful Design

> "Sigo os princípios REST: verbos HTTP corretos, status codes apropriados, recursos bem nomeados."

- **POST /shorten** → 201 Created
- **GET /shorten/{code}** → 200 OK ou 404 Not Found
- **PUT /shorten/{code}** → 200 OK ou 404
- **DELETE /shorten/{code}** → 204 No Content ou 404

---

## 🖥️ Demonstração ao Vivo

### Script de Demonstração (5 minutos)

**Preparação:**
```bash
# Terminal 1: Subir MySQL
docker-compose up -d mysql

# Terminal 2: Rodar aplicação
mvn spring-boot:run

# Abrir Beekeeper Studio conectado ao banco
```

**Passo 1: Mostrar que está rodando**
```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

**Passo 2: Criar primeira URL**
```bash
echo "=== CRIAR URL CURTA ==="
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://www.linkedin.com/in/seu-perfil"}' | jq

# Anotar o shortCode retornado (ex: aB3xY9)
```

**Passo 3: Mostrar no banco de dados**
```sql
-- No Beekeeper Studio
SELECT * FROM urls;
-- Mostrar todos os campos, especialmente access_count = 0
```

**Passo 4: Acessar a URL (incrementa contador)**
```bash
echo "=== ACESSAR URL (1ª vez) ==="
curl http://localhost:8080/shorten/aB3xY9 | jq

echo "=== ACESSAR URL (2ª vez) ==="
curl http://localhost:8080/shorten/aB3xY9 | jq
```

**Passo 5: Mostrar estatísticas**
```bash
echo "=== VER ESTATÍSTICAS ==="
curl http://localhost:8080/shorten/aB3xY9/stats | jq
# Mostrar que accessCount agora é 2
```

**Passo 6: Atualizar no banco**
```sql
-- No Beekeeper
SELECT short_code, access_count FROM urls;
-- Mostrar que access_count = 2
```

**Passo 7: Demonstrar validação**
```bash
echo "=== TESTAR VALIDAÇÃO (deve dar erro) ==="
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"google.com"}' | jq

# Mostrar erro: "URL deve começar com http:// ou https://"
```

**Passo 8: Deletar**
```bash
echo "=== DELETAR URL ==="
curl -X DELETE http://localhost:8080/shorten/aB3xY9 -v
# Mostrar status 204 No Content

echo "=== TENTAR BUSCAR DELETADA (deve dar 404) ==="
curl http://localhost:8080/shorten/aB3xY9 | jq
# Mostrar erro: "URL curta não encontrada"
```

---

## ❓ Perguntas para Fazer ao Entrevistador

Fazer boas perguntas mostra interesse e pensamento estratégico:

### Técnicas
1. "Qual é a stack tecnológica principal que o time utiliza?"
2. "Como vocês lidam com escalabilidade em serviços similares?"
3. "Vocês usam microsserviços ou monolito?"
4. "Qual é o processo de code review e CI/CD?"
5. "Como é a arquitetura de dados? SQL, NoSQL, ou ambos?"

### Processo
6. "Como é o processo de desenvolvimento? Scrum, Kanban?"
7. "Qual é a frequência de deploys em produção?"
8. "Como vocês tratam incidentes de produção?"
9. "Existe rotação de on-call?"

### Crescimento
10. "Quais são as oportunidades de aprendizado e crescimento?"
11. "O time investe em cursos/certificações?"
12. "Como é a cultura de pair programming ou mentoria?"

### Produto/Negócio
13. "Quais são os maiores desafios técnicos atuais do time?"
14. "Como vocês medem o sucesso técnico do produto?"
15. "Qual é a visão de longo prazo para este produto?"

---

## 🚨 Troubleshooting Durante a Entrevista

### Se a aplicação não subir:

**Problema: Porta 8080 ocupada**
```bash
# Verificar
sudo lsof -i :8080

# Mudar porta no application.properties
server.port=8081
```

**Problema: MySQL não conecta**
```bash
# Verificar se está rodando
docker ps | grep mysql

# Reiniciar
docker-compose restart mysql

# Ver logs
docker-compose logs mysql
```

**Problema: Erro de compilação**
```bash
# Limpar e recompilar
mvn clean install -DskipTests
```

---

### Se esquecer algum comando:

**Ter este cheatsheet aberto:**
```bash
# Criar URL
curl -X POST http://localhost:8080/shorten -H "Content-Type: application/json" -d '{"url":"https://google.com"}'

# Buscar
curl http://localhost:8080/shorten/{CODE}

# Stats
curl http://localhost:8080/shorten/{CODE}/stats

# Update
curl -X PUT http://localhost:8080/shorten/{CODE} -H "Content-Type: application/json" -d '{"url":"https://github.com"}'

# Delete
curl -X DELETE http://localhost:8080/shorten/{CODE}
```

---

## 📚 Revisão Final (Checklist pré-entrevista)

### Um dia antes:
- [ ] Testar todos os endpoints
- [ ] Rodar aplicação do zero
- [ ] Revisar decisões técnicas
- [ ] Ler este guia completamente
- [ ] Preparar ambiente (Docker, IDE, Beekeeper)

### 1 hora antes:
- [ ] Subir aplicação e testar
- [ ] Abrir Beekeeper conectado
- [ ] Ter comandos cURL prontos
- [ ] Revisar perguntas comuns
- [ ] Respirar fundo 😊

### Durante:
- [ ] Falar devagar e com clareza
- [ ] Mostrar entusiasmo pelo projeto
- [ ] Fazer perguntas inteligentes
- [ ] Ser honesto sobre o que não sabe
- [ ] Agradecer pela oportunidade

---

## 💡 Dicas Finais

1. **Seja Confiante mas Humilde** - "Implementei X, mas sei que poderia melhorar com Y"

2. **Mostre Raciocínio** - Explique o "porquê", não só o "o quê"

3. **Use Exemplos Concretos** - Sempre referencie código real do projeto

4. **Admita Limitações** - "Não implementei testes, mas aqui está como faria..."

5. **Demonstre Curiosidade** - Faça perguntas sobre como eles resolveriam

6. **Conte uma História** - "Escolhi Spring Boot porque em um projeto anterior..."

7. **Mantenha Contato Visual** - Se for presencial ou vídeo

8. **Tenha Backup** - Se demo falhar, tenha screenshots/vídeo

---

## 🎯 Frases de Impacto

Use estas frases para causar boa impressão:

- "Implementei seguindo os princípios SOLID e Clean Code"
- "Pensei em escalabilidade desde o design inicial"
- "Usei DTOs para manter a API independente da implementação interna"
- "Todas as operações são transacionais para garantir consistência"
- "O código é testável por usar injeção de dependência"
- "Segui RESTful best practices com status codes apropriados"
- "Implementei tratamento de erros robusto e mensagens claras"

---

**Boa sorte na sua entrevista! 🚀**

*Você preparou um projeto sólido. Agora é hora de brilhar!*
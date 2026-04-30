# Answer Fission — Interview Notes

A quick reference for everything used in this project, organized so you can answer common interview questions about it.

---

## 1. Elevator pitch (30 seconds)

> Answer Fission is a **microservices-based corporate Q&A platform** (Stack Overflow style). Spring Boot services for **Users/Auth**, **Questions**, **Answers**, and **Reviews (votes & reports)**, an **API Gateway** for routing, **Eureka** for service discovery, **MySQL** per service for data, **JWT** for stateless auth, and a **React + Vite + TypeScript** UI. It demonstrates modular service boundaries, inter-service calls via Feign, central routing with Spring Cloud Gateway, and stateless security across services.

---

## 2. Architecture at a glance

| Service | Port | Responsibility |
|---|---|---|
| eureka-server | 8761 | Service registry |
| api-gateway | 8080 | Edge router; load balances `/api/**` to services |
| main-service | 8081 | Users, register/login, JWT issuance |
| question-service | 8082 | Questions CRUD; internal endpoint for existence check |
| answer-service | 8083 | Answers; calls Question via Feign for validation |
| review-service | 8084 | Votes (up/down) and content reports |
| frontend (Vite) | 3000 | React SPA, proxies `/api` to gateway |

**Data:** Each service has its **own MySQL schema** (`main_db`, `question_db`, `answer_db`, `review_db`) — Database-per-Service pattern.

---

## 3. Why microservices?

- **Independent deploys** — change Question service without touching Users.
- **Tech freedom per service** (you could swap MySQL for Mongo in Review only).
- **Scale independently** — Answer service can scale separately if it gets hot.
- **Fault isolation** — Review going down doesn’t kill Q&A flow.
- **Team boundaries** — clean ownership.

**Trade-offs:** more moving parts (gateway, registry), distributed transactions are harder, observability is critical, cross-service queries become inter-service calls.

---

## 4. Spring Boot — what and why

**Used:** auto-configuration, embedded Tomcat (gateway uses Netty), Maven multi-module, `@SpringBootApplication`, profiles via `application.yml`, Actuator (`/actuator/health`).

**Bullet answers:**
- *What is Spring Boot?* Convention-over-configuration framework on top of Spring; auto-configures beans based on classpath (`@EnableAutoConfiguration`), provides starters and an embedded server.
- *Why starters?* Curated dependency BOMs (e.g. `spring-boot-starter-web`) — versions are aligned, no manual transitive juggling.
- *How does auto-config work?* `META-INF/spring.factories` (or `AutoConfiguration.imports` in Boot 3) lists conditional configurations using `@ConditionalOnClass`, `@ConditionalOnMissingBean`, etc.
- *What is `@SpringBootApplication`?* `@Configuration + @EnableAutoConfiguration + @ComponentScan`.

---

## 5. Spring Cloud (microservice plumbing)

### 5.1 Eureka (service discovery)
- `eureka-server` runs the registry; clients **register** at startup, send **heartbeats** (default 30s), and **fetch** the registry to know peers.
- Annotations: `@EnableEurekaServer` on the registry, `spring-cloud-starter-netflix-eureka-client` on services. Each `application.yml` has `eureka.client.service-url.defaultZone`.
- *Why?* Services don’t hardcode hostnames; they look up `lb://question-service` etc.

### 5.2 Spring Cloud Gateway (edge router)
- Reactive (Netty + Project Reactor).
- Routes defined in `application.yml`:
  ```
  - id: questions
    uri: lb://question-service
    predicates:
      - Path=/api/questions/**
  ```
- `lb://` means use the **Spring Cloud LoadBalancer** + Eureka to pick an instance.
- CORS configured globally so the React app can call it from a different port in dev.

### 5.3 OpenFeign (declarative HTTP client)
- Used in **answer-service** to validate a question exists before saving an answer:
  ```java
  @FeignClient(name = "question-service", path = "/internal/questions")
  public interface QuestionClient { @GetMapping("/{id}/exists") boolean exists(@PathVariable Long id); }
  ```
- `@EnableFeignClients` enabled on `AnswerServiceApplication`.
- *Why over `RestTemplate`/`WebClient`?* Interface-based, less boilerplate, integrates with discovery and load balancing automatically.

### 5.4 Spring Cloud LoadBalancer
- Replaces Ribbon (Ribbon is in maintenance). Round-robin by default; can be customized per service. Used implicitly by `lb://` URIs and Feign.

---

## 6. REST APIs

- Built with `spring-boot-starter-web` (Servlet stack, Spring MVC) on each Java service except the gateway (reactive Netty).
- Annotations used: `@RestController`, `@RequestMapping`, `@GetMapping/@PostMapping/@PutMapping/@DeleteMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`, `@Valid`.
- DTOs are **Java records** (immutable) — concise data carriers.
- Errors: `ResponseStatusException` to return proper HTTP codes (`401`, `403`, `404`, `409`, `400`).

**REST principles answered:**
- **Statelessness** — JWT carries identity, no HTTP session.
- **Resource-oriented URLs** — `/api/questions/{id}/...`.
- **Standard verbs** — POST=create, GET=read, PUT=update, DELETE=remove.

---

## 7. JPA / Hibernate / MySQL

- `spring-boot-starter-data-jpa` provides Hibernate as the JPA implementation.
- Each entity uses `@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy=IDENTITY)`, `@Column`, `@Enumerated(STRING)`, `@PreUpdate` callbacks for `updatedAt`.
- Repositories: `JpaRepository<T, ID>` — inherits `findAll`, `save`, `deleteById`, supports derived queries (`findByEmail`, `existsByEmail`, `findByQuestionIdOrderByCreatedAtAsc`) and `@Query` JPQL for aggregates (e.g. counting votes).
- Transactions via `@Transactional` on service write methods.
- `ddl-auto: update` for development; in production you’d use **Flyway/Liquibase** migrations.

**Common questions:**
- *Difference between JPA and Hibernate?* JPA is the spec; Hibernate is one implementation.
- *Lazy vs eager?* All `@ManyToOne` defaults to EAGER; collections to LAZY. Use lazy + DTO projections to avoid N+1.
- *How to fix N+1?* `@EntityGraph`, `JOIN FETCH`, or `@BatchSize`.
- *Persistence context?* Caches managed entities for the duration of a transaction; tracks dirty fields and flushes on commit.

---

## 8. Security & JWT

- Each protected service uses Spring Security with a stateless filter chain:
  ```java
  http.csrf(disable).sessionManagement(STATELESS)
      .authorizeHttpRequests(...)
      .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
  ```
- Tokens **issued in main-service** (HS256, secret from `app.jwt.secret`) using **JJWT 0.12**.
- Other services **only verify** tokens — they don’t hit the user DB. Subject claim = userId; controllers read it via `Authentication.getPrincipal()`.
- Passwords hashed with **BCrypt** via `BCryptPasswordEncoder`.

**Common interview points:**
- *Stateless vs session auth?* JWT removes server-side session state, so any service can validate independently → fits microservices.
- *Where is JWT stored?* In our SPA, `localStorage` (sufficient for a portfolio; for higher security use **HttpOnly secure cookies** + CSRF tokens).
- *Refresh tokens?* Not implemented (kept simple); production needs short access tokens + refresh tokens.
- *Why is the secret duplicated in 4 services?* Symmetric HS256. In production switch to **RS256/EdDSA** (sign in main-service with private key, verify in others with public key — no shared secret).
- *CSRF disabled — is that OK?* For pure JSON APIs called with `Authorization` header, yes. CSRF matters for cookie-based auth.

---

## 9. Maven multi-module

- Parent `pom.xml` declares `<packaging>pom</packaging>`, `<modules>`, and `<dependencyManagement>` (Spring Boot BOM, Spring Cloud BOM, JJWT versions).
- Each service inherits from the parent, declaring only the dependencies it needs.
- `mvn clean install -DskipTests` builds everything; `spring-boot-maven-plugin` packages **executable JARs** with embedded server.
- Useful flags: `-pl <module>` for one module, `-am` to also build dependencies.

---

## 10. Frontend (React + Vite + TypeScript)

- **Vite** dev server on 3000, **proxies `/api`** to the gateway in dev so there are no CORS issues.
- **React Router** for navigation, **Axios** for HTTP, simple **AuthProvider** context using React `useState/useEffect/useMemo` to share auth state and persist token in `localStorage`.
- Pages: Home (paginated questions), Login, Register, AskQuestion, QuestionDetail (with answers + voting).
- TypeScript types for API responses (e.g. `Question`, `Answer`, `VoteStats`).

**Why Vite?** Fast dev start (ESBuild for transforms), HMR, simpler than CRA. Production build via `vite build` (Rollup).

---

## 11. Java concepts you can mention

### 11.1 Java records
- Immutable DTOs (`AuthResponse`, `QuestionRequest`). Compiler generates constructor, accessors, `equals/hashCode/toString`.

### 11.2 Streams API
- `answerRepository.findByQuestionIdOrderByCreatedAtAsc(qid).stream().map(this::toResponse).toList();`

### 11.3 Optional
- `userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(...))`.

### 11.4 Functional interfaces & lambdas
- Spring config uses lambdas for `HttpSecurity` builders and CORS configurations.

### 11.5 Multi-threading & concurrency (in this app)
- The Spring MVC services use the **Tomcat thread pool** (1 request = 1 thread). The gateway uses **Netty + Project Reactor** (event-loop, non-blocking).
- Connection pooling to MySQL via **HikariCP** (default in Boot) — explicit thread pool sizing isn’t needed for the app, but you can tune `spring.datasource.hikari.maximum-pool-size`.
- *Where would I use multithreading explicitly?* For batched outbound work (e.g. notifying voters): `@Async` + `ThreadPoolTaskExecutor`, or use messaging (Kafka/RabbitMQ).
- *Reactor vs Servlet?* Servlet stack is blocking I/O per request; Reactor is non-blocking with backpressure (`Mono`, `Flux`). Gateway suits Reactor because it mostly proxies.

**Concurrency safety in our DB ops:**
- Vote uniqueness enforced via DB **unique constraint** `(user_id, target_type, target_id)` — even under concurrency, duplicate votes fail at DB level.
- Use `@Transactional` to keep read-modify-write atomic.

### 11.6 Exception handling
- `ResponseStatusException` for service-layer rejections; default Spring error mapping returns JSON for clients.
- For larger projects, you’d add `@ControllerAdvice` with custom error DTOs.

---

## 12. Inter-service communication patterns

| Pattern | Where | Why |
|---|---|---|
| Synchronous HTTP via Feign | answer-service → question-service | Simple existence check |
| Service discovery + LB | All clients via Eureka + Spring Cloud LB | No hardcoded URLs |
| Edge gateway | api-gateway | Single entry point, CORS, future rate limiting |

**Async option (talk about, not built):** publish events on Kafka/RabbitMQ. E.g. *`AnswerCreated`* could be consumed by a notifier service. Avoids tight coupling and improves resilience.

---

## 13. Resilience (what we have / what you’d add)

**Have:** Eureka health, Actuator `/actuator/health`, retry-on-startup for Eureka client.

**Talk about adding:**
- **Resilience4j Circuit Breaker** around Feign calls (`@CircuitBreaker(name="question")`).
- **Retry** with exponential backoff.
- **Bulkhead** to isolate thread pools per dependency.
- **Timeouts** on Feign (`feign.client.config.default.connectTimeout/readTimeout`).

---

## 14. Observability (talk about, easy to extend)

- **Spring Boot Actuator** endpoints (`/health`, `/info`, `/gateway/routes`).
- Add **Micrometer + Prometheus + Grafana** for metrics, **Zipkin/Tempo + Sleuth/Spring Cloud Sleuth → Micrometer Tracing** for distributed tracing, structured logs to **ELK/Loki**.

---

## 15. Testing approach (mentionable)

- `spring-boot-starter-test` (JUnit 5, AssertJ, Mockito) and `spring-security-test` are on the classpath.
- For repositories: `@DataJpaTest` slice. For controllers: `@WebMvcTest`. For full slices: `@SpringBootTest` with embedded Tomcat (random port). Mock Feign with `@MockBean`. Test containers (`Testcontainers MySQL`) for integration tests close to prod.

---

## 16. Build / Run commands you should know

```bash
# Multi-module build
mvn clean install -DskipTests

# Run one service
cd question-service && mvn spring-boot:run

# Frontend
cd frontend && npm install && npm run dev
```

---

## 17. Common interview questions & 1-line answers

**Spring**
- *DI vs IoC?* IoC = principle (framework controls flow); DI = the technique (inject dependencies via constructor/setter/field).
- *Bean scopes?* singleton (default), prototype, request, session, application, websocket.
- *`@Component` vs `@Service` vs `@Repository`?* All are stereotypes; `@Repository` adds JPA exception translation, `@Service` semantics for business logic.
- *Configuration?* `@Configuration` class + `@Bean` methods, or `@ComponentScan` over packages.

**Spring Boot**
- *Externalized config order?* Command line > OS env > `application-{profile}.yml` > `application.yml` > defaults.
- *How to switch profiles?* `--spring.profiles.active=dev` or env var `SPRING_PROFILES_ACTIVE=dev`.
- *Embedded server?* Tomcat (default), Jetty, Undertow; gateway uses Netty.

**Microservices**
- *Database per service — why?* Loose coupling, independent schema evolution, no shared truth.
- *Saga pattern?* Sequence of local transactions coordinated via events (choreography) or a central orchestrator (orchestration).
- *API Gateway responsibilities?* Routing, auth, rate-limit, request/response transform, aggregation, SSL termination.
- *Service registry use?* Dynamic discovery; clients resolve logical names to instances.
- *12-factor highlights?* Config in env, stateless processes, port binding, logs as event streams.

**Security**
- *JWT vs session?* JWT stateless, scales horizontally; session simpler, but needs sticky sessions or shared store.
- *Password hashing?* BCrypt (work factor), or Argon2 if available.
- *HTTPS?* Terminate at gateway/ingress; internal traffic over a service mesh or mTLS in production.

**JPA**
- *Entity lifecycle?* Transient → Managed → Detached → Removed.
- *Cascade types?* PERSIST, MERGE, REMOVE, REFRESH, DETACH, ALL.
- *Optimistic vs pessimistic locking?* `@Version` (optimistic) for low-contention; `SELECT … FOR UPDATE` (pessimistic) for hot rows.

**Java**
- *HashMap internals?* Array of buckets; collisions via linked list, treeified at threshold; resize doubles capacity.
- *ConcurrentHashMap?* Lock-striping (segments) historically; newer versions use CAS + bin-level locking.
- *Volatile vs synchronized?* `volatile` ensures visibility & ordering; `synchronized` adds atomicity.
- *Functional interfaces in Java 8+?* `Function`, `Consumer`, `Supplier`, `Predicate`, `BiFunction`.
- *Streams — lazy?* Yes, terminal operations trigger evaluation.

---

## 18. Likely follow-up: “Walk me through a request”

**User clicks ‘Ask’ in UI → POST `/api/questions`**

1. Browser → **Vite proxy** → **API Gateway (8080)**.
2. Gateway’s route `/api/questions/**` resolves **`lb://question-service`** via Eureka, picks an instance, forwards request.
3. Question service’s **`JwtAuthenticationFilter`** parses the Bearer token, sets `Authentication` (principal = userId).
4. **`SecurityConfig`** allows authenticated POST.
5. **`QuestionController`** reads `@RequestBody` into `QuestionRequest` (validated via `@Valid`).
6. **`QuestionService.create()`** opens a transaction, persists the entity via `QuestionRepository.save()` → Hibernate generates SQL → MySQL.
7. Returns `QuestionResponse`; gateway streams response back; UI navigates to `/questions/{id}`.

Now an answer is added → answer-service does the same flow but additionally calls **`QuestionClient.exists(id)`** via Feign → that hits `lb://question-service/internal/questions/{id}/exists`.

---

## 19. What you’d improve next (good to volunteer)

- **Refresh tokens** + short-lived access tokens.
- **Asymmetric JWT** (RS256), keys in a secrets manager.
- **Asynchronous events** (Kafka) for cross-cutting concerns.
- **Resilience4j** + **timeouts** + **fallbacks**.
- **Centralized config** with **Spring Cloud Config** or **Consul**.
- **Distributed tracing** (Zipkin) + **Prometheus/Grafana**.
- **Containerization** (Docker images per service) + **Docker Compose** or **Kubernetes** (Helm/Kustomize).
- **CI/CD** (GitHub Actions: build → test → publish image → deploy).
- **API documentation** with **springdoc-openapi** (Swagger UI per service or aggregated at gateway).
- **Database migrations** with **Flyway**.
- **Rate limiting & API keys** at the gateway.
- **Pagination + sorting** standardization, **HATEOAS** if needed.

---

## 20. Cheat sheet — talking points

- Multi-module Maven, Spring Boot 3.2, Java 17.
- Spring Cloud Gateway + Eureka + LoadBalancer + OpenFeign.
- JPA/Hibernate, MySQL, BCrypt, JJWT 0.12.
- React 18 + Vite 5 + TypeScript + Axios.
- DDD-flavored package layout per service: `model`, `repo`, `service`, `web`, `dto`, `security`.
- Database-per-service; JWT stateless across services.
- Clear separation: **Gateway = routing**, **Main = identity**, **domain services = own data**.

---

> Tip in interviews: **show the diagram, then dive into one slice end-to-end** (e.g., post a question). Interviewers like depth in one path more than skimming everything.

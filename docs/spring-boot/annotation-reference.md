# Referencia pratica de annotations

Este guia e um indice rapido para as annotations usadas no backend e para outras
annotations provavelmente uteis neste projeto Spring Boot, Spring MVC e JPA. Nao
pretende cobrir todas as annotations disponiveis.

Na coluna `Em uso`, `sim` significa que a annotation ja aparece no codigo atual.
As restantes devem ser adicionadas apenas quando resolvem uma necessidade real.

## Java

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Override` | sim | Confirma que um metodo implementa ou redefine um metodo herdado. Ajuda o compilador a detetar assinaturas incorretas. |
| `@Deprecated` | - | Marca uma API que nao deve ser usada em codigo novo. Documenta a alternativa e planeia a remocao. |
| `@SuppressWarnings` | - | Suprime warnings especificos do compilador. Usa no menor scope possivel e apenas com motivo claro. |
| `@FunctionalInterface` | - | Confirma que uma interface tem um unico metodo abstrato e pode ser usada como lambda. |

## Spring Boot e core

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@SpringBootApplication` | sim | Marca a classe de arranque. Combina `@SpringBootConfiguration`, auto-configuracao e component scanning. Recomenda-se coloca-la no package raiz, porque esse package define a pesquisa implicita. |
| `@Order` | - | Define ordenacao relativa; valores menores tem maior prioridade. Pode ordenar filtros e colecoes injetadas, mas nao define ordem de inicializacao de singletons. |
| `@EventListener` | - | Executa um metodo quando um evento Spring e publicado. Util para efeitos secundarios desacoplados; nao substitui uma chamada direta quando a operacao e parte obrigatoria da regra de negocio. |
| `@EnableScheduling` | - | Ativa tarefas agendadas. Coloca numa classe de configuracao apenas quando existirem tarefas periodicas. |
| `@Scheduled` | - | Agenda um metodo, por exemplo para limpeza de sessoes expiradas. Mantem a operacao idempotente e configura o intervalo externamente quando variar por ambiente. |
| `@EnableAsync` | - | Ativa execucao assincrona com proxies Spring. Usa apenas quando existirem operacoes que podem sair do fluxo principal. |
| `@Async` | - | Executa um metodo atraves de um executor. Trata-o como uma fronteira entre threads: contexto transacional e outros `ThreadLocal` nao transitam automaticamente. |
| `@EnableCaching` | - | Ativa a abstracao de cache Spring. Adiciona-a apenas depois de escolher e configurar um cache provider. |
| `@Cacheable` | - | Guarda e reutiliza o resultado de uma chamada. Define chaves estaveis e invalida o cache quando os dados mudarem. |
| `@CachePut` / `@CacheEvict` | - | Atualizam ou removem entradas de cache sem depender de expiracao temporal. |

## Actuator

O projeto inclui o starter Actuator. Antes de criar endpoints proprios, confirma se
os endpoints built-in ja cobrem a necessidade.

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Endpoint` | - | Declara um endpoint Actuator customizado independente da tecnologia de exposicao. Define um `id` estavel e expoe apenas informacao operacional segura. |
| `@ReadOperation` | - | Marca uma operacao de leitura de um endpoint Actuator. |
| `@WriteOperation` | - | Marca uma operacao de escrita de um endpoint Actuator. Protege-a com configuracao de acesso adequada. |
| `@DeleteOperation` | - | Marca uma operacao destrutiva de um endpoint Actuator. Usa apenas quando a necessidade operacional e clara. |
| `@Selector` | - | Liga um parametro a um segmento adicional do path de um endpoint Actuator. |

## Web MVC

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@RestController` | sim | Marca um controller REST. Equivale a `@Controller` mais `@ResponseBody`, por isso os retornos sao serializados para a resposta HTTP. |
| `@Controller` | - | Marca um controller MVC. Usa quando precisas de views; para JSON, prefere `@RestController`. |
| `@RequestMapping` | sim | Define path, metodo HTTP ou media types comuns a uma classe ou metodo. E util no nivel da classe, como `@RequestMapping("/users")`. |
| `@GetMapping` | sim | Mapeia pedidos `GET`. Usa para leitura sem efeitos secundarios. |
| `@PostMapping` | sim | Mapeia pedidos `POST`. Usa normalmente para criacao ou comandos. |
| `@PutMapping` | sim | Mapeia pedidos `PUT`. Usa quando o contrato representa substituicao ou update completo. |
| `@PatchMapping` | - | Mapeia pedidos `PATCH`. Usa para updates parciais com um DTO proprio. |
| `@DeleteMapping` | sim | Mapeia pedidos `DELETE`. |
| `@RequestBody` | sim | Desserializa o corpo HTTP para um DTO. Combina normalmente com `@Valid`. |
| `@PathVariable` | sim | Le uma parte variavel do path, como `/{id}`. |
| `@RequestParam` | - | Le query parameters, por exemplo filtros ou opcoes de pesquisa. Para paginacao, prefere `Pageable` quando se aplica. |
| `@RequestHeader` | - | Le um header HTTP. Usa para metadados especificos; evita espalhar logica de autenticacao por controllers. |
| `@CookieValue` | sim | Le um cookie. O controller de sessao usa-o com `required = false` para aceitar ausencia do token. |
| `@RequestAttribute` | - | Le um atributo colocado no request por um filtro ou interceptor. Pode ser util se um controller precisar do `AuthenticatedSession` criado pelo filtro. |
| `@ModelAttribute` | - | Faz binding de query parameters ou form fields para um objeto. Para payload JSON, continua a usar `@RequestBody`. |
| `@RequestPart` | - | Le uma parte de um pedido multipart, por exemplo metadata JSON junto de um ficheiro. |
| `@PageableDefault` | - | Define defaults de paginacao num argumento `Pageable` especifico. Mantem tambem limites globais para impedir pedidos excessivos. |
| `@ResponseBody` | - | Serializa diretamente o retorno para o corpo HTTP. Ja esta incluida em `@RestController`. |
| `@ResponseStatus` | sim | Define o status HTTP de um metodo ou exception, como `201 CREATED` ou `204 NO_CONTENT`. |
| `@CrossOrigin` | - | Configura CORS num controller ou metodo. Prefere configuracao global quando a politica e comum a toda a API. |

## Serializacao JSON e OpenAPI

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@JsonProperty` | - | Define o nome JSON principal e pode ajustar acesso de leitura ou escrita com `access`. Para aceitar nomes alternativos apenas na desserializacao, usa `@JsonAlias`. |
| `@JsonAlias` | - | Aceita nomes JSON alternativos durante desserializacao sem alterar o nome usado na serializacao. E util em compatibilidade temporaria com clientes antigos. |
| `@JsonIgnore` | - | Exclui uma propriedade da serializacao e desserializacao por introspecao. Para campos apenas de input ou output, considera `@JsonProperty(access = WRITE_ONLY)` ou `READ_ONLY`. |
| `@JsonInclude` | - | Controla inclusao de valores, por exemplo omitir campos `null`. Usa uma politica consistente para nao surpreender clientes da API. |
| `@JsonFormat` | - | Configura formato JSON de datas ou valores. Prefere formatos ISO standard salvo requisito externo. |
| `@JsonValue` | - | Define o valor JSON de um tipo, util para enums ou value objects com representacao simples. |
| `@JsonCreator` | - | Indica ao Jackson como construir um tipo quando a inferencia automatica nao chega, por exemplo num value object. |
| `@Operation` | - | Documenta uma operacao no OpenAPI com resumo, descricao ou metadados adicionais. |
| `@ApiResponse` | - | Documenta uma resposta HTTP esperada no OpenAPI. Mantem alinhada com o comportamento real e o formato `ApiError`. |
| `@ApiResponses` | - | Agrupa varias `@ApiResponse` quando uma operacao tem varios resultados relevantes. |
| `@Content` | - | Define media type e schema dentro de respostas ou request bodies documentados pelo Swagger. |
| `@Header` | - | Documenta um header de resposta, por exemplo `Set-Cookie` no login ou logout. |
| `@Schema` | - | Documenta schemas e campos OpenAPI quando a inferencia automatica nao comunica o contrato adequadamente. |
| `@ArraySchema` | - | Documenta o schema dos elementos de uma lista quando a inferencia automatica nao basta. |
| `@Parameter` | - | Documenta parametros OpenAPI, como filtros ou headers, quando precisas de contexto adicional. |
| `@ParameterObject` | sim | Pede ao springdoc para expandir um objeto em parametros separados. O backend usa-a para documentar os campos de paginacao de argumentos `Pageable`. |
| Swagger `@RequestBody` | - | Documenta descricao, obrigatoriedade e conteudo de um body OpenAPI. Nao confundas com Spring MVC `@RequestBody`, que faz binding HTTP real. |
| `@Tag` | - | Agrupa endpoints relacionados na documentacao OpenAPI. |
| `@SecurityScheme` | - | Declara um mecanismo de autenticacao no OpenAPI. Adiciona-o quando a API expuser formalmente o contrato de seguranca. |
| `@SecurityRequirement` | - | Associa um security scheme a uma operacao ou controller documentado. |
| `@Hidden` | - | Remove um endpoint ou schema da documentacao gerada. Nao substitui controlo de acesso real. |

## Dependencias e configuracao

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Component` | sim | Regista uma classe generica como bean Spring. Usa um stereotype mais especifico quando existir. |
| `@Service` | sim | Stereotype semantico especializado de `@Component` para services; permite component scanning. Limites transacionais continuam a ser declarados explicitamente com `@Transactional`. |
| `@Repository` | - | Marca implementacoes de persistencia e permite traducao de exceptions. Interfaces Spring Data derivadas de `JpaRepository` sao descobertas sem esta annotation. |
| `@Configuration` | sim | Marca uma classe que declara configuracao Spring. |
| `@Bean` | sim | Regista como bean o objeto devolvido por um metodo de configuracao, util para tipos de bibliotecas externas. |
| `@Value` | sim | Injeta uma propriedade isolada, como `${app.session.default-ttl-seconds:3600}`. Para um grupo de propriedades, prefere `@ConfigurationProperties`. |
| `@ConfigurationProperties` | - | Faz binding tipado de propriedades com o mesmo prefixo. E preferivel a varios campos `@Value` relacionados. |
| `@EnableConfigurationProperties` | - | Regista classes `@ConfigurationProperties` quando nao sao descobertas automaticamente como componentes. |
| `@ConfigurationPropertiesScan` | - | Procura classes `@ConfigurationProperties` a partir de packages definidos. E util quando a aplicacao passa a ter varios grupos de configuracao tipada. |
| `@Autowired` | - | Injeta dependencias. Num bean com um unico construtor, omite esta annotation e usa injecao por construtor. |
| `@Qualifier` | - | Escolhe um bean quando existem varias implementacoes do mesmo tipo. |
| `@Primary` | - | Define a implementacao preferida quando existem varios beans do mesmo tipo. |
| `@Fallback` | - | Marca um bean como candidato secundario quando existe outra opcao mais especifica. E util quando uma implementacao default nao deve ganhar de beans normais. |
| `@Profile` | - | Ativa beans apenas em perfis especificos, como configuracao local ou de teste. Nao uses perfis para esconder regras de negocio. |
| `@PropertySource` | - | Adiciona uma fonte de propriedades a configuracao Spring. Para configuracao normal da aplicacao, prefere os mecanismos standard do Spring Boot. |
| `@Lazy` | - | Atrasa a criacao de um bean ou injecao ate ser necessario. Usa para resolver uma necessidade concreta, nao para esconder ciclos de dependencias. |
| `@ConditionalOnProperty` | - | Cria uma configuracao ou bean apenas quando uma propriedade cumpre a condicao. E comum em feature toggles tecnicos e auto-configuracao. |
| `@ConditionalOnBooleanProperty` | - | Variante Spring Boot focada numa propriedade booleana. Usa quando a condicao e simplesmente ativado/desativado. |

## Transacoes

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Transactional` | sim | Define metadados transacionais. O backend usa `org.springframework.transaction.annotation.Transactional`; nao confundas com a variante Jakarta. No modo proxy default, apenas chamadas externas atraves do proxy sao intercetadas; self-invocation nao abre nova transacao. `readOnly = true` e uma hint, nao uma garantia contra escrita. Por defeito, `RuntimeException` e `Error` causam rollback; checked exceptions nao causam rollback salvo configuracao explicita. |
| `@TransactionalEventListener` | - | Trata um evento numa fase da transacao. O default e `AFTER_COMMIT`. Sem transacao ativa, o listener nao executa salvo `fallbackExecution = true`. |

As transacoes protegem a unidade de trabalho da aplicacao. Constraints, foreign
keys e locks continuam a pertencer tambem a base de dados.

## JPA: mapping, lifecycle e relacoes

### Mapping basico

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Entity` | sim | Marca uma classe persistida por JPA. A classe deve ter um construtor sem argumentos `public` ou `protected`. |
| `@Table` | sim | Configura tabela, schema e, quando necessario, constraints ou indices declarativos. As migrations continuam a ser a fonte de verdade do schema. |
| `@UniqueConstraint` | - | Declara uma constraint unique dentro de `@Table`. Mantem a migration equivalente, que continua a ser a fonte de verdade. |
| `@Index` | - | Declara um indice dentro de `@Table`. Usa migrations para criar e rever indices reais na base de dados. |
| `@Id` | sim | Marca a primary key da entity. |
| `@GeneratedValue` | sim | Define geracao da primary key. O backend usa `GenerationType.UUID`. |
| `@SequenceGenerator` | - | Configura uma sequence quando a estrategia de IDs depender da base de dados. Nao e necessario com os UUIDs atuais. |
| `@Column` | sim | Configura coluna, por exemplo `name`, `nullable`, `length`, `precision` e `scale`. Alinha estes valores com a migration. |
| `@Enumerated` | sim | Mapeia enum. Prefere `EnumType.STRING` para nao persistir a ordem fragil dos valores Java. |
| `@EnumeratedValue` | - | Permite definir o valor persistido de cada constante de um enum em Jakarta Persistence 3.2. E util quando os valores da base de dados nao devem coincidir com os nomes Java. |
| `@Transient` | - | Exclui um campo do mapping JPA. Usa para estado calculado em memoria, nao para contornar um DTO. |
| `@Version` | - | Ativa optimistic locking. Requer uma coluna de versao criada por migration e e util para detetar updates concorrentes. |
| `@Basic` | - | Explicita mapping de um campo simples, mas normalmente e implicita. Neste projeto, `@Column` tende a comunicar melhor a intencao. |
| `@Lob` | - | Mapeia semantica JDBC LOB. Nao a uses apenas porque uma coluna PostgreSQL e `TEXT` ou `BYTEA`; para `TEXT`, usa normalmente `String`. |
| `@Access` | - | Escolhe acesso por campos ou getters. Evita misturar estrategias sem necessidade. |

### Tipos compostos e conversao

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Embeddable` | - | Define um value object persistivel sem identidade propria. |
| `@Embedded` | - | Inclui os campos de um `@Embeddable` numa entity. |
| `@AttributeOverride` | - | Ajusta o nome de uma coluna de um embedded quando o default nao serve. |
| `@AssociationOverride` | - | Ajusta uma relacao herdada ou embebida quando o join default nao serve. |
| `@EmbeddedId` | - | Usa um value object como chave composta. Prefere IDs simples salvo exigencia real do dominio. |
| `@IdClass` | - | Alternativa para chave composta. Nao combines com `@EmbeddedId`. |
| `@MappedSuperclass` | - | Reutiliza mappings em subclasses sem criar uma entity para a classe base. |
| `@Convert` | - | Aplica conversao entre um tipo Java e a representacao persistida. |
| `@Converter` | - | Declara um `AttributeConverter`; usa para valores simples, nao para relacoes entre entities. |

### Lifecycle

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@PrePersist` | sim | Executa antes do primeiro `INSERT`. O backend usa-a para timestamps de criacao e update. |
| `@PreUpdate` | sim | Executa antes de um `UPDATE`. O backend usa-a para atualizar `updatedAt`. |
| `@PostLoad` | - | Executa depois de carregar uma entity. Pode preencher estado transiente calculado; evita queries adicionais escondidas. |
| `@PostPersist` / `@PostUpdate` | - | Executam depois de persistir ou atualizar. Mantem callbacks pequenos e sem integracoes externas. |
| `@PreRemove` / `@PostRemove` | - | Executam antes ou depois de remover uma entity. Usa com cuidado: deletes em bulk podem nao executar callbacks por entity. |
| `@EntityListeners` | - | Liga listeners reutilizaveis a uma entity, por exemplo auditing. |

### Relacoes

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@ManyToOne` | sim | Mapeia muitos registos para uma entity pai. Para relacoes de negocio, considera `fetch = LAZY` explicitamente. |
| `@OneToMany` | - | Mapeia a colecao inversa de uma relacao. Define `mappedBy` no lado inverso e avalia `cascade` e `orphanRemoval` caso a caso. |
| `@OneToOne` | - | Mapeia relacao um-para-um. Confirma que existe constraint `UNIQUE` adequada na base de dados. |
| `@ManyToMany` | - | Mapeia relacao muitos-para-muitos. Quando a tabela de juncao tem atributos ou regras proprias, modela-a como entity. |
| `@JoinColumn` | sim | Configura a foreign key da relacao. Alinha `nullable` com a migration e com `optional` quando aplicavel. |
| `@JoinTable` | - | Configura uma tabela de juncao, comum em muitos-para-muitos. |
| `@MapsId` | - | Faz uma relacao reutilizar parte ou todo o ID da entity dependente. Util em IDs partilhados, mas adiciona complexidade. |
| `@OrderBy` | - | Ordena uma colecao relacionada ao carregar. Nao confundir com paginacao ou ordenacao de queries. |
| `@ElementCollection` | - | Persiste uma colecao de valores simples ou embeddables sem criar entities com identidade propria. |
| `@CollectionTable` | - | Configura a tabela usada por uma `@ElementCollection`. |
| `@OrderColumn` | - | Persiste a posicao dos elementos numa colecao ordenada. Usa apenas quando a ordem faz parte do estado do dominio. |
| `@NamedEntityGraph` / `@NamedAttributeNode` | - | Declaram fetch plans JPA reutilizaveis. Para um caso isolado simples, como carregar `Session.user`, o `@EntityGraph(attributePaths = "user")` do repository continua adequado. |

Por defeito, evita `EAGER` em relacoes. Carrega os dados necessarios de forma
explicita com queries ou entity graphs e mede o SQL produzido.

## Validacao

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Valid` | sim | Marca propriedades, parametros ou elementos para validacao em cascata. Em Spring MVC, num parametro `@RequestBody`, faz o framework validar o DTO recebido. Em DTOs compostos, adiciona-a aos objetos aninhados. |
| `@Validated` | - | Ativa method validation em beans Spring e permite validation groups. Usa quando validas parametros ou retornos de services/configuracao. |
| `@NotNull` | sim | Rejeita `null`. Adequada para enums, IDs e objetos obrigatorios. |
| `@NotBlank` | sim | Para texto obrigatorio: rejeita `null`, vazio e apenas espacos. |
| `@NotEmpty` | - | Rejeita `null` e vazio em strings, colecoes, mapas e arrays. Nao rejeita texto composto apenas por espacos. |
| `@Size` | sim | Limita tamanho de strings, colecoes, mapas ou arrays. Alinha limites de strings com `VARCHAR(n)`. |
| `@Email` | sim | Valida formato de email. Combina com `@NotBlank` quando o campo e obrigatorio. |
| `@Pattern` | - | Valida texto com regex. Usa mensagens claras e evita regex demasiado complexas. |
| `@Positive` | sim | Para valores nao nulos, exige numero maior que zero. Combina com `@NotNull` em campos referenciais obrigatorios. A entity `Session` usa-a no `ttl` primitivo. |
| `@PositiveOrZero` / `@Negative` / `@NegativeOrZero` | - | Variantes para limites numericos em torno de zero. |
| `@Min` / `@Max` | - | Define limites inteiros inclusivos. |
| `@DecimalMin` / `@DecimalMax` | - | Define limites decimais inclusivos ou exclusivos. |
| `@Digits` | - | Limita quantidade de digitos inteiros e casas decimais, util com `NUMERIC(p, s)`. |
| `@Past` / `@PastOrPresent` | - | Valida datas passadas. |
| `@Future` / `@FutureOrPresent` | - | Valida datas futuras, por exemplo expiracoes fornecidas pelo cliente. |
| `@AssertTrue` / `@AssertFalse` | - | Valida flags ou uma regra booleana simples exposta por metodo. Para regras complexas, cria um constraint proprio ou valida no service. |
| `@Null` | - | Exige `null`. E util em contratos especificos, por exemplo campos que o cliente nao pode preencher na criacao. |
| `@Constraint` | - | Declara uma annotation de validacao customizada. Usa quando uma regra reutilizavel nao cabe nos constraints standard. |
| `@GroupSequence` | - | Define ordem de grupos de validacao. Evita introduzir grupos enquanto um DTO proprio por operacao for mais simples. |

Validacao HTTP nao substitui constraints da base de dados. Usa DTOs para validar
input externo e migrations para garantir integridade persistida.

Constraints de valor como `@Size`, `@Email`, `@Pattern`, `@Positive`, `@Min`,
`@Max` e constraints temporais aceitam `null`. Combina-as com `@NotNull`,
`@NotBlank` ou `@NotEmpty` quando o campo e obrigatorio.

Tambem podes validar elementos internos, por exemplo `List<@NotBlank String>`,
e usar `@Valid` para DTOs aninhados.

## Spring Data, JSpecify e Hibernate

### Spring Data JPA

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@EntityGraph` | sim | Define relacoes carregadas por uma query de repository. O backend usa-a para obter uma sessao com o respetivo user sem depender de lazy loading posterior. |
| `@Query` | sim | Declara JPQL ou SQL nativo num metodo de repository. Prefere derived queries para casos simples e `@Query` quando melhora clareza ou controlo. |
| `@Param` | sim | Liga um parametro nomeado do metodo aos placeholders de `@Query`. |
| `@Modifying` | - | Marca `@Query` de update ou delete. Executa-a dentro de uma transacao e considera limpar o persistence context. |
| `@Lock` | - | Aplica um lock mode a uma query de repository. Usa pessimistic locking apenas quando o caso concorrente o justifica. |
| `@QueryHints` | - | Adiciona hints JPA a uma query. Usa apenas com motivo medido e documentado. |
| `@NativeQuery` | - | Declara SQL nativo num metodo de repository. Prefere JPQL ou queries derivadas salvo necessidade especifica de PostgreSQL. |
| `@NoRepositoryBean` | - | Impede Spring Data de instanciar uma interface base de repositories. E util quando varios repositories partilham metodos comuns. |
| `@EnableJpaAuditing` | - | Ativa a infraestrutura de auditing Spring Data JPA. Requer tambem registar `AuditingEntityListener`, globalmente em `orm.xml` ou por entity com `@EntityListeners(AuditingEntityListener.class)`. |
| `@CreatedDate` / `@LastModifiedDate` | - | Preenchem timestamps de auditing quando o suporte esta configurado. |
| `@CreatedBy` / `@LastModifiedBy` | - | Preenchem o ator responsavel por criacao ou alteracao quando auditing e um auditor provider estao configurados. |

Para auditing de entities, nao basta adicionar annotations aos campos. Ativa
`@EnableJpaAuditing` e liga `AuditingEntityListener` com `@EntityListeners`.
Para `@CreatedBy` e `@LastModifiedBy`, configura tambem um `AuditorAware`. Mantem
tambem `spring-aspects` no classpath, conforme requerido pelo suporte de auditing.

### JSpecify

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@NullMarked` | sim | Declara non-null como default no scope anotado para ferramentas de analise de nullness. Nao valida valores em runtime. O repository continua a usar `Optional` para ausencia de resultado; valores realmente nullable devem receber `@Nullable`. |
| `@Nullable` | - | Marca um type usage que pode incluir `null`, dentro ou fora de um scope `@NullMarked`. |
| `@NonNull` | - | Marca isoladamente um type usage non-null fora de um scope `@NullMarked`. Dentro de `@NullMarked`, normalmente e redundante. |
| `@NullUnmarked` | - | Torna temporariamente unspecified a nullness dos type usages nao anotados num scope mais especifico. Usa apenas durante migracoes. |

Quando um package adota non-null por defeito, prefere declarar `@NullMarked` em
`package-info.java` em vez de repetir a annotation em cada tipo.

### Hibernate

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@JdbcTypeCode` | sim | Escolhe o tipo JDBC Hibernate por codigo. O backend usa `@JdbcTypeCode(SqlTypes.NAMED_ENUM)` nos enums PostgreSQL nativos para evitar depender diretamente da implementacao do dialect. |
| `@JdbcType` | - | Escolhe explicitamente uma implementacao JDBC Hibernate. Prefere `@JdbcTypeCode` quando existe um codigo publico adequado. |
| `@CreationTimestamp` | - | Faz Hibernate preencher um timestamp na primeira persistencia. E uma alternativa aos callbacks atuais se o projeto quiser delegar essa responsabilidade. |
| `@UpdateTimestamp` | - | Faz Hibernate regenerar um timestamp em updates. Nao combines com escrita manual do mesmo campo sem definir uma estrategia unica. |
| `@CurrentTimestamp` | - | Gera timestamp segundo a source configurada, incluindo relogio da base de dados. Nao combines com callbacks manuais para o mesmo campo. |
| `@Formula` | - | Mapeia uma expressao SQL calculada como propriedade read-only. Usa apenas para calculos simples e mede o custo da query. |
| `@Immutable` | - | Marca uma entity ou colecao como read-only para Hibernate. Pode ser util em views de reporting. |
| `@BatchSize` | - | Agrupa carregamentos lazy em batches para reduzir N+1 queries. Ajusta com base no SQL e em medicoes reais. |
| `@SoftDelete` | - | Implementa soft delete segundo o suporte Hibernate. Requer uma estrategia consistente de schema, indices e queries; nao adiciones apenas como atalho. |
| `@SQLRestriction` | - | Acrescenta uma restricao SQL estatica ao carregamento de uma entity ou colecao. Usa com cuidado porque a condicao e sempre aplicada. |
| `@ColumnTransformer` | - | Aplica expressoes SQL de leitura ou escrita a uma coluna. E especifica de Hibernate e deve ser coberta por testes de persistencia. |
| `@DynamicUpdate` | - | Gera `UPDATE` apenas com colunas alteradas. Usa apenas depois de medir beneficio e impacto no SQL preparado. |

## Tratamento de exceptions

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@RestControllerAdvice` | sim | Combina `@ControllerAdvice` com `@ResponseBody`: os handlers escrevem no corpo da resposta. Por defeito aplica-se a qualquer controller; usa os atributos da annotation para restringir o scope. |
| `@ControllerAdvice` | - | Variante geral para tratamento transversal MVC. Para erros JSON desta API, prefere `@RestControllerAdvice`. |
| `@ExceptionHandler` | sim | Liga um metodo handler a um ou mais tipos de exception. Mantem o mapping centralizado no advice quando a resposta deve seguir o formato `ApiError`. |
| `@ResponseStatus` | sim | Define o status HTTP num handler ou exception. Em APIs REST, evita `reason` e evita duplicar mappings entre exceptions e advice: centraliza erros JSON no advice ou devolve `ResponseEntity`. |

O advice MVC atua ao nivel do `DispatcherServlet`. Nao captura exceptions lancadas
antes disso por servlet filters. O `SessionAuthFilter` trata diretamente as suas
respostas `401` e `403`.

Se adicionares constraints diretamente a parametros de controller, como
`@Min`, trata tambem `HandlerMethodValidationException`, nao apenas
`MethodArgumentNotValidException`.

## Testes

O projeto usa Spring Boot `4.0.6`. Nesta versao, packages de test slices como
`@WebMvcTest` e `@DataJpaTest` diferem dos packages vistos em muitos exemplos de
versoes anteriores.

| Annotation | Em uso | Para que serve e notas de uso |
| --- | --- | --- |
| `@Test` | sim | Marca um metodo de teste JUnit Jupiter. |
| `@BeforeEach` / `@AfterEach` | sim / - | Executam setup ou cleanup antes ou depois de cada teste. |
| `@BeforeAll` / `@AfterAll` | - | Executam setup ou cleanup uma vez por classe. Usa para recursos realmente partilhados. |
| `@Disabled` | sim | Desativa temporariamente um teste com uma razao explicita. Evita transformar isto numa solucao permanente. |
| `@ExtendWith` | sim | Regista extensoes JUnit. Os unit tests atuais usam `MockitoExtension.class`. |
| `@Mock` | sim | Cria um mock Mockito em testes unitarios sem carregar Spring. |
| `@Captor` | - | Cria um `ArgumentCaptor` Mockito tipado quando precisas de inspecionar argumentos. |
| `@InjectMocks` | - | Pede ao Mockito para construir o objeto testado e injetar mocks. Construcao explicita continua a ser preferivel quando torna o setup mais claro. |
| `@SpringBootTest` | sim | Carrega a aplicacao via `SpringApplication`. Por defeito usa `webEnvironment = MOCK` e nao inicia servidor; usa `RANDOM_PORT` ou `DEFINED_PORT` apenas quando precisas de HTTP real. Reserva para testes de integracao. |
| `@TestConfiguration` | - | Declara configuracao adicional apenas para testes Spring Boot. Importa explicitamente quando necessaria. |
| `@Import` | - | Adiciona classes de configuracao ou beans a um contexto de teste. E util para slices que precisam de colaboradores concretos adicionais. |
| `@WebMvcTest` | - | Carrega componentes MVC e auto-configura `MockMvc` e, quando Spring Security esta no classpath, a configuracao de seguranca. Usa `@MockitoBean` ou `@Import` para colaboradores do controller. Em Boot 4, importa de `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`. |
| `@DataJpaTest` | - | Carrega entities e repositories JPA. E transacional, faz rollback no fim e substitui o `DataSource` por uma base embedded disponivel por defeito. Usa `@AutoConfigureTestDatabase` para alterar isso. Em Boot 4, importa de `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`. |
| `@AutoConfigureTestDatabase` | - | Controla se o `DataSource` de teste e substituido. Usa `replace = Replace.NONE` para testar PostgreSQL real. Em Boot 4, importa de `org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase`. |
| `@AutoConfigureMockMvc` | - | Configura `MockMvc`, normalmente com `@SpringBootTest`. Em Spring Boot 4, importa de `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`. |
| `@MockitoBean` | - | Substitui ou cria um bean do contexto Spring com um mock Mockito. Usa com slices ou testes de contexto; em unit tests simples, continua a usar `@Mock`. |
| `@MockitoSpyBean` | - | Envolve o unico bean candidato existente com um spy Mockito. Falha se nao existir exatamente um candidato. |
| `@TestBean` | - | Substitui um bean do contexto Spring usando uma factory method do teste. E util quando precisas de um fake concreto em vez de Mockito. |
| `@ContextConfiguration` | - | Define configuracao explicita para um teste Spring. Para JUnit Jupiter, `@SpringJUnitConfig` combina esta annotation com `@ExtendWith(SpringExtension.class)`. |
| `@ActiveProfiles` | - | Ativa profiles Spring no teste. |
| `@TestPropertySource` | - | Define propriedades especificas do teste. Para poucas propriedades, os atributos de annotations Boot podem ser mais simples. |
| `@DynamicPropertySource` | - | Regista propriedades calculadas em runtime, por exemplo a URL de um PostgreSQL iniciado para o teste. |
| `@DirtiesContext` | - | Marca um contexto Spring como alterado para impedir reutilizacao posterior. Usa com moderacao porque torna a suite mais lenta. |
| `@Sql` | - | Executa scripts SQL antes ou depois de testes de integracao. Mantem fixtures pequenas e explicitas. |
| `@SqlConfig` / `@SqlMergeMode` | - | Ajustam configuracao e composicao de scripts usados por `@Sql`. |
| `@Transactional` | - | Abre uma transacao gerida pelo suporte de testes Spring e faz rollback por defeito. Nao contes com rollback para trabalho noutra thread, incluindo requests HTTP com `@SpringBootTest(RANDOM_PORT)` ou `DEFINED_PORT`. |
| `@Rollback` / `@Commit` | - | Alteram explicitamente o comportamento de commit ou rollback de um teste transacional. |
| `@BeforeTransaction` / `@AfterTransaction` | - | Executam verificacoes antes ou depois da transacao gerida pelo teste. |
| `@RecordApplicationEvents` | - | Regista eventos publicados durante um teste Spring para permitir assertions. |
| `@Nested` | - | Agrupa cenarios JUnit relacionados dentro da mesma classe. |
| `@ParameterizedTest` | - | Executa o mesmo teste com varios argumentos. Combina, por exemplo, com `@ValueSource` ou `@MethodSource`. |
| `@ValueSource` / `@CsvSource` / `@MethodSource` | - | Fornecem argumentos simples, tabulares ou calculados para um `@ParameterizedTest`. |
| `@DisplayName` | - | Define uma descricao legivel para um teste ou classe de testes quando o nome Java nao for suficiente. |
| `@Tag` | - | Agrupa testes JUnit para selecao por categoria. |
| `@Timeout` | - | Falha um teste que exceda o limite definido. Usa em cenarios com risco real de bloqueio. |
| `@TestInstance` | - | Com `PER_CLASS`, permite `@BeforeAll` e `@AfterAll` nao estaticos. Usa apenas quando o lifecycle partilhado melhora realmente o teste. |

Se passares o teste de contexto PostgreSQL para Testcontainers, considera
`@Testcontainers`, `@Container` e a annotation Spring Boot `@ServiceConnection`.
Esta abordagem requer adicionar as dependencies de Testcontainers e
`spring-boot-testcontainers`; nao as adiciones antes de existir um teste de
integracao real que justifique o custo.

## Fontes oficiais

- [Spring Boot: configuracao tipada](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties)
- [Spring Boot: custom Actuator endpoints](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.implementing-custom)
- [Spring Framework: annotated controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods.html)
- [Spring Framework: validacao em controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)
- [Spring Framework: transacoes declarativas](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)
- [Spring Framework: eventos ligados a transacoes](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html)
- [Spring Data JPA: auditing](https://docs.spring.io/spring-data/jpa/reference/auditing.html)
- [Jakarta Persistence API](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/package-summary)
- [Jakarta Validation API](https://jakarta.ee/specifications/bean-validation/3.1/apidocs/jakarta.validation/jakarta/validation/package-summary)
- [Jackson annotations](https://github.com/FasterXML/jackson-annotations/wiki/Jackson-Annotations)
- [Swagger annotations](https://github.com/swagger-api/swagger-core/wiki/Swagger-2.X---Annotations)
- [springdoc FAQ](https://springdoc.org/faq)
- [JSpecify: nullness user guide](https://jspecify.dev/docs/user-guide/)
- [Hibernate ORM annotations](https://docs.jboss.org/hibernate/orm/7.2/javadocs/org/hibernate/annotations/package-summary.html)
- [Hibernate ORM: PostgreSQL named enum](https://docs.hibernate.org/orm/7.2/javadocs/org/hibernate/dialect/type/PostgreSQLEnumJdbcType.html)
- [Spring Framework: annotations de testes de integracao](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring.html)
- [Spring Boot: testing applications](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)
- [Spring Boot: Testcontainers](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html)

## Regra pratica

- Usa annotations standard JPA e Jakarta Validation quando resolvem o caso.
- Usa extensions Spring Data ou Hibernate apenas quando oferecem comportamento
  concreto que vale a dependencia da framework.
- Alinha mappings JPA, validacao e migrations; nenhuma dessas camadas substitui
  as restantes.
- Confirma o SQL produzido quando alteras fetch strategy, relacoes ou queries.

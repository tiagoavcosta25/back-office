# Annotations comuns

## @Transient

Indica que um campo existe só em Java e não deve ser persistido na base de dados.

Isto significa:

- não precisa de coluna na tabela;
- não entra em `INSERT`;
- não entra em `UPDATE`;
- não é lido diretamente da base de dados;
- vive apenas enquanto o objeto Java existir em memória.

```java
import jakarta.persistence.Transient;

@Transient
private boolean selected;
```

Exemplo: guardar temporariamente uma flag interna, como `selected`, quando a entity é usada num processo local da aplicação.

```java
@Transient
private boolean selectedForExport;
```

Mesmo assim, para APIs públicas, normalmente é melhor pôr esses campos em DTOs e não na entity.

Também podes usar `@Transient` para um valor calculado em memória:

```java
@Transient
private boolean expired;

@PostLoad
void onLoad() {
    expired = state == LicenseState.DISABLED;
}
```

Neste caso, `expired` não existe na tabela `licenses`. É apenas uma conveniência dentro da aplicação.

Para cálculos muito simples, prefere um getter:

```java
public boolean isDisabled() {
    return state == LicenseState.DISABLED;
}
```

O getter evita guardar estado duplicado em memória.

Não confundir com a keyword Java `transient`. Em entities JPA, usa a annotation `@Transient`.

```java
private transient String temporaryToken;
```

A keyword `transient` é do Java e está ligada sobretudo à serialização Java. Em JPA, `@Transient` é mais explícito e comunica diretamente que o campo não é persistido.

## @Version

Adiciona optimistic locking. Serve para detetar conflitos quando duas transações tentam alterar a mesma linha.

Exemplo:

```java
import jakarta.persistence.Version;

@Version
@Column(name = "version", nullable = false)
private Long version;
```

Para usar isto, a tabela também precisa de uma coluna `version`. O schema atual ainda não tem essa coluna, por isso não uses já sem criar uma migration.

Exemplo real neste projeto: dois admins abrem o mesmo produto. Um altera o preço para `19.99`, outro altera para `24.99`. Com `@Version`, a segunda gravação pode falhar em vez de sobrescrever silenciosamente a primeira.

Migration necessária:

```sql
ALTER TABLE products
ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
```

Entity:

```java
@Version
@Column(name = "version", nullable = false)
private Long version;
```

Isto é útil quando começas a ter backoffice com edição concorrente por vários admins.

## @Basic

`@Basic` é a annotation base do JPA para campos simples persistidos numa coluna normal.

Campos simples são coisas como:

- `String`
- `Integer`
- `Long`
- `BigDecimal`
- `LocalDateTime`
- `UUID`
- `Boolean`

Na prática, `@Basic` é implícito. Isto:

```java
private String name;
```

já é tratado pelo JPA como um campo básico persistido.

Poderias escrever:

```java
import jakarta.persistence.Basic;

@Basic(optional = false)
@Column(name = "name", nullable = false)
private String name;
```

Mas neste projeto, a regra prática é: usa `@Column`, não `@Basic`.

Preferível:

```java
@Column(name = "name", nullable = false, length = 255)
private String name;
```

`@Column` é mais útil porque descreve diretamente a coluna da base de dados:

- `name`
- `nullable`
- `unique`
- `length`
- `precision`
- `scale`
- `columnDefinition`
- `insertable`
- `updatable`

Exemplos:

```java
@Column(name = "email", nullable = false, unique = true, length = 255)
private String email;
```

```java
@Column(name = "price", nullable = false, precision = 10, scale = 2)
private BigDecimal price;
```

```java
@Column(name = "description", columnDefinition = "TEXT")
private String description;
```

Exemplo real onde normalmente não precisas:

```java
@Basic(optional = false)
@Column(name = "email", nullable = false)
private String email;
```

Isto é redundante porque `@Column(nullable = false)` já comunica o mais importante para o mapeamento.

O outro uso possível de `@Basic` é pedir lazy loading num campo simples:

```java
@Basic(fetch = FetchType.LAZY)
@Column(name = "description", columnDefinition = "TEXT")
private String description;
```

Mas em campos simples isto nem sempre funciona como esperas sem configuração extra do Hibernate. Para este projeto, não uses isto por defeito.

Resumo:

```txt
Campo simples persistido -> @Column
Relação com outra entity -> @ManyToOne / @OneToOne / etc.
Campo que não vai para a DB -> @Transient
Enum -> @Enumerated + @Column
```

Conclusão: `@Basic` existe e faz parte do JPA, mas provavelmente não vais precisar de o usar neste projeto por agora.

## @Lob

`@Lob` significa Large Object. É usado para indicar ao JPA que aquele campo deve ser tratado como conteúdo grande, normalmente:

- texto muito grande;
- ficheiros;
- imagens;
- PDFs;
- dados binários.

O tipo Java influencia o tipo de LOB:

```txt
String / char[] -> CLOB, Character Large Object
byte[]          -> BLOB, Binary Large Object
```

Exemplo com texto:

```java
import jakarta.persistence.Lob;

@Lob
@Column(name = "description")
private String description;
```

Exemplo com dados binários:

```java
@Lob
@Column(name = "file_data")
private byte[] fileData;
```

A diferença para um mapeamento normal é a intenção que comunicas ao JPA/Hibernate.

Mapeamento normal:

```java
@Column(name = "description", length = 255)
private String description;
```

Isto representa uma coluna de texto normal, geralmente curta.

Mapeamento para `TEXT` no Postgres:

```java
@Column(name = "description", columnDefinition = "TEXT")
private String description;
```

Isto diz explicitamente que a coluna é `TEXT`. Continua a ser só uma `String` normal em Java.

Mapeamento com `@Lob`:

```java
@Lob
@Column(name = "description")
private String description;
```

Isto diz ao JPA: "trata este campo como um objeto grande".
Dependendo da base de dados e do Hibernate, isto pode influenciar o tipo SQL escolhido e a forma como o campo é tratado internamente.

No Postgres, muitas vezes um `String @Lob` acaba mapeado de forma semelhante a texto grande, mas também pode envolver tipos/estratégias menos óbvias dependendo da configuração.
Por isso, para um campo `TEXT` simples, `@Lob` nem sempre adiciona valor.

Exemplo real neste projeto: se `Product.description` passar a guardar descrições longas, termos legais ou texto rico grande, podes considerar:

```java
@Column(name = "description", columnDefinition = "TEXT")
private String description;
```

Eu começaria assim, sem `@Lob`, porque o schema já usa `TEXT` e não precisas tratar a descrição como ficheiro/objeto grande especial.

Usaria `@Lob` neste projeto apenas se adicionasses algo como:

```java
@Lob
@Column(name = "invoice_pdf")
private byte[] invoicePdf;
```

ou:

```java
@Lob
@Column(name = "license_terms")
private String licenseTerms;
```

Resumo:

```txt
String curta ou normal       -> @Column
Texto longo em Postgres TEXT -> @Column(columnDefinition = "TEXT")
Ficheiro/binário grande      -> @Lob com byte[]
Texto enorme tratado como LOB -> @Lob com String, só se houver razão clara
```


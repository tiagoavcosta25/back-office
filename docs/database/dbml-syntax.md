# Sintaxe DBML

DBML é uma linguagem compacta para definir esquemas de bases de dados e diagramas ER.

## Tabela Básica

```dbml
Table users {
  id uuid [pk]
  name varchar(255)
  email varchar(255) [unique]
}
```

## Marcas Comuns de Coluna

- `[pk]`: chave primária, por isso é `unique` e `not null`
- `[unique]`: valor único, mas ainda pode ser nulo se não adicionares `[not null]`
- `[not null]`: campo obrigatório
- `[default: value]`: define um valor por omissão, mas não implica `not null`

## Tipos de Dados do Schema

Tipos usados neste projeto no DBML e/ou na migração SQL:

- `uuid`: identificador global único; bom para chaves primárias e IDs difíceis de adivinhar.
- `int`: número inteiro pequeno ou médio.
- `bigint`: número inteiro maior, para valores que podem crescer muito.
- `number`: tipo genérico usado atualmente em `sessions.ttl` no DBML; se a intenção for um inteiro, `int` ou `bigint` é mais explícito.
- `varchar(n)`: texto curto com limite fixo, como `varchar(255)` ou `varchar(3)`.
- `text`: texto livre, sem um limite curto fixo.
- `timestamp`: data e hora.
- `decimal(p,s)` e `numeric(p,s)`: número decimal com precisão fixa; `p` é o total de dígitos, decimais inclusive, e `s` é o número de casas decimais.

Exemplo:

- `decimal(10,2)` aceita valores como `12345678.90`
- `decimal(10,2)` não aceita `123456789.01`, porque isso já passa de 10 dígitos no total

## Tipos Enum

Neste schema, os enums também funcionam como tipos de coluna:

- `user_type`
- `order_state`
- `license_state`

Exemplo:

```dbml
Table users {
  id uuid [pk]
  user_type user_type [not null]
}
```

## Relações

O DBML suporta quatro tipos de relação. Usa `Ref` para ligar tabelas.

```dbml
Ref: products.user_id > users.id
```

- `<`: um-para-muitos, por exemplo `users.id < posts.user_id`
- `>`: muitos-para-um, por exemplo `posts.user_id > users.id`
- `-`: um-para-um, por exemplo `users.id - user_infos.user_id`
- `<>`: muitos-para-muitos, por exemplo `authors.id <> books.id`

`products.user_id > users.id` significa que várias linhas de `products` podem apontar para uma linha de `users`.

## Enums

Usa `enum` para definir um conjunto fechado de valores possíveis para uma coluna.

```dbml
enum job_status {
  created
  running
  done
  failure
}

Table jobs {
  id uuid [pk]
  status job_status
}
```

Regras úteis:

- Se o enum estiver no schema `public`, podes omitir o prefixo do schema.
- Se precisares de outro schema, usa algo como `v2.job_status`.
- Se um valor tiver espaços ou caracteres especiais, mete-o entre aspas duplas.

Exemplo com valores especiais:

```dbml
enum grade {
  "A+"
  "A"
  "A-"
  "Not Yet Set"
}
```

## Onde Fica a Chave Estrangeira

Ao desenhar relações, a chave estrangeira costuma ficar no lado dependente.

- Começa pela formulação natural do negócio. Exemplo: "Um produto pode ter várias licenças" é o modelo mental mais claro.
- Lê isso como: um produto tem várias licenças, e cada licença pertence a um produto.
- Um-para-muitos: coloca a chave estrangeira no lado dos muitos. Exemplo: `licenses.product_id` aponta para `products.id`, porque muitas licenças podem pertencer ao mesmo produto.
- Um-para-um: coloca a chave estrangeira na tabela dependente e marca-a como `unique`. Exemplo: `user_profiles.user_id [unique, not null]` aponta para `users.id`, para que um utilizador tenha no máximo um perfil.
- Muitos-para-muitos: usa uma tabela de junção com duas chaves estrangeiras. Exemplo: `product_licenses` pode ligar `products` e `licenses`, ou `users` e `licenses`, consoante o significado da relação.

Regra prática: pergunta qual é a tabela que pode ter várias linhas para a mesma entidade pai. Essa é a tabela onde a chave estrangeira deve ficar.
Numa relação um-para-um, é o `unique` que impede a chave estrangeira de se tornar um-para-muitos.

### Tabela de Junção

Numa relação muitos-para-muitos, a tabela de junção pode usar chave primária composta ou um `id` próprio.

- Se quiseres um `id` único na tabela de junção, usa um identificador próprio e mantém a combinação das chaves estrangeiras como única.
- O bloco `Indexes` serve para declarar índices na tabela. Um índice `unique` também impede valores duplicados para essa combinação.

Exemplo:

```dbml
Table license_products {
  id uuid [pk]
  license_id uuid [not null]
  product_id uuid [not null]

  Indexes {
    (license_id, product_id) [unique]
  }
}
```

Neste exemplo:

- `id` é a chave primária da tabela.
- `license_id` e `product_id` apontam para as tabelas de origem.
- `Indexes { (license_id, product_id) [unique] }` impede que a mesma licença e o mesmo produto apareçam duas vezes na tabela de junção.
- O índice também ajuda o motor da base de dados a procurar essa combinação com mais eficiência.

## Notas

- Os nomes das tabelas costumam ser minúsculos e no plural.
- As definições de coluna seguem `name type [flags]`.
- Mantém o ficheiro do esquema focado na estrutura, não no comportamento.

# Plano para Frontend Back Office

## Objetivo

Criar uma aplicação frontend para operar o back office através da API Spring Boot existente.

O frontend deve ser uma SPA focada em fluxos administrativos: listar dados, pesquisar, filtrar, criar, editar, apagar, consultar detalhes e ver métricas. Não precisa de SSR, SEO ou rendering no servidor, porque o produto é uma aplicação interna de operação.

Nesta fase, faz sentido manter o frontend no mesmo repositório:

```txt
back-office/
  backend/
  frontend/
  docs/
  db/
  schema/
  scripts/
```

Isto mantém backend, schema, API e UI a evoluir juntos enquanto o produto ainda está em construção.

## Stack recomendada

- React
- Vite
- TypeScript
- TanStack Router
- TanStack Query
- MUI
- MUI X Data Grid
- React Hook Form
- Zod
- OpenAPI-generated client

Vite deve ser usado para correr e empacotar a app React. O frontend deve consumir a API Spring Boot em:

```txt
http://localhost:8080/api
```

Em desenvolvimento, o Vite pode usar proxy para evitar configurar CORS logo no inicio:

```txt
/api -> http://localhost:8080/api
```

## Por que esta stack

React com TypeScript e Vite e uma escolha simples para uma SPA de back office. Mantem o frontend independente do backend, mas sem trazer a complexidade de uma framework full-stack como Next.js.

TanStack Query deve gerir os dados vindos da API: users, products, orders, licenses e dashboards. Isto evita duplicar estado remoto em stores manuais.

TanStack Router deve gerir rotas e query params. Num back office, a URL deve preservar estado util como pagina, tamanho da pagina, ordenacao, filtros e tabs.

MUI e MUI X Data Grid devem ser usados para ecras densos de operacao. A aplicacao vai precisar de tabelas com paginacao server-side, sorting, filtros, selecao de linhas e acoes por linha.

React Hook Form com Zod deve ser usado para formularios. Zod valida no frontend, mas a validacao final continua sempre no backend.

O client HTTP deve ser gerado a partir do OpenAPI exposto pelo backend. Isto reduz erros entre DTOs Java e tipos TypeScript.

## Estrutura recomendada

```txt
frontend/
  package.json
  vite.config.ts
  tsconfig.json
  src/
    main.tsx
    app/
      App.tsx
      router.tsx
      queryClient.ts
    api/
      client/
      http.ts
    features/
      users/
        users.routes.tsx
        UsersPage.tsx
        UserDetailsPage.tsx
        UserForm.tsx
        users.api.ts
        users.schemas.ts
      products/
      orders/
      licenses/
      dashboard/
    components/
      layout/
        AppLayout.tsx
        Sidebar.tsx
        TopBar.tsx
      data/
        DataGridToolbar.tsx
        EmptyState.tsx
      feedback/
        ConfirmDialog.tsx
        ErrorAlert.tsx
    theme/
      theme.ts
    config/
      env.ts
```

O frontend deve seguir organizacao por features, como o backend segue modulos de dominio. Isto evita uma pasta global gigante de `pages/`, `services/` e `components/` sem fronteiras claras.

## Rotas iniciais

```txt
/login
/dashboard
/users
/users/:id
/products
/products/:id
/orders
/orders/:id
/licenses
/licenses/:id
```

A primeira versao pode comecar sem autenticação real se o backend ainda nao tiver auth, mas a estrutura deve prever uma area autenticada com layout comum.

## Layout da aplicacao

O layout base deve ser operacional e denso:

- sidebar fixa com navegacao principal;
- top bar com titulo da pagina, utilizador atual e acoes globais;
- conteudo central com largura fluida;
- tabelas como vista principal das entidades;
- formularios em paginas ou dialogs, conforme a complexidade;
- feedback claro para loading, erro, estado vazio e sucesso.

Evitar uma UI de landing page. O primeiro ecrã apos login deve ser um dashboard ou lista operacional, nao uma pagina de marketing.

## Contrato com o backend

O backend usa `/api` como context path. O frontend deve tratar isto como base URL unica:

```txt
VITE_API_BASE_URL=/api
```

As respostas paginadas do Spring Data devem ser mapeadas para o Data Grid:

```txt
page.number -> paginationModel.page
page.size -> paginationModel.pageSize
page.totalElements -> rowCount
page.content -> rows
```

O frontend deve usar paginacao server-side por defeito. Nao deve pedir listas completas para entidades que possam crescer.

Exemplo de query params:

```txt
GET /api/users?page=0&size=20&sort=name,asc
```

## OpenAPI e tipos

O backend ja expoe Swagger/OpenAPI. O frontend deve gerar tipos e cliente HTTP a partir de:

```txt
http://localhost:8080/api/v3/api-docs
```

Opcoes aceitaveis:

- `openapi-typescript` para gerar tipos;
- `openapi-fetch` para um client pequeno;
- `orval` se for preferivel gerar hooks integrados com TanStack Query.

Para comecar, a opcao mais simples e:

```txt
openapi-typescript + client HTTP manual fino
```

Se a API crescer muito, passar para `orval` pode compensar.

## Estado

Separar estado em tres categorias:

- estado remoto: TanStack Query;
- estado de URL: TanStack Router search params;
- estado local de UI: React state.

Evitar uma store global no inicio. Zustand ou Redux so devem entrar se houver estado global real, como permissoes complexas, preferencias persistidas ou workflows multi-pagina.

## Tabelas

Cada lista principal deve usar Data Grid com:

- paginacao server-side;
- sorting server-side;
- loading state;
- empty state;
- coluna de acoes;
- link para detalhes;
- confirmacao antes de delete;
- persistencia de filtros e pagina na URL quando fizer sentido.

Para `users`, a primeira tabela deve suportar:

```txt
name
email
userType
createdAt
updatedAt
actions
```

## Formularios

Formularios devem usar React Hook Form com Zod.

O frontend deve validar cedo, mas nao deve confiar na validacao local. Erros vindos do backend devem ser mostrados no formulario ou num alerta contextual.

Exemplos iniciais:

- criar user;
- editar user;
- criar product;
- editar product;
- alterar estado de order;
- desativar license.

## Autenticacao e autorizacao

Quando o backend tiver auth, o frontend deve suportar:

- login;
- logout;
- guardar token de forma adequada ao mecanismo escolhido;
- proteger rotas privadas;
- esconder acoes sem permissao;
- tratar `401` e `403` globalmente.

Se o backend usar cookies HTTP-only, o frontend deve enviar requests com credentials. Se usar bearer token, o client HTTP deve adicionar o header `Authorization`.

A decisao final deve seguir a implementacao do backend.

## Design system

Usar MUI como base, mas definir um tema proprio em `src/theme/theme.ts`.

O back office deve ter uma UI discreta e funcional:

- densidade media/alta;
- bom contraste;
- tabelas legiveis;
- botoes claros para acoes destrutivas;
- estados de erro e loading consistentes;
- sem componentes decorativos que prejudiquem leitura ou operacao.

## Testes

Comecar com testes focados em comportamento:

- render de paginas principais;
- mapeamento de paginacao para queries;
- submit de formularios;
- tratamento de erros da API;
- protecao de rotas privadas quando houver auth.

Stack recomendada:

- Vitest;
- React Testing Library;
- MSW para mockar API;
- Playwright mais tarde para fluxos end-to-end.

## Fluxo local esperado

1. Subir Postgres e backend:

```sh
./scripts/db-bootstrap.sh
cd backend
mvn spring-boot:run
```

2. Correr frontend:

```sh
cd frontend
npm install
npm run dev
```

3. Abrir a app:

```txt
http://localhost:5173
```

## Fases de implementacao

### Fase 1: scaffold

1. Criar `frontend/` com Vite React TypeScript.
2. Configurar ESLint, formatter e scripts base.
3. Configurar proxy `/api` para o backend.
4. Criar layout base com sidebar e top bar.
5. Configurar MUI theme.
6. Configurar TanStack Query.
7. Configurar TanStack Router.

### Fase 2: users

1. Gerar tipos OpenAPI ou criar client HTTP inicial.
2. Implementar `GET /users` com paginacao.
3. Criar `UsersPage` com Data Grid.
4. Criar detalhe de user.
5. Criar formulario de criacao.
6. Criar formulario de edicao.
7. Implementar delete com confirmacao.

### Fase 3: catalogo e orders

1. Implementar products.
2. Implementar alteracao de preco.
3. Implementar orders.
4. Implementar transicoes de estado de orders.
5. Implementar licenses.

### Fase 4: dashboard

1. Criar pagina `/dashboard`.
2. Mostrar metricas principais.
3. Mostrar tabelas resumidas de atividade recente.
4. Adicionar filtros de periodo se o backend suportar.

### Fase 5: auth

1. Ligar login ao backend.
2. Proteger rotas privadas.
3. Tratar expiracao de sessao.
4. Adicionar permissões por tipo de user, se aplicavel.

## Decisoes a adiar

Nao decidir ja:

- dark mode;
- i18n;
- multi-tenant;
- dashboards com graficos complexos;
- estado global com Zustand/Redux;
- micro-frontends;
- SSR/Next.js.

Estas decisoes devem entrar apenas quando houver necessidade concreta.

## Proximos passos

1. Criar `frontend/` com Vite React TypeScript.
2. Configurar proxy para `/api`.
3. Montar layout base.
4. Implementar a lista paginada de users como primeiro ecrã real.
5. Gerar tipos a partir do OpenAPI assim que os endpoints estabilizarem.

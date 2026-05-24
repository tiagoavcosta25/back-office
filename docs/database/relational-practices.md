# Boas Práticas de Bases de Dados Relacionais

Mantém o esquema simples, explícito e consistente. Um bom desenho reduz duplicação, evita inconsistências e facilita consultas.

## Normalização

- `1NF`: cada célula guarda um único valor (atómico), sem listas ou grupos repetidos.
- `2NF`: numa chave composta, cada coluna não-chave depende da chave inteira, não só de uma parte.
- `3NF`: as colunas não-chave dependem apenas da chave, e não de outras colunas não-chave.
- Desnormalizar: duplicar dados de forma intencional para melhorar leituras ou simplificar consultas.

Estas regras são orientações fortes, não dogma. Normaliza por defeito e desnormaliza só com uma razão clara.

Exemplos:
- `orders.items = "book,pen,notebook"` quebra `1NF`.
- Numa tabela com `(order_id, product_id)`, `product_name` quebra `2NF`; deve ficar em `products`.
- `orders` não deve guardar `customer_city` se isso vier de `customers.address`; isso é um problema de `3NF`.
- Duplicar `customer_name` em `orders` só faz sentido se houver benefício real.

## ACID

- Atomicidade: a transacção ou conclui na totalidade, ou falha por completo.
- Consistência: a base de dados fica num estado válido depois da transacção.
- Isolamento: transacções concorrentes não interferem de forma insegura.
- Durabilidade: dados confirmados mantêm-se mesmo após falhas.

Exemplo: cobrar um cartão e criar uma encomenda deve acontecer numa só transacção, ou nada deve ser guardado.

## Padrões Base

- Usa uma chave primária estável em cada tabela, normalmente `uuid` ou `bigint`.
- Guarda um facto por coluna, não listas separadas por vírgulas.
- Usa chaves estrangeiras para relações, não apenas referências na aplicação.
- Adiciona `unique` para identificadores naturais como `email` ou `sku`.

Exemplo: `orders.user_id` referencia `users.id` em vez de guardar o nome do utilizador em `orders`.

## Restrições

- Marca os campos obrigatórios com `not null`.
- Usa `check` para intervalos e valores permitidos.
- Usa `default` para valores iniciais razoáveis, não para regras de negócio.
- Não assumes que `unique` ou `default` implicam `not null`.

Exemplo: `price decimal(10,2) not null check (price >= 0)`.

## Relações

- Usa `um-para-muitos` para a maioria das relações pai-filho.
- Usa `muitos-para-muitos` com uma tabela de junção.
- Indexa chaves estrangeiras e colunas muito filtradas.

Exemplo: `order_items` liga `orders` e `products` com `order_id` e `product_id`.

## Transacções

- Usa transacções para operações com vários passos relacionados.
- Mantém as transacções curtas.
- Não faças chamadas externas, emails ou processamento lento dentro delas.

Exemplo: criar uma encomenda, reservar stock e registar pagamento em conjunto.

## Isolamento e Locks

- `READ COMMITTED`: cada query vê só dados já confirmados. Pode devolver valores diferentes dentro da mesma transacção se outra transacção confirmar alterações no meio. Serve para consultas normais como catálogos e dashboards.
- `REPEATABLE READ`: uma leitura repetida do mesmo registo dentro da mesma transacção tende a ver o mesmo valor. Serve quando precisas de uma visão estável para cálculos, relatórios ou validações.
- `SERIALIZABLE`: o nível mais forte. Tenta fazer as transacções parecerem executadas uma a uma. Serve para stock crítico, reservas e saldos.

Exemplos:
- Num catálogo online, `READ COMMITTED` é suficiente porque a página só precisa do estado confirmado actual.
- Ao calcular o total de uma encomenda, `REPEATABLE READ` ajuda a manter os dados estáveis durante o processamento.
- Para vender o último item, `SERIALIZABLE` reduz o risco de duas transacções tomarem a mesma decisão errada.

Técnicas relacionadas:
- `SELECT ... FOR UPDATE`: lock explícito numa linha. Útil quando lês uma linha e depois a vais alterar.
- `UPDATE` atómico: faz a operação numa só escrita condicional. É a melhor opção quando o caso é simples.
- Optimistic locking: a aplicação verifica uma `version` ou `updated_at` para detectar alterações concorrentes.

Regra prática:
- operação simples -> `UPDATE` atómico
- precisas de ler o estado actual antes de escrever -> `FOR UPDATE`
- consistência crítica -> `SERIALIZABLE` + retry
- queres menos bloqueio e aceitas conflitos detectados -> optimistic locking

Exemplos práticos:

- operação simples -> `UPDATE` atómico: baixar stock de 1 unidade quando a compra é confirmada.
- precisas de ler o estado actual antes de escrever -> `FOR UPDATE`: editar uma encomenda e bloquear a linha até confirmar as alterações.
- consistência crítica -> `SERIALIZABLE` + retry: reservar o último bilhete disponível num evento.
- queres menos bloqueio e aceitas conflitos detectados -> optimistic locking: dois utilizadores a editar o mesmo produto num backoffice.

## Reserva de Stock

Reserva atómica quer dizer que a reserva acontece como uma única operação: ou resulta, ou falha.

Modelo comum:
- `on_hand_stock`: stock físico
- `reserved_stock`: stock já reservado
- `available_stock = on_hand_stock - reserved_stock`

Fluxo típico:
1. o cliente faz checkout
2. o backend abre transacção
3. o backend tenta reservar stock
4. se não houver stock, a encomenda falha
5. se houver stock, a reserva fica gravada
6. o pagamento é autorizado
7. só depois o pagamento é capturado e a encomenda é confirmada
8. se a encomenda for cancelada, a reserva é libertada

Formas comuns de implementar:
- `SELECT ... FOR UPDATE`
- `UPDATE products SET stock = stock - 1 WHERE id = ? AND stock > 0`

Isto evita overselling porque só uma transacção consegue consumir o último stock.

## Índices

- Cria índices em colunas usadas em joins, filtros e ordenações.
- Evita excesso de índices; cada índice custa espaço e torna escritas mais lentas.
- Ajusta índices compostos ao padrão real de consulta.

Exemplo: indexa `users.email` se o login pesquisar utilizadores por email.

## Tipos de Dados

- Escolhe o menor tipo que sirva para o dado.
- Usa `timestamp` com uma estratégia consistente de fuso horário.
- Usa `decimal` para dinheiro, não tipos flutuantes.

Exemplo: usa `decimal(10,2)` para `price`, não `float`.

## Nomenclatura

- Usa nomes em minúsculas para tabelas e colunas.
- Mantém nomes descritivos e consistentes.
- Prefere `created_at` e `updated_at` em todas as tabelas.

Exemplo: usa `phone_number`, e não `phone` numa tabela e `mobile` noutra.

## Gestão de Alterações

- Adiciona restrições cedo; elas protegem os dados.
- Faz migrações em passos pequenos quando alteras tabelas existentes.
- Prefere alterações compatíveis com versões anteriores sempre que possível.

Exemplo: adiciona primeiro uma coluna nullable, preenche os dados e só depois a tornas `not null`.

## Regra Prática

Se uma regra for importante para os dados, impõe-a na base de dados e não apenas no código da aplicação.

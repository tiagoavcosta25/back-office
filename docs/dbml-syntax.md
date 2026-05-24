# DBML Syntax

DBML is a compact language for defining database schemas and ER diagrams.

## Basic Table

```dbml
Table users {
  id uuid [pk]
  name varchar(255)
  email varchar(255) [unique]
}
```

## Common Column Flags

- `[pk]`: primary key, so it is `unique` and `not null`
- `[unique]`: unique value, but still nullable unless you add `[not null]`
- `[not null]`: required field
- `[default: value]`: sets a default, but does not imply `not null`

## Common Data Types

- `uuid`
- `int`
- `bigint`
- `varchar(255)`
- `text`
- `timestamp`
- `decimal(10,2)`

## Relationships

Use `Ref` to link tables.

```dbml
Ref: products.user_id > users.id
```

This means many `products` rows can point to one `users` row.

## Notes

- Table names are usually lowercase and plural.
- Column definitions follow `name type [flags]`.
- Keep the schema file focused on structure, not behavior.

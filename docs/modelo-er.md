# Modelo entidad-relación

Coincide con [`bd/bd.sql`](../bd/bd.sql). GitHub dibuja el diagrama automáticamente.

```mermaid
erDiagram
    usuarios ||--o{ sesiones : "abre"
    usuarios ||--o{ categorias : "crea"
    usuarios ||--o{ movimientos : "registra"
    usuarios ||--o{ gastos_fijos : "programa"
    categorias ||--o{ movimientos : "clasifica"

    usuarios {
        BIGINT id PK "GENERATED ALWAYS AS IDENTITY"
        VARCHAR(30) usuario UK "NOT NULL"
        VARCHAR(60) nombre "NOT NULL"
        VARCHAR(10) cedula UK "CHECK 10 dígitos"
        VARCHAR(255) contrasena_hash "NOT NULL (PBKDF2)"
        TIMESTAMPTZ creado_en "NOT NULL"
    }
    sesiones {
        BIGINT id PK
        BIGINT usuario_id FK "NOT NULL"
        VARCHAR(64) token_hash UK "SHA-256 del token"
        TIMESTAMPTZ creada_en "NOT NULL"
        TIMESTAMPTZ expira_en "CHECK > creada_en"
    }
    categorias {
        BIGINT id PK
        BIGINT usuario_id FK "NOT NULL"
        VARCHAR(50) nombre "UNIQUE con usuario_id"
        VARCHAR(10) tipo "CHECK INGRESO o GASTO"
        VARCHAR(255) descripcion
    }
    movimientos {
        BIGINT id PK "código del movimiento"
        BIGINT usuario_id FK "NOT NULL"
        BIGINT categoria_id FK "NOT NULL"
        NUMERIC(12_2) monto "CHECK > 0"
        DATE fecha "NOT NULL"
        VARCHAR(255) descripcion
        VARCHAR(10) origen "CHECK WEB o SOAP"
    }
    gastos_fijos {
        BIGINT id PK
        BIGINT usuario_id FK "NOT NULL"
        VARCHAR(60) nombre "UNIQUE con usuario_id"
        NUMERIC(10_2) monto "CHECK > 0"
        VARCHAR(15) frecuencia "CHECK catálogo"
        VARCHAR(20) medio_pago "CHECK catálogo"
        DATE proximo_pago "NOT NULL"
    }
```

- **Entidad principal:** `movimientos` (CRUD completo). Se relaciona con `categorias`, que se usa en el select del formulario.
- **`origen`:** `WEB` si lo registró el frontend, `SOAP` si llegó del sistema externo (el banco simulado).
- **Índice `ix_movimientos_usuario_fecha`:** acelera la búsqueda, que siempre filtra por usuario y ordena por fecha.

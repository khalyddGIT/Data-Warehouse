# Modelo dimensional del Data Warehouse

## Problema analizado

**Evolución económica y social de 12 países de América Latina entre 2000 y 2024**, medido a través de 6 indicadores oficiales del Banco Mundial.

- **Fuente:** API REST v2 del Banco Mundial (`https://api.worldbank.org/v2`) — pública, real y verificable.
- **Países (12):** Argentina, Bolivia, Brasil, Chile, Colombia, Costa Rica, República Dominicana, Ecuador, México, Perú, Paraguay y Uruguay.
- **Indicadores (6):** PIB per cápita (US$), Crecimiento del PIB (%), Inflación (%), Desempleo (%), Esperanza de vida al nacer (años) e Índice de Gini.
- **Período:** 25 años (2000–2024).

## Diagrama del modelo en estrella

```mermaid
erDiagram
    DIM_PAIS ||--o{ HECHOS_INDICADORES : "1 : N"
    DIM_TIEMPO ||--o{ HECHOS_INDICADORES : "1 : N"
    DIM_INDICADOR ||--o{ HECHOS_INDICADORES : "1 : N"

    DIM_PAIS {
        int     id_pais PK "Surrogate key"
        varchar codigo_iso3 UK "ISO 3166 alpha-3"
        varchar nombre "Nombre estandarizado"
        varchar subregion "Sudamerica, Caribe, etc."
    }

    DIM_TIEMPO {
        int id_tiempo PK "= anio"
        int anio "2000..2024"
        int decada "Atributo jerarquico"
    }

    DIM_INDICADOR {
        int     id_indicador PK "Surrogate key"
        varchar codigo UK "Codigo Banco Mundial"
        varchar nombre "Nombre en espanol"
        varchar unidad "US$, %, anos, indice"
        varchar categoria "Economia / Social"
    }

    HECHOS_INDICADORES {
        int     id_pais FK
        int     id_tiempo FK
        int     id_indicador FK
        numeric valor "Valor medido"
    }
```

Versión textual:

```
                 ┌──────────────────┐
                 │     DIM_PAIS     │
                 │ PK id_pais       │
                 │    codigo_iso3   │
                 │    nombre        │
                 │    subregion     │
                 └────────┬─────────┘
                          │ 1
                          │
                          │ N
┌──────────────────┐   ┌──┴───────────────────────┐   ┌──────────────────┐
│    DIM_TIEMPO    │   │  HECHOS_INDICADORES      │   │  DIM_INDICADOR   │
│ PK id_tiempo     │◄──│ PK/FK id_pais            │   │ PK id_indicador  │
│    anio          │1:N│ PK/FK id_tiempo          ├───►│    codigo       │
│    decada        │   │ PK/FK id_indicador       │N:1│    nombre        │
└──────────────────┘   │    valor NUMERIC(18,4)   │   │    unidad        │
                       └──────────────────────────┘   │    categoria     │
                                                      └──────────────────┘
```

## Función de cada tabla

### `DIM_PAIS` — dimensión geográfica
Describe el atributo *quién* mide cada hecho. Un registro por país con su código ISO-3166 alpha-3 (`ARG`, `BRA`, …), el nombre estandarizado en español (la fuente lo entrega en inglés: "Brazil" → "Brasil") y la **subregión** de referencia (Sudamérica, Centroamérica, Caribe, Norteamérica). La subregión permite agregaciones por bloque geográfico sin duplicar hechos. Clave primaria surrogate `id_pais` + clave única natural `codigo_iso3`.

### `DIM_TIEMPO` — dimensión temporal
Describe el atributo *cuándo*, con grano anual. Contiene un registro por cada año del período (25 filas). El identificador coincide con el año para simplificar la navegación, e incluye el atributo derivado **decada** que habilita una jerarquía año → década para agrupaciones de largo plazo. Clave primaria `id_tiempo`.

### `DIM_INDICADOR` — dimensión del catálogo de indicadores
Describe el atributo *qué* se mide. Traduce los códigos originales del Banco Mundial a nombres en español y agrega metadatos analíticos: **unidad** de medida (US$, %, años, índice) y **categoría** temática (Economía / Social). Permite filtrar por familia de indicadores sin hardcodear códigos en las consultas. Clave primaria surrogate `id_indicador` + clave única `codigo`.

### `HECHOS_INDICADORES` — tabla de hechos
Almacena las mediciones del negocio. Su **grano es atómico: una fila por país × año × indicador**, con el valor medido en `valor NUMERIC(18,4)` (semántica aditiva/semi-aditiva según indicador). La clave primaria compuesta `(id_pais, id_tiempo, id_indicador)` garantiza unicidad y actúa como barrera anti-duplicados; las tres claves foráneas la vinculan con las dimensiones formando el esquema estrella. Índice adicional `(id_indicador, id_tiempo)` para acelerar los filtros típicos por indicador y período.

## Justificación del diseño

| Decisión | Motivo |
|---|---|
| Esquema estrella | Consultas analíticas con JOINs simples y rápidos; modelo estándar de DW |
| Grano atómico pais×año×indicador | Máxima flexibilidad: cualquier agregación (país, región, año, década) se deriva sin pérdida de detalle |
| Dimensiones desnormalizadas | Subregión y categoría viven dentro de sus dimensiones; no se requieren copos de nieve para este alcance |
| IDs deterministas asignados por el ETL | Cargas reproducibles y carga alternativa directa por `\copy` |
| Valor nulo permitido en `valor` | Los indicadores sociales (Gini) tienen años sin reporte oficial; la fila documenta el intento de medición |

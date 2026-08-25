# Análisis de resultados

Los siguientes hallazgos se obtuvieron ejecutando las consultas de `sql/03_consultas.sql` sobre los datos reales cargados en el Data Warehouse (Banco Mundial, 12 países, 2000–2024).

---

## 1. La República Dominicana fue el país de mayor crecimiento sostenido

**Consulta [03] — Ranking por crecimiento promedio del PIB**

Entre 2000 y 2024 la República Dominicana presentó el **mayor crecimiento promedio del PIB: 4,71% anual**, seguida de Perú (4,16%) y Costa Rica (3,98%). Esto se observa en el ranking generado con `RANK()`: mientras el promedio regional se ubicó alrededor del 3%, la economía dominicana creció por encima del resto casi todos los años, impulsada por turismo, zonas francas y remesas. El caso peruano es notable porque sostuvo ese ritmo incluso superando la crisis financiera de 2009 (única gran economía que siguió creciendo ese año, +0,8%).

## 2. Uruguay se consolidó como el país más rico per cápita; Argentina se estancó

**Consultas [04] — Comparación 2000 vs 2024 y [12] — Tabla dinámica decenal**

En el año 2000 Argentina tenía el segundo PIB per cápita más alto de la muestra (**US$ 7.637**, solo detrás de México). En 2024, tras 25 años de recurrentes crisis, apenas lo había multiplicado por 1,8 (US$ 13.970) y descendió al quinto puesto. En el mismo período **Uruguay multiplicó su PIB per cápita por 3,5** (US$ 6.988 → US$ 24.308) y Costa Rica por casi 5 (US$ 3.813 → US$ 18.853). La tabla dinámica por décadas muestra el contraste: la década 2010-2019 uruguaya promedió US$ 17.158 contra US$ 12.373 argentinos; en la de 2020 la brecha se amplió a US$ 20.467 vs US$ 12.293. El DW permite cuantificar así el "estancamiento argentino" frente a la convergencia uruguaya y costarricense hacia estándares europeos.

## 3. La pandemia de COVID-19 produjo las mayores contracciones económicas de la serie

**Consulta [10] — Detección de crisis (variaciones extremas con LAG)**

El análisis de variaciones interanuales revela que **los peores episodios económicos de los 25 años analizados ocurrieron todos en 2020**: Bolivia -14,2 puntos, Perú -13,2 pp, República Dominicana -12,8 pp, Colombia -10,4 pp y Ecuador -9,4 pp respecto de 2019. Ninguna otra crisis de la historia reciente de la región —ni la convertibilidad argentina de 2001/2002 (-3,6 pp y -4,8 pp)— alcanza esa magnitud generalizada. El hallazgo confirma que el shock sanitario fue asimétrico pero universal: 10 de los 12 países registraron en 2020 una caída superior a 6 puntos.

## 4. La desigualdad cayó de forma sostenida en toda la región

**Consulta [07] — Gini promedio por subregión y década**

El índice de Gini regional pasó de un promedio de **52,6 puntos en el quinquenio 2000-2004 a 44,6 en los años 2020**: la reducción más significativa de cualquier indicador social del DW. Por subregiones, el Caribe (Rep. Dominicana) bajó de 50,3 a 38,5 y Sudamérica de 51,8 a 45,0. Este descenso continuo durante dos décadas refleja la expansión de transferencias monetarias condicionadas (Bolsa Família, Asignación Universal), el aumento del salario mínimo real y el boom de commodities que elevó el empleo. Es uno de los cambios sociales estructurales más importantes capturados por el Data Warehouse.

## 5. Perú logró la mayor mejora en esperanza de vida (+8,1 años); México la menor (+2,7)

**Consulta [11] — Cambio de esperanza de vida entre 2000 y 2024**

Perú elevó su esperanza de vida al nacer de 69,8 a 77,9 años (**+8,1 años, la mayor ganancia de la muestra**), seguido de Colombia (+7,0) y Bolivia (+6,7). En el extremo opuesto, México solo sumó +2,7 años (72,6 → 75,3): el exceso de mortalidad por COVID-19 —uno de los más altos del mundo— borró cerca de una década de avances. De hecho, la consulta de evolución anual muestra retrocesos visibles en 2020-2021 en casi todos los países, confirmando que el indicador sanitario captura el costo humano de la pandemia mucho mejor que los agregados macroeconómicos.

---

## Hallazgo complementario: la inflación regresó

La consulta [06] (agrupación por año) muestra que la inflación promedio regional, que rondaba el 4,7% en 2014, saltó a **13,4% en 2022, 15,8% en 2023 y 21,7% en 2024** (distorsionada por el 219,9% de Argentina). El DW permite distinguir el episodio regional del caso argentino: excluyendo Argentina y Venezuela-like outliers, el promedio regional se mantiene en dígitos altos pero controlados.

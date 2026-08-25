package com.dw.latam.etl;

import java.util.List;
import java.util.Map;

/**
 * Resultado del TRANSFORM: dimensiones listas, hechos limpios
 * y estadisticas del proceso para trazabilidad.
 */
public class ResultadoTransformacion {

    /** Catalogo fijo de paises (id deterministico 1..n). */
    public final List<String[]> paises;
    /** Anios del rango analizado. */
    public final List<Integer> anios;
    /** Catalogo de indicadores con nombre/unidad/categoria estandarizados. */
    public final List<String[]> indicadores;
    /** Hechos limpios y deduplicados. */
    public final List<HechoRow> hechos;
    /** Estadisticas de limpieza: clave -> cantidad. */
    public final Map<String, Long> estadisticas;

    public ResultadoTransformacion(List<String[]> paises,
                                   List<Integer> anios,
                                   List<String[]> indicadores,
                                   Map<String, HechoRow> hechos,
                                   Map<String, Long> estadisticas) {
        this.paises = paises;
        this.anios = anios;
        this.indicadores = indicadores;
        this.hechos = List.copyOf(hechos.values());
        this.estadisticas = estadisticas;
    }
}

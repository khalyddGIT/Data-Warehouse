package com.dw.latam.etl;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * TRANSFORM: aplica la calidad de datos sobre los registros crudos:
 *
 *  1. Limpieza de datos          : recorte de espacios, filtrado de paises fuera del alcance.
 *  2. Eliminacion de duplicados  : clave (pais, anio, indicador); se conserva el primer dato.
 *  3. Tratamiento de valores nulos : se excluyen del DW y se contabilizan (no se imputan
 *                                  para no distorsionar indicadores oficiales).
 *  4. Conversion de tipos        : anio -> int, valor -> double (realizada al parsear el JSON).
 *  5. Estandarizacion de nombres : nombres de paises e indicadores traducidos/normalizados
 *                                  al espanol mediante catalogos internos.
 *  6. Transformacion de variables: derivacion de decada en DIM_TIEMPO e ids deterministicos.
 */
@Service
public class TransformService {

    /** Catalogo de paises: ISO3 -> [nombre estandar, subregion]. */
    public static final Map<String, String[]> PAISES = Map.ofEntries(
            Map.entry("ARG", new String[]{"Argentina", "Sudamérica"}),
            Map.entry("BOL", new String[]{"Bolivia", "Sudamérica"}),
            Map.entry("BRA", new String[]{"Brasil", "Sudamérica"}),
            Map.entry("CHL", new String[]{"Chile", "Sudamérica"}),
            Map.entry("COL", new String[]{"Colombia", "Sudamérica"}),
            Map.entry("CRI", new String[]{"Costa Rica", "Centroamérica"}),
            Map.entry("DOM", new String[]{"República Dominicana", "Caribe"}),
            Map.entry("ECU", new String[]{"Ecuador", "Sudamérica"}),
            Map.entry("MEX", new String[]{"México", "Norteamérica"}),
            Map.entry("PER", new String[]{"Perú", "Sudamérica"}),
            Map.entry("PRY", new String[]{"Paraguay", "Sudamérica"}),
            Map.entry("URY", new String[]{"Uruguay", "Sudamérica"}));

    /** Catalogo de indicadores: codigo fuente -> [nombre ES, unidad, categoria]. */
    public static final Map<String, String[]> INDICADORES = new LinkedHashMap<>();
    static {
        INDICADORES.put("NY.GDP.PCAP.CD",  new String[]{"PIB per cápita (US$ corrientes)", "US$", "Economia"});
        INDICADORES.put("NY.GDP.MKTP.KD.ZG", new String[]{"Crecimiento del PIB (% anual)", "%", "Economia"});
        INDICADORES.put("FP.CPI.TOTL.ZG",  new String[]{"Inflación (% anual)", "%", "Economia"});
        INDICADORES.put("SL.UEM.TOTL.ZS",  new String[]{"Desempleo total (% fuerza laboral)", "%", "Social"});
        INDICADORES.put("SP.DYN.LE00.IN",  new String[]{"Esperanza de vida al nacer", "años", "Social"});
        INDICADORES.put("SI.POV.GINI",     new String[]{"Índice de Gini", "índice (0-100)", "Social"});
    }

    public ResultadoTransformacion transformar(Map<String, List<RawRecord>> crudosPorIndicador,
                                               int anioDesde, int anioHasta) {
        long leidos = 0;
        long nulosEliminados = 0;
        long duplicadosEliminados = 0;
        long fueraDeAlcance = 0;

        // Deduplicacion por (pais, anio, indicador)
        Map<String, HechoRow> unicos = new LinkedHashMap<>();

        for (Map.Entry<String, List<RawRecord>> entrada : crudosPorIndicadores(crudosPorIndicador)) {
            for (RawRecord r : entrada.getValue()) {
                leidos++;

                // --- 1. Limpieza: normalizacion basica + filtro de alcance geografico ---
                String iso3 = r.iso3() == null ? "" : r.iso3().trim().toUpperCase();
                if (!PAISES.containsKey(iso3)) {
                    fueraDeAlcance++;
                    continue;
                }

                // --- 3. Tratamiento de nulos: exclusion documentada ---
                if (r.valor() == null || r.valor().isNaN()) {
                    nulosEliminados++;
                    continue;
                }

                int anio = r.anio(); // conversion de tipos ya realizada en el extract
                if (anio < anioDesde || anio > anioHasta) {
                    fueraDeAlcance++;
                    continue;
                }

                String clave = iso3 + "|" + anio + "|" + r.codigoIndicador();
                HechoRow hecho = new HechoRow(iso3, anio, r.codigoIndicador(), r.valor());

                // --- 2. Duplicados: se conserva la primera aparicion ---
                if (unicos.putIfAbsent(clave, hecho) != null) {
                    duplicadosEliminados++;
                }
            }
        }

        // --- 5. Estandarizacion: dimensiones construidas desde los catalogos ---
        List<String[]> paises = new ArrayList<>();
        int idPais = 1;
        for (Map.Entry<String, String[]> e : new TreeMap<>(PAISES).entrySet()) {
            paises.add(new String[]{String.valueOf(idPais++), e.getKey(), e.getValue()[0], e.getValue()[1]});
        }

        List<Integer> anios = new ArrayList<>();
        for (int a = anioDesde; a <= anioHasta; a++) {
            anios.add(a);
        }

        List<String[]> indicadores = new ArrayList<>();
        int idIndicador = 1;
        for (Map.Entry<String, String[]> e : INDICADORES.entrySet()) {
            indicadores.add(new String[]{String.valueOf(idIndicador++),
                    e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2]});
        }

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("registros_leidos_fuente", leidos);
        stats.put("nulos_eliminados", nulosEliminados);
        stats.put("duplicados_eliminados", duplicadosEliminados);
        stats.put("fuera_de_alcance_descartados", fueraDeAlcance);
        stats.put("hechos_finales", (long) unicos.size());

        System.out.println("[TRANSFORM] Estadisticas de calidad: " + stats);

        return new ResultadoTransformacion(paises, anios, indicadores, unicos, stats);
    }

    private Iterable<Map.Entry<String, List<RawRecord>>> crudosPorIndicadores(
            Map<String, List<RawRecord>> m) {
        return m.entrySet();
    }
}

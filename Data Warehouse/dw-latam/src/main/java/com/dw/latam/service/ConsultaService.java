package com.dw.latam.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consulta analitica sobre el Data Warehouse:
 * serie temporal de un indicador para uno o todos los paises en un periodo.
 */
@Service
public class ConsultaService {

    /** Paleta plana de 12 tonos (uno por país), armonizada con la identidad "Anuario". */
    public static final String[] PALETA = {
            "#C81D4F", "#C2410C", "#CA8A04", "#4D7C0F", "#166534",
            "#0F766E", "#0369A1", "#4338CA", "#7E22CE", "#A21CAF",
            "#9F1239", "#334155"};

    /** Punto de la serie: anio y valor medido. */
    public record Punto(int anio, double valor) { }

    /** Serie completa para un pais. */
    public record Serie(String codigoIso3, String nombrePais, List<Punto> puntos) { }

    /** Resultado listo para renderizar (tabla y grafico). */
    public static class Resultado {
        private final String nombreIndicador;
        private final String unidad;
        private final String codigoIndicador;
        private final int desde;
        private final int hasta;
        private final boolean todosLosPaises;
        private final List<Serie> series;

        public Resultado(String nombreIndicador, String unidad, String codigoIndicador,
                         int desde, int hasta, boolean todosLosPaises, List<Serie> series) {
            this.nombreIndicador = nombreIndicador;
            this.unidad = unidad;
            this.codigoIndicador = codigoIndicador;
            this.desde = desde;
            this.hasta = hasta;
            this.todosLosPaises = todosLosPaises;
            this.series = series;
        }

        public String getNombreIndicador() { return nombreIndicador; }
        public String getUnidad() { return unidad; }
        public String getCodigoIndicador() { return codigoIndicador; }
        public int getDesde() { return desde; }
        public int getHasta() { return hasta; }
        public boolean isTodosLosPaises() { return todosLosPaises; }
        public List<Serie> getSeries() { return series; }

        /** Formateador comun para valores numericos. */
        private java.text.NumberFormat formateador() {
            java.text.NumberFormat nf = java.text.NumberFormat.getNumberInstance(java.util.Locale.US);
            nf.setMinimumFractionDigits(2);
            nf.setMaximumFractionDigits(2);
            return nf;
        }

        /** Filas listas para la tabla HTML, con color de serie incluido. */
        public List<Fila> getFilas() {
            java.text.NumberFormat nf = formateador();
            List<Fila> filas = new ArrayList<>();
            int i = 0;
            for (Serie s : series) {
                String color = PALETA[i % PALETA.length];
                for (Punto p : s.puntos()) {
                    filas.add(new Fila(s.nombrePais(), p.anio(), nf.format(p.valor()), color));
                }
                i++;
            }
            return filas;
        }

        /** Fila de tabla pre-formateada. */
        public record Fila(String pais, int anio, String valor, String color) { }

        /** Tarjeta KPI lista para renderizar. */
        public record Kpi(String etiqueta, String valor, String detalle, String color) { }

        /** KPIs del resultado: promedio, maximo, minimo y observaciones. */
        public List<Kpi> getKpis() {
            if (series.isEmpty()) {
                return List.of();
            }
            java.text.NumberFormat nf = formateador();

            double suma = 0;
            long n = 0;
            double max = Double.NEGATIVE_INFINITY;
            double min = Double.POSITIVE_INFINITY;
            String etiquetaMax = "", etiquetaMin = "";

            for (Serie s : series) {
                for (Punto p : s.puntos()) {
                    suma += p.valor();
                    n++;
                    if (p.valor() > max) {
                        max = p.valor();
                        etiquetaMax = s.nombrePais() + " · " + p.anio();
                    }
                    if (p.valor() < min) {
                        min = p.valor();
                        etiquetaMin = s.nombrePais() + " · " + p.anio();
                    }
                }
            }
            double promedio = suma / n;

            return List.of(
                    new Kpi("Promedio del período", nf.format(promedio), unidad + " · " + desde + "–" + hasta, "#0F766E"),
                    new Kpi("Valor máximo", nf.format(max), etiquetaMax, "#C81D4F"),
                    new Kpi("Valor mínimo", nf.format(min), etiquetaMin, "#CA8A04"),
                    new Kpi("Observaciones", String.valueOf(n),
                            series.size() + (series.size() == 1 ? " país" : " países"), "#334155"));
        }

        /** Configuracion lista para Chart.js (labels + datasets). */
        public Map<String, Object> configGrafico() {
            List<Integer> etiquetas = series.isEmpty()
                    ? List.of()
                    : series.get(0).puntos().stream().map(Punto::anio).toList();

            List<Map<String, Object>> datasets = new ArrayList<>();
            int i = 0;
            for (Serie s : series) {
                String color = PALETA[i % PALETA.length];
                Map<String, Object> ds = new LinkedHashMap<>();
                ds.put("label", s.nombrePais());
                ds.put("data", s.puntos().stream().map(Punto::valor).toList());
                ds.put("borderColor", color);
                ds.put("backgroundColor", color);
                ds.put("tension", 0.3);
                ds.put("pointRadius", 2);
                ds.put("pointHoverRadius", 5);
                ds.put("borderWidth", 2);
                ds.put("fill", false);
                datasets.add(ds);
                i++;
            }
            Map<String, Object> ejes = Map.of(
                    "y", Map.of("title", Map.of("display", true, "text", unidad),
                            "grid", Map.of("color", "#e2e8f0")),
                    "x", Map.of("grid", Map.of("display", false)));
            Map<String, Object> leyenda = Map.of(
                    "display", series.size() > 1,
                    "position", "bottom",
                    "labels", Map.of("usePointStyle", true, "boxWidth", 8));
            return Map.of(
                    "type", "line",
                    "data", Map.of("labels", etiquetas, "datasets", datasets),
                    "options", Map.of(
                            "responsive", true,
                            "maintainAspectRatio", false,
                            "scales", ejes,
                            "plugins", Map.of("legend", leyenda),
                            "interaction", Map.of("mode", "nearest", "intersect", false)));
        }
    }

    private final JdbcTemplate jdbc;

    public ConsultaService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Devuelve las series del indicador solicitado entre los anios indicados.
     *
     * @param pais 'TODOS' o un codigo ISO-3
     */
    public Resultado consultar(String pais, String codigoIndicador, int desde, int hasta) {
        final String sql = """
                SELECT p.codigo_iso3, p.nombre AS pais, t.anio, h.valor
                FROM hechos_indicadores h
                JOIN dim_pais      p ON p.id_pais      = h.id_pais
                JOIN dim_tiempo    t ON t.id_tiempo    = h.id_tiempo
                JOIN dim_indicador i ON i.id_indicador = h.id_indicador
                WHERE i.codigo = ?
                  AND t.anio BETWEEN ? AND ?
                  AND (? = 'TODOS' OR p.codigo_iso3 = ?)
                ORDER BY p.nombre, t.anio
                """;

        String filtro = "TODOS".equalsIgnoreCase(pais) ? "TODOS" : pais.trim().toUpperCase();

        Map<String, List<Punto>> porPais = new LinkedHashMap<>();
        Map<String, String> nombres = new LinkedHashMap<>();

        jdbc.query(sql, rs -> {
            String iso = rs.getString("codigo_iso3");
            nombres.put(iso, rs.getString("pais"));
            porPais.computeIfAbsent(iso, k -> new ArrayList<>())
                    .add(new Punto(rs.getInt("anio"), rs.getDouble("valor")));
        }, codigoIndicador, desde, hasta, filtro, filtro);

        List<Serie> series = new ArrayList<>();
        porPais.forEach((iso, puntos) -> series.add(new Serie(iso, nombres.get(iso), puntos)));

        Map<String, Object> ind = jdbc.queryForMap(
                "SELECT nombre, unidad FROM dim_indicador WHERE codigo = ?", codigoIndicador);

        return new Resultado(
                (String) ind.get("nombre"),
                (String) ind.get("unidad"),
                codigoIndicador,
                desde, hasta,
                "TODOS".equals(filtro),
                series);
    }

    /** Barra de la "cinta de anios": un anio con su valor formateado y altura normalizada. */
    public record CintaBarra(int anio, String valor, int alturaPct) { }

    /**
     * PIB per capita promedio regional por anio (todos los paises del DW).
     * Es el dato real que dibuja la cinta del inicio: la altura de cada barra
     * se normaliza entre el minimo y el maximo historico.
     */
    public List<CintaBarra> cintaRegional() {
        final String sql = """
                SELECT t.anio, AVG(h.valor) AS promedio
                FROM hechos_indicadores h
                JOIN dim_tiempo    t ON t.id_tiempo    = h.id_tiempo
                JOIN dim_indicador i ON i.id_indicador = h.id_indicador
                WHERE i.codigo = 'NY.GDP.PCAP.CD'
                GROUP BY t.anio
                ORDER BY t.anio
                """;

        List<Object[]> filas = jdbc.query(sql, (rs, n) -> new Object[]{rs.getInt("anio"), rs.getDouble("promedio")});
        if (filas.isEmpty()) {
            return List.of();
        }

        double min = filas.stream().mapToDouble(f -> (Double) f[1]).min().orElse(0);
        double max = filas.stream().mapToDouble(f -> (Double) f[1]).max().orElse(0);
        java.text.NumberFormat nf = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US);

        List<CintaBarra> barras = new ArrayList<>();
        for (Object[] f : filas) {
            int anio = (Integer) f[0];
            double v = (Double) f[1];
            int altura = (min == max) ? 50 : (int) Math.round(10 + 90 * (v - min) / (max - min));
            barras.add(new CintaBarra(anio, nf.format(Math.round(v)), altura));
        }
        return barras;
    }
}

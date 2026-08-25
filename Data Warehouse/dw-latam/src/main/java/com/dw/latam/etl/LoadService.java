package com.dw.latam.etl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * LOAD: carga las dimensiones y los hechos en PostgreSQL.
 * Estrategia idempotente: TRUNCATE + recarga completa.
 */
@Service
public class LoadService {

    private static final int LOTE = 500;

    private final JdbcTemplate jdbc;

    public LoadService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void cargar(ResultadoTransformacion r) {
        jdbc.execute("TRUNCATE TABLE hechos_indicadores, dim_pais, dim_tiempo, dim_indicador RESTART IDENTITY CASCADE");

        // ---- Dimension pais -------------------------------------------------
        jdbc.batchUpdate("INSERT INTO dim_pais (id_pais, codigo_iso3, nombre, subregion) VALUES (?,?,?,?)",
                r.paises, LOTE,
                (ps, p) -> {
                    ps.setInt(1, Integer.parseInt(p[0]));
                    ps.setString(2, p[1]);
                    ps.setString(3, p[2]);
                    ps.setString(4, p[3]);
                });

        // ---- Dimension tiempo -----------------------------------------------
        jdbc.batchUpdate("INSERT INTO dim_tiempo (id_tiempo, anio, decada) VALUES (?,?,?)",
                r.anios, LOTE,
                (ps, anio) -> {
                    ps.setInt(1, anio);
                    ps.setInt(2, anio);
                    ps.setInt(3, (anio / 10) * 10);
                });

        // ---- Dimension indicador --------------------------------------------
        jdbc.batchUpdate(
                "INSERT INTO dim_indicador (id_indicador, codigo, nombre, unidad, categoria) VALUES (?,?,?,?,?)",
                r.indicadores, LOTE,
                (ps, i) -> {
                    ps.setInt(1, Integer.parseInt(i[0]));
                    ps.setString(2, i[1]);
                    ps.setString(3, i[2]);
                    ps.setString(4, i[3]);
                    ps.setString(5, i[4]);
                });

        // ---- Hechos ----------------------------------------------------------
        Map<String, Integer> idPais = new HashMap<>();
        for (String[] p : r.paises) idPais.put(p[1], Integer.parseInt(p[0]));
        Map<String, Integer> idIndicador = new HashMap<>();
        for (String[] i : r.indicadores) idIndicador.put(i[1], Integer.parseInt(i[0]));

        jdbc.batchUpdate(
                "INSERT INTO hechos_indicadores (id_pais, id_tiempo, id_indicador, valor) VALUES (?,?,?,?)",
                r.hechos, LOTE,
                (ps, h) -> {
                    ps.setInt(1, idPais.get(h.iso3()));
                    ps.setInt(2, h.anio());
                    ps.setInt(3, idIndicador.get(h.codigoIndicador()));
                    ps.setDouble(4, h.valor());
                });

        // Sincronizar secuencias SERIAL con los ids explicitos insertados
        jdbc.execute("SELECT setval(pg_get_serial_sequence('dim_pais','id_pais'), (SELECT MAX(id_pais) FROM dim_pais))");
        jdbc.execute("SELECT setval(pg_get_serial_sequence('dim_indicador','id_indicador'), (SELECT MAX(id_indicador) FROM dim_indicador))");

        System.out.printf("[LOAD] Carga completada: %d paises, %d anios, %d indicadores, %d hechos%n",
                r.paises.size(), r.anios.size(), r.indicadores.size(), r.hechos.size());
    }
}

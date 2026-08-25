package com.dw.latam.etl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Exporta el resultado del TRANSFORM a CSV (data/processed),
 * entregable de "datos procesados" y entrada alternativa de carga
 * via sql/04_carga_csv.sql.
 */
@Component
public class CsvExporter {

    private static final CSVFormat FORMATO = CSVFormat.DEFAULT.builder()
            .setHeader()
            .build();

    public void exportar(ResultadoTransformacion r, Path dirProcesados) {
        try {
            Files.createDirectories(dirProcesados);
            exportarPaises(r, dirProcesados.resolve("dim_pais.csv"));
            exportarTiempos(r, dirProcesados.resolve("dim_tiempo.csv"));
            exportarIndicadores(r, dirProcesados.resolve("dim_indicador.csv"));
            exportarHechos(r, dirProcesados.resolve("hechos_indicadores.csv"));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron escribir los CSV procesados", e);
        }
        System.out.println("[TRANSFORM] CSV procesados generados en: " + dirProcesados.toAbsolutePath());
    }

    private void exportarPaises(ResultadoTransformacion r, Path archivo) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8);
             CSVPrinter csv = new CSVPrinter(w, FORMATO)) {
            csv.printRecord("id_pais", "codigo_iso3", "nombre", "subregion");
            for (String[] p : r.paises) {
                csv.printRecord((Object[]) p);
            }
        }
    }

    private void exportarTiempos(ResultadoTransformacion r, Path archivo) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8);
             CSVPrinter csv = new CSVPrinter(w, FORMATO)) {
            csv.printRecord("id_tiempo", "anio", "decada");
            for (Integer anio : r.anios) {
                csv.printRecord(anio, anio, (anio / 10) * 10);
            }
        }
    }

    private void exportarIndicadores(ResultadoTransformacion r, Path archivo) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8);
             CSVPrinter csv = new CSVPrinter(w, FORMATO)) {
            csv.printRecord("id_indicador", "codigo", "nombre", "unidad", "categoria");
            for (String[] i : r.indicadores) {
                csv.printRecord((Object[]) i);
            }
        }
    }

    private void exportarHechos(ResultadoTransformacion r, Path archivo) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8);
             CSVPrinter csv = new CSVPrinter(w, FORMATO)) {
            csv.printRecord("id_pais", "id_tiempo", "id_indicador", "valor");
            var idsPaises = idsPorIso3(r);
            var idsIndicadores = idsPorCodigo(r);
            for (HechoRow h : r.hechos) {
                csv.printRecord(
                        idsPaises.get(h.iso3()),
                        h.anio(),
                        idsIndicadores.get(h.codigoIndicador()),
                        String.valueOf(h.valor()));
            }
        }
    }

    static java.util.Map<String, Integer> idsPorIso3(ResultadoTransformacion r) {
        var m = new java.util.HashMap<String, Integer>();
        for (String[] p : r.paises) m.put(p[1], Integer.parseInt(p[0]));
        return m;
    }

    static java.util.Map<String, Integer> idsPorCodigo(ResultadoTransformacion r) {
        var m = new java.util.HashMap<String, Integer>();
        for (String[] i : r.indicadores) m.put(i[1], Integer.parseInt(i[0]));
        return m;
    }
}

package com.dw.latam.etl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * EXTRACT: descarga los datos desde la API REST v2 del Banco Mundial
 * (https://api.worldbank.org/v2). La respuesta llega en formato JSON y se
 * guarda tal cual en data/raw/{indicador}.json como respaldo de la extraccion.
 */
@Component
public class WorldBankClient {

    private static final String URL_PLANTILLA =
            "https://api.worldbank.org/v2/country/%s/indicator/%s?format=json&date=%d:%d&per_page=1000";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Descarga todas las series (paises x anios) de un indicador.
     *
     * @param codigosPaises codigos ISO-3 unidos con ';' (la API admite multiples paises por llamada)
     * @param indicador     codigo del indicador del Banco Mundial
     * @param anioDesde     primer anio del rango
     * @param anioHasta     ultimo anio del rango
     * @param dirRaw        carpeta donde se respalda el JSON crudo
     */
    public List<RawRecord> extraer(String codigosPaises, String indicador,
                                   int anioDesde, int anioHasta, Path dirRaw) {
        String url = String.format(URL_PLANTILLA, codigosPaises, indicador, anioDesde, anioHasta);
        System.out.printf("[EXTRACT] GET %s%n", url);

        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> respuesta;
        try {
            respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException("Fallo la llamada a la API del Banco Mundial: " + url, e);
        }
        if (respuesta.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + respuesta.statusCode() + " al consultar " + url);
        }

        // Respaldo del dato original (entregable: datos crudos)
        try {
            Files.createDirectories(dirRaw);
            Files.writeString(dirRaw.resolve(indicador + ".json"), respuesta.body());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el JSON crudo de " + indicador, e);
        }

        return parsear(respuesta.body(), indicador);
    }

    /** Convierte la respuesta JSON en una lista plana de registros crudos. */
    private List<RawRecord> parsear(String cuerpoJson, String indicador) {
        JsonNode raiz;
        try {
            raiz = mapper.readTree(cuerpoJson);
        } catch (IOException e) {
            throw new IllegalStateException("JSON invalido para el indicador " + indicador, e);
        }
        // Estructura: [metaPaginacion, [registros...]]
        if (!raiz.isArray() || raiz.size() < 2 || !raiz.get(1).isArray()) {
            throw new IllegalStateException("Estructura inesperada en la respuesta del indicador " + indicador);
        }

        List<RawRecord> registros = new ArrayList<>();
        for (JsonNode nodo : raiz.get(1)) {
            int anio = Integer.parseInt(nodo.path("date").asText().trim());
            Double valor = nodo.path("value").isMissingNode() || nodo.path("value").isNull()
                    ? null
                    : nodo.path("value").asDouble();
            registros.add(new RawRecord(
                    nodo.path("countryiso3code").asText("").trim(),
                    nodo.path("country").path("value").asText("").trim(),
                    nodo.path("indicator").path("id").asText(indicador).trim(),
                    nodo.path("indicator").path("value").asText("").trim(),
                    anio,
                    valor));
        }
        System.out.printf("[EXTRACT] %-16s -> %d registros crudos recibidos%n", indicador, registros.size());
        return registros;
    }
}

package com.dw.latam.etl;

/**
 * Registro crudo tal como lo entrega la API del Banco Mundial,
 * previo a cualquier limpieza o estandarizacion.
 *
 * @param iso3                  codigo ISO-3 del pais (ej. "ARG")
 * @param paisFuente            nombre del pais segun la fuente (en ingles)
 * @param codigoIndicador       codigo original del indicador (ej. "NY.GDP.PCAP.CD")
 * @param nombreIndicadorFuente nombre del indicador segun la fuente (en ingles)
 * @param anio                  anio de la observacion
 * @param valor                 valor medido (null si la fuente no reporta dato)
 */
public record RawRecord(
        String iso3,
        String paisFuente,
        String codigoIndicador,
        String nombreIndicadorFuente,
        int anio,
        Double valor) {
}

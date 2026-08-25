package com.dw.latam.etl;

/**
 * Fila ya transformada, lista para convertirse en hecho del DW.
 *
 * @param iso3            codigo ISO-3 estandarizado
 * @param anio            anio de la observacion
 * @param codigoIndicador codigo del indicador
 * @param valor           valor medido (nunca nulo: los nulos se excluyen antes)
 */
public record HechoRow(String iso3, int anio, String codigoIndicador, double valor) {
}

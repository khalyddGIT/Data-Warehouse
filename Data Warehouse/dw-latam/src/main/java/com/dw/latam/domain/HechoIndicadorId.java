package com.dw.latam.domain;

import java.io.Serializable;
import java.util.Objects;

/** Clave primaria compuesta de la tabla de hechos (pais, tiempo, indicador). */
public class HechoIndicadorId implements Serializable {

    private Integer idPais;
    private Integer idTiempo;
    private Integer idIndicador;

    public HechoIndicadorId() { }

    public HechoIndicadorId(Integer idPais, Integer idTiempo, Integer idIndicador) {
        this.idPais = idPais;
        this.idTiempo = idTiempo;
        this.idIndicador = idIndicador;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HechoIndicadorId that)) return false;
        return Objects.equals(idPais, that.idPais)
                && Objects.equals(idTiempo, that.idTiempo)
                && Objects.equals(idIndicador, that.idIndicador);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPais, idTiempo, idIndicador);
    }
}

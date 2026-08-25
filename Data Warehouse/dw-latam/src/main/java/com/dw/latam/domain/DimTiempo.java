package com.dw.latam.domain;

import jakarta.persistence.*;

/** Dimension temporal con grano anual. */
@Entity
@Table(name = "dim_tiempo")
public class DimTiempo {

    /** El identificador coincide con el anio para simplificar la navegacion. */
    @Id
    @Column(name = "id_tiempo")
    private Integer idTiempo;

    @Column(name = "anio", nullable = false, unique = true)
    private Integer anio;

    @Column(name = "decada", nullable = false)
    private Integer decada;

    public DimTiempo() { }

    public DimTiempo(Integer anio) {
        this.idTiempo = anio;
        this.anio = anio;
        this.decada = (anio / 10) * 10;
    }

    public Integer getIdTiempo() { return idTiempo; }
    public Integer getAnio() { return anio; }
    public Integer getDecada() { return decada; }
}

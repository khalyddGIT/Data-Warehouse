package com.dw.latam.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Tabla de hechos: valor de un indicador para un pais y anio. */
@Entity
@Table(name = "hechos_indicadores")
@IdClass(HechoIndicadorId.class)
public class HechoIndicador {

    @Id
    @Column(name = "id_pais")
    private Integer idPais;

    @Id
    @Column(name = "id_tiempo")
    private Integer idTiempo;

    @Id
    @Column(name = "id_indicador")
    private Integer idIndicador;

    @Column(name = "valor", precision = 18, scale = 4)
    private BigDecimal valor;

    public HechoIndicador() { }

    public HechoIndicador(Integer idPais, Integer idTiempo, Integer idIndicador, BigDecimal valor) {
        this.idPais = idPais;
        this.idTiempo = idTiempo;
        this.idIndicador = idIndicador;
        this.valor = valor;
    }

    public Integer getIdPais() { return idPais; }
    public Integer getIdTiempo() { return idTiempo; }
    public Integer getIdIndicador() { return idIndicador; }
    public BigDecimal getValor() { return valor; }
}

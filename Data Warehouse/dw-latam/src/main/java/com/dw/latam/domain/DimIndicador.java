package com.dw.latam.domain;

import jakarta.persistence.*;

/** Dimension/catalogo de indicadores. */
@Entity
@Table(name = "dim_indicador")
public class DimIndicador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_indicador")
    private Integer idIndicador;

    @Column(name = "codigo", nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "unidad", nullable = false, length = 40)
    private String unidad;

    @Column(name = "categoria", nullable = false, length = 20)
    private String categoria;

    public DimIndicador() { }

    public DimIndicador(Integer idIndicador, String codigo, String nombre, String unidad, String categoria) {
        this.idIndicador = idIndicador;
        this.codigo = codigo;
        this.nombre = nombre;
        this.unidad = unidad;
        this.categoria = categoria;
    }

    public Integer getIdIndicador() { return idIndicador; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getUnidad() { return unidad; }
    public String getCategoria() { return categoria; }
}

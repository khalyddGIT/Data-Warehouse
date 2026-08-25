package com.dw.latam.domain;

import jakarta.persistence.*;

/** Dimension geografica: paises de America Latina incluidos en el analisis. */
@Entity
@Table(name = "dim_pais")
public class DimPais {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pais")
    private Integer idPais;

    @Column(name = "codigo_iso3", nullable = false, unique = true, length = 3)
    private String codigoIso3;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name = "subregion", nullable = false, length = 30)
    private String subregion;

    public DimPais() { }

    public DimPais(Integer idPais, String codigoIso3, String nombre, String subregion) {
        this.idPais = idPais;
        this.codigoIso3 = codigoIso3;
        this.nombre = nombre;
        this.subregion = subregion;
    }

    public Integer getIdPais() { return idPais; }
    public String getCodigoIso3() { return codigoIso3; }
    public String getNombre() { return nombre; }
    public String getSubregion() { return subregion; }
}

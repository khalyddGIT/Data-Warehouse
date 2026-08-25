package com.dw.latam.repository;

import com.dw.latam.domain.DimPais;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaisRepository extends JpaRepository<DimPais, Integer> {

    List<DimPais> findAllByOrderByNombreAsc();

    Optional<DimPais> findByCodigoIso3(String codigoIso3);
}

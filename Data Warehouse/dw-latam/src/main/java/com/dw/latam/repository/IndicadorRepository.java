package com.dw.latam.repository;

import com.dw.latam.domain.DimIndicador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IndicadorRepository extends JpaRepository<DimIndicador, Integer> {

    List<DimIndicador> findAllByOrderByCategoriaAscIdIndicadorAsc();

    Optional<DimIndicador> findByCodigo(String codigo);
}

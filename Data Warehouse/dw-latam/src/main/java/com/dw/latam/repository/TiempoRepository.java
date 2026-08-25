package com.dw.latam.repository;

import com.dw.latam.domain.DimTiempo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TiempoRepository extends JpaRepository<DimTiempo, Integer> {

    List<DimTiempo> findAllByOrderByAnioAsc();
}

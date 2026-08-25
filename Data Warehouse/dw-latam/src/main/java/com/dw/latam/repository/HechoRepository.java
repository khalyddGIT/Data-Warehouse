package com.dw.latam.repository;

import com.dw.latam.domain.HechoIndicador;
import com.dw.latam.domain.HechoIndicadorId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HechoRepository extends JpaRepository<HechoIndicador, HechoIndicadorId> {
}

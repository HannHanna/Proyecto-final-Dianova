package com.dianova.repository;

import com.dianova.domain.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    List<Etiqueta> findAllByOrderByNombreAsc();
}

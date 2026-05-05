package com.inventario.inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventario.inventario.dto.BodegaRequestDTO;
import com.inventario.inventario.model.Bodega;

@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {


    

}

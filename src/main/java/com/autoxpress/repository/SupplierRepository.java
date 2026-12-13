package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.entity.SupplierEntity;

public interface SupplierRepository extends JpaRepository<SupplierEntity, Integer> {

    List<SupplierEntity> findAllByOrderBySupplierIdAsc();
}

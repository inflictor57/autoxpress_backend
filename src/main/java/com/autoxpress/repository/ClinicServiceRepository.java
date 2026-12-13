package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.entity.ClinicServiceEntity;

public interface ClinicServiceRepository extends JpaRepository<ClinicServiceEntity, Integer> {

    List<ClinicServiceEntity> findAllByOrderByNameAsc();
}

package com.autoxpress.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.ClinicJobEntity;

public interface ClinicJobRepository extends JpaRepository<ClinicJobEntity, Integer> {

    // Tire Clinic screen: newest first, with customer and service loaded in the same query
    @Query("select j from ClinicJobEntity j join fetch j.customer join fetch j.service "
            + "order by j.jobDate desc, j.jobId desc")
    List<ClinicJobEntity> findAllWithDetails();

    // Reports: completed jobs between two dates (inclusive), with their service so we can read the price
    @Query("select j from ClinicJobEntity j join fetch j.service "
            + "where j.status = 'Completed' and j.jobDate >= :firstDay and j.jobDate <= :lastDay")
    List<ClinicJobEntity> findCompletedBetween(@Param("firstDay") LocalDate firstDay, @Param("lastDay") LocalDate lastDay);
}

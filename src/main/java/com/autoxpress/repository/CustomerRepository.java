package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.CustomerEntity;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Integer> {

    @Query("select c from CustomerEntity c where c.name like :pattern or c.phone like :pattern order by c.customerId")
    List<CustomerEntity> search(@Param("pattern") String pattern);
}

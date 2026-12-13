package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoxpress.entity.CategoryEntity;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Integer> {

    List<CategoryEntity> findAllByOrderByNameAsc();
}

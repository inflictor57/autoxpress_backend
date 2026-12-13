package com.autoxpress.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autoxpress.entity.ProductEntity;

public interface ProductRepository extends JpaRepository<ProductEntity, Integer> {

    // JPQL: written against the Java classes, not the tables. "join fetch" loads the category in the same query.
    @Query("select p from ProductEntity p join fetch p.category c "
            + "where p.name like :pattern or p.brand like :pattern or c.name like :pattern "
            + "order by p.productId")
    List<ProductEntity> search(@Param("pattern") String pattern);
}

package com.budiluhur.catalog.repository;

import com.budiluhur.catalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    // Derived query method for Mini Challenge (Step Mini Challenge Page 22)
    List<Product> findByNameContainingIgnoreCase(String keyword);
}

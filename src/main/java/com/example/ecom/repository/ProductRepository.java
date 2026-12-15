package com.example.ecom.repository;

import com.example.ecom.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
    List<Product> findByActiveTrue();

    @Query("SELECT p FROM Product p where p.active = true and p.stockQuantity > 0  and lower(p.name) LIKE LOWER(CONCAT('%', :keyword ,'%'))")
    List<Product> searchProducts(@Param("keyword") String keyword);
}

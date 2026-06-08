package com.inventory.repository;
import com.inventory.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
    Page<Product> findByCompanyNit(String companyNit, Pageable pageable);
    @Query("SELECT p FROM Product p WHERE p.active=true AND (LOWER(p.name) LIKE LOWER(CONCAT('%',:s,'%')) OR LOWER(p.code) LIKE LOWER(CONCAT('%',:s,'%')))")
    Page<Product> search(@Param("s") String s, Pageable pageable);
}

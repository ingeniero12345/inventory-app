package com.inventory.repository;
import com.inventory.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
@Repository
public interface CompanyRepository extends JpaRepository<Company, String> {
    boolean existsByNit(String nit);
    @Query("SELECT c FROM Company c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%',:s,'%')) OR LOWER(c.nit) LIKE LOWER(CONCAT('%',:s,'%'))")
    Page<Company> search(@Param("s") String s, Pageable pageable);
}

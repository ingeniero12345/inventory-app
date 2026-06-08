package com.inventory.repository;
import com.inventory.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Page<Inventory> findByCompanyNit(String companyNit, Pageable pageable);
    Optional<Inventory> findByProductIdAndCompanyNit(Long productId, String companyNit);
    @Query("SELECT i FROM Inventory i JOIN FETCH i.product JOIN FETCH i.company WHERE i.company.nit=:nit")
    List<Inventory> findByCompanyNitWithDetails(@Param("nit") String nit);
}

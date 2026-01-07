package com.hrms.hrm.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.Sale;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    Optional<Sale> findBySaleId(String saleId);

    List<Sale> findByEmployeeId(Long employeeId);

    List<Sale> findBySaleDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE s.employee.id = :employeeId AND s.saleDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalSalesByEmployeeAndDateRange(@Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE s.employee.company.id = :companyId AND s.saleDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalSalesByCompanyAndDateRange(@Param("companyId") Long companyId,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}

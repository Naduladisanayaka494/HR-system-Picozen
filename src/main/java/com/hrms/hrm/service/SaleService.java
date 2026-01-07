package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.Sale;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.SaleRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;

    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    public Sale getSaleById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));
    }

    public Sale getSaleBySaleId(String saleId) {
        return saleRepository.findBySaleId(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with ID: " + saleId));
    }

    public List<Sale> getSalesByEmployee(Long employeeId) {
        return saleRepository.findByEmployeeId(employeeId);
    }

    public List<Sale> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleRepository.findBySaleDateBetween(startDate, endDate);
    }

    public Sale createSale(Sale sale) {
        // Generate sale ID
        sale.setSaleId("SALE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        // Calculate total amount
        BigDecimal totalAmount = sale.getUnitPrice()
                .multiply(new BigDecimal(sale.getQuantity()));
        sale.setTotalAmount(totalAmount);

        if (sale.getSaleDate() == null) {
            sale.setSaleDate(LocalDate.now());
        }

        return saleRepository.save(sale);
    }

    public Sale updateSale(Long id, Sale saleDetails) {
        Sale sale = getSaleById(id);

        sale.setCustomerName(saleDetails.getCustomerName());
        sale.setCustomerEmail(saleDetails.getCustomerEmail());
        sale.setCustomerPhone(saleDetails.getCustomerPhone());
        sale.setProductService(saleDetails.getProductService());
        sale.setQuantity(saleDetails.getQuantity());
        sale.setUnitPrice(saleDetails.getUnitPrice());

        BigDecimal totalAmount = sale.getUnitPrice()
                .multiply(new BigDecimal(sale.getQuantity()));
        sale.setTotalAmount(totalAmount);

        sale.setPaymentMethod(saleDetails.getPaymentMethod());
        sale.setPaymentStatus(saleDetails.getPaymentStatus());
        sale.setNotes(saleDetails.getNotes());

        return saleRepository.save(sale);
    }

    public BigDecimal getTotalSalesByEmployee(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return saleRepository.getTotalSalesByEmployeeAndDateRange(employeeId, startDate, endDate);
    }

    public BigDecimal getTotalSalesByCompany(Long companyId, LocalDate startDate, LocalDate endDate) {
        return saleRepository.getTotalSalesByCompanyAndDateRange(companyId, startDate, endDate);
    }

    public void deleteSale(Long id) {
        saleRepository.deleteById(id);
    }
}

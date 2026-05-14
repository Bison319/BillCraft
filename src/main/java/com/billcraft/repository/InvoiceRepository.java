package com.billcraft.repository;

import com.billcraft.domain.entity.Invoice;
import com.billcraft.domain.enums.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByCustomerId(Long customerId);
    List<Invoice> findByInvoiceStatus(InvoiceStatus status);
    List<Invoice> findByDueDateBeforeAndInvoiceStatusNot(LocalDate date, InvoiceStatus status);

    @Query("SELECT i FROM Invoice i WHERE " +
           "(:customerId IS NULL OR i.customer.id = :customerId) AND " +
           "(:status IS NULL OR i.invoiceStatus = :status) AND " +
           "(:startDate IS NULL OR i.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR i.createdAt <= :endDate)")
    Page<Invoice> search(@Param("customerId") Long customerId,
                         @Param("status") InvoiceStatus status,
                         @Param("startDate") LocalDateTime startDate,
                         @Param("endDate") LocalDateTime endDate,
                         Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceStatus IN ('PARTIALLY_PAID', 'OVERDUE', 'DRAFT') AND i.pendingAmount > 0")
    List<Invoice> findPendingDues();

    @Query("SELECT i FROM Invoice i WHERE i.customer.id = :customerId " +
           "AND (:startDate IS NULL OR i.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR i.createdAt <= :endDate) " +
           "AND (:minAmount IS NULL OR i.totalAmount >= :minAmount) " +
           "AND (:maxAmount IS NULL OR i.totalAmount <= :maxAmount) " +
           "AND (:status IS NULL OR i.invoiceStatus = :status) " +
           "ORDER BY i.createdAt DESC")
    List<Invoice> findByCustomerFiltered(@Param("customerId") Long customerId,
                                          @Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate,
                                          @Param("minAmount") java.math.BigDecimal minAmount,
                                          @Param("maxAmount") java.math.BigDecimal maxAmount,
                                          @Param("status") InvoiceStatus status);
}

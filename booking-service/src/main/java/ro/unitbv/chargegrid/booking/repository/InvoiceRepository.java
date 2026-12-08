package ro.unitbv.chargegrid.booking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unitbv.chargegrid.booking.entity.Invoice;
import ro.unitbv.chargegrid.booking.entity.PaymentStatus;

import java.math.BigDecimal;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("select i from Invoice i where (:userId is null or i.userId = :userId)"
            + " and (:status is null or i.paymentStatus = :status)")
    Page<Invoice> search(@Param("userId") Long userId, @Param("status") PaymentStatus status, Pageable pageable);

    /** Null dacă nu există facturi cu acest status. */
    @Query("select sum(i.totalAmount) from Invoice i where i.paymentStatus = :status")
    BigDecimal sumByPaymentStatus(@Param("status") PaymentStatus status);
}

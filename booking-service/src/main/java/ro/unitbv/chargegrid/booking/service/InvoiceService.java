package ro.unitbv.chargegrid.booking.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.InvoiceDto;
import ro.unitbv.chargegrid.booking.entity.ChargingSession;
import ro.unitbv.chargegrid.booking.entity.Invoice;
import ro.unitbv.chargegrid.booking.entity.PaymentStatus;
import ro.unitbv.chargegrid.booking.repository.InvoiceRepository;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.PageResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class InvoiceService {
    private final InvoiceRepository invoices;

    public InvoiceService(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @Transactional
    public Invoice generate(ChargingSession session, BigDecimal pricePerKwh, String currency) {
        return invoices.save(new Invoice(session, pricePerKwh, total(session.getEnergyKwh(), pricePerKwh), currency));
    }

    /** Total = energie × preț per kWh, rotunjit la bani (2 zecimale). */
    static BigDecimal total(BigDecimal energyKwh, BigDecimal pricePerKwh) {
        return energyKwh.multiply(pricePerKwh).setScale(2, RoundingMode.HALF_UP);
    }

    /** ownerId null = toate facturile (administrator). */
    @Transactional(readOnly = true)
    public PageResponse<InvoiceDto> list(Long ownerId, PaymentStatus status, Pageable pageable) {
        return PageResponse.of(invoices.search(ownerId, status, pageable).map(InvoiceDto::from));
    }

    @Transactional(readOnly = true)
    public InvoiceDto get(Long ownerId, long id) {
        return InvoiceDto.from(find(ownerId, id));
    }

    /** Plată simulată: doar titularul își poate plăti factura. */
    @Transactional
    public InvoiceDto pay(long userId, long id, PaymentStatus status) {
        if (status != PaymentStatus.PAID) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O factură poate fi doar marcată ca plătită (PAID)");
        }
        Invoice invoice = find(userId, id);
        if (invoice.getPaymentStatus() == PaymentStatus.PAID) {
            throw new ApiException(HttpStatus.CONFLICT, "Factura este deja plătită");
        }
        invoice.markPaid();
        return InvoiceDto.from(invoice);
    }

    private Invoice find(Long ownerId, long id) {
        return invoices.findById(id)
                .filter(i -> ownerId == null || i.getUserId().equals(ownerId))
                .orElseThrow(() -> ApiException.notFound("Factura " + id));
    }
}

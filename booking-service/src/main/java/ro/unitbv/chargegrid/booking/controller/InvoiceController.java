package ro.unitbv.chargegrid.booking.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.InvoiceDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.InvoicePaymentRequest;
import ro.unitbv.chargegrid.booking.entity.PaymentStatus;
import ro.unitbv.chargegrid.booking.service.InvoiceService;
import ro.unitbv.chargegrid.common.CurrentUser;
import ro.unitbv.chargegrid.common.PageResponse;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public PageResponse<InvoiceDto> getInvoices(@AuthenticationPrincipal Jwt jwt,
                                                @RequestParam(name = "paymentStatus", required = false) PaymentStatus paymentStatus,
                                                Pageable pageable) {
        return invoiceService.list(owner(jwt), paymentStatus, pageable);
    }

    @GetMapping("/{id}")
    public InvoiceDto getInvoice(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") long id) {
        return invoiceService.get(owner(jwt), id);
    }

    /** Plată simulată: body {"paymentStatus": "PAID"}. */
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('DRIVER')")
    public InvoiceDto markPaid(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") long id,
                               @Valid @RequestBody InvoicePaymentRequest req) {
        return invoiceService.pay(CurrentUser.id(jwt), id, req.paymentStatus());
    }

    private static Long owner(Jwt jwt) {
        return CurrentUser.hasRole(jwt, "ROLE_ADMIN") ? null : CurrentUser.id(jwt);
    }
}

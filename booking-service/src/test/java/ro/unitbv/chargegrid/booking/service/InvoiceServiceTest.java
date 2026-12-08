package ro.unitbv.chargegrid.booking.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceServiceTest {

    @Test
    void totalIsEnergyTimesPriceRoundedToCents() {
        assertEquals(new BigDecimal("73.20"), InvoiceService.total(new BigDecimal("30.5"), new BigDecimal("2.40")));
        assertEquals(new BigDecimal("1.85"), InvoiceService.total(new BigDecimal("1.234"), new BigDecimal("1.5")));
        assertEquals(new BigDecimal("0.00"), InvoiceService.total(BigDecimal.ZERO, new BigDecimal("2.40")));
    }
}

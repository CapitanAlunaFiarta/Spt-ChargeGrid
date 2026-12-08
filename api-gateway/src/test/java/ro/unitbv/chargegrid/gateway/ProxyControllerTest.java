package ro.unitbv.chargegrid.gateway;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProxyControllerTest {

    @Test
    void resourceIsTheSegmentAfterApi() {
        assertEquals("stations", ProxyController.resourceOf("/api/stations/1/connectors"));
        assertEquals("auth", ProxyController.resourceOf("/api/auth/login"));
        assertEquals("invoices", ProxyController.resourceOf("/api/invoices"));
        assertEquals("", ProxyController.resourceOf("/api"));
    }
}

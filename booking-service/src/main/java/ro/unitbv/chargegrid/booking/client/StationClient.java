package ro.unitbv.chargegrid.booking.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.JwtService;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Clientul REST către station-service. Se autentifică cu un token de serviciu (ROLE_SERVICE),
 * semnat cu aceeași cheie JWT, valabil 5 minute.
 */
@Component
public class StationClient {
    public static final String AVAILABLE = "AVAILABLE";
    public static final String RESERVED = "RESERVED";
    public static final String CHARGING = "CHARGING";

    private final RestClient http;
    private final JwtService jwtService;

    public StationClient(@Value("${chargegrid.station-service.url}") String baseUrl, JwtService jwtService) {
        this.http = RestClient.create(baseUrl);
        this.jwtService = jwtService;
    }

    /** Răspunsul GET /api/connectors/{id} din station-service (doar câmpurile folosite aici). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConnectorInfo(Long id, Long stationId, String connectorType, BigDecimal maxPowerKw,
                                String status, BigDecimal pricePerKwh, String currency) {
    }

    public ConnectorInfo getConnector(long id) {
        return http.get()
                .uri("/api/connectors/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve()
                .onStatus(code -> code.value() == 404, (req, res) -> {
                    throw ApiException.notFound("Conectorul " + id);
                })
                .body(ConnectorInfo.class);
    }

    public void setStatus(long id, String status) {
        http.patch()
                .uri("/api/connectors/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("status", status))
                .retrieve()
                .toBodilessEntity();
    }

    private String bearer() {
        return "Bearer " + jwtService.issue(0L, "booking-service", List.of("ROLE_SERVICE"), Duration.ofMinutes(5));
    }
}

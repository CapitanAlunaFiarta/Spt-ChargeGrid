package ro.unitbv.chargegrid.gateway;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * API Gateway: primește orice cerere /api/** și o trimite mai departe serviciului care deține resursa,
 * după al doilea segment din URI (/api/{resursa}/...). Tokenul JWT trece neschimbat; fiecare
 * serviciu îl validează singur.
 */
@RestController
public class ProxyController {
    private static final List<String> FORWARDED_HEADERS =
            List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, HttpHeaders.ACCEPT);

    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final Map<String, String> routes;

    public ProxyController(@Value("${gateway.identity-url}") String identity,
                           @Value("${gateway.station-url}") String station,
                           @Value("${gateway.booking-url}") String booking) {
        this.routes = Map.ofEntries(
                Map.entry("auth", identity), Map.entry("users", identity),
                Map.entry("stations", station), Map.entry("connectors", station), Map.entry("tariffs", station),
                Map.entry("vehicles", booking), Map.entry("reservations", booking), Map.entry("sessions", booking),
                Map.entry("invoices", booking), Map.entry("stats", booking));
    }

    /** "/api/stations/1/connectors" -> "stations" */
    static String resourceOf(String path) {
        String[] parts = path.split("/");
        return parts.length > 2 ? parts[2] : "";
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request, @RequestBody(required = false) byte[] body)
            throws InterruptedException {
        String target = routes.get(resourceOf(request.getRequestURI()));
        if (target == null) {
            return error(HttpStatus.NOT_FOUND, "Resursă necunoscută: " + request.getRequestURI());
        }
        String query = request.getQueryString() != null ? "?" + request.getQueryString() : "";
        HttpRequest.Builder forward = HttpRequest.newBuilder(URI.create(target + request.getRequestURI() + query))
                .timeout(Duration.ofSeconds(30))
                .method(request.getMethod(), body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofByteArray(body));
        for (String header : FORWARDED_HEADERS) {
            String value = request.getHeader(header);
            if (value != null) {
                forward.header(header, value);
            }
        }
        try {
            HttpResponse<byte[]> response = http.send(forward.build(), HttpResponse.BodyHandlers.ofByteArray());
            ResponseEntity.BodyBuilder out = ResponseEntity.status(response.statusCode());
            response.headers().firstValue(HttpHeaders.CONTENT_TYPE).ifPresent(ct -> out.header(HttpHeaders.CONTENT_TYPE, ct));
            return out.body(response.body());
        } catch (IOException e) {
            return error(HttpStatus.BAD_GATEWAY, "Serviciul pentru " + request.getRequestURI() + " nu răspunde");
        }
    }

    private static ResponseEntity<byte[]> error(HttpStatus status, String message) {
        String json = "{\"status\":" + status.value() + ",\"error\":\"" + status.getReasonPhrase()
                + "\",\"message\":\"" + message.replace("\"", "'") + "\"}";
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(json.getBytes(StandardCharsets.UTF_8));
    }
}

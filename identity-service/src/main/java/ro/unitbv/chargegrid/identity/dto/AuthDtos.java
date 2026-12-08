package ro.unitbv.chargegrid.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ro.unitbv.chargegrid.identity.entity.RoleName;
import ro.unitbv.chargegrid.identity.entity.User;

import java.time.LocalDateTime;
import java.util.List;

/** DTO-urile identity-service, grupate într-un singur fișier. */
public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Size(min = 6, max = 72) String password,
            @NotBlank @Size(max = 50) String firstName,
            @NotBlank @Size(max = 50) String lastName,
            @Size(max = 20) String phone) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record AuthResponse(String token, String tokenType, long expiresIn, Long userId, List<String> roles) {
    }

    /** PATCH /api/users/{id}: câmpurile null rămân neschimbate. */
    public record UserUpdateRequest(RoleName role, Boolean enabled) {
    }

    public record UserDto(Long id, String email, String firstName, String lastName, String phone,
                          boolean enabled, List<String> roles, LocalDateTime createdAt) {
        public static UserDto from(User u) {
            List<String> roles = u.getRoles().stream().map(r -> r.getName().name()).sorted().toList();
            return new UserDto(u.getId(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getPhone(),
                    u.isEnabled(), roles, u.getCreatedAt());
        }
    }
}

package ro.unitbv.chargegrid.identity.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.JwtService;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.AuthResponse;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.LoginRequest;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.RegisterRequest;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.UserDto;
import ro.unitbv.chargegrid.identity.entity.RoleName;
import ro.unitbv.chargegrid.identity.entity.User;
import ro.unitbv.chargegrid.identity.repository.RoleRepository;
import ro.unitbv.chargegrid.identity.repository.UserRepository;

import java.time.Duration;
import java.util.List;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Duration tokenValidity;

    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder,
                       JwtService jwtService, @Value("${chargegrid.jwt.ttl-minutes}") long ttlMinutes) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenValidity = Duration.ofMinutes(ttlMinutes);
    }

    /** Orice cont nou primește rolul DRIVER; rolurile superioare le dă administratorul. */
    @Transactional
    public UserDto register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Există deja un cont cu acest email");
        }
        User user = new User(email, passwordEncoder.encode(req.password()),
                req.firstName().trim(), req.lastName().trim(), req.phone());
        user.getRoles().add(roles.findByName(RoleName.ROLE_DRIVER).orElseThrow());
        return UserDto.from(users.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email sau parolă greșită"));
        if (!user.isEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Contul este dezactivat");
        }
        List<String> roleNames = user.getRoles().stream().map(r -> r.getName().name()).sorted().toList();
        String token = jwtService.issue(user.getId(), user.getEmail(), roleNames, tokenValidity);
        return new AuthResponse(token, "Bearer", tokenValidity.toSeconds(), user.getId(), roleNames);
    }
}

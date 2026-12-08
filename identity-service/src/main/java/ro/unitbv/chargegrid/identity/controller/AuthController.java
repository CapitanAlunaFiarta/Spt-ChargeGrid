package ro.unitbv.chargegrid.identity.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.AuthResponse;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.LoginRequest;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.RegisterRequest;
import ro.unitbv.chargegrid.identity.dto.AuthDtos.UserDto;
import ro.unitbv.chargegrid.identity.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}

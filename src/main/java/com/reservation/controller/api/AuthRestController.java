package com.reservation.controller.api;

import com.reservation.dto.AuthResponse;
import com.reservation.dto.LoginRequest;
import com.reservation.dto.RegisterRequest;
import com.reservation.dto.UserProfileResponse;
import com.reservation.entity.User;
import com.reservation.security.JwtService;
import com.reservation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthRestController(AuthenticationManager authenticationManager,
                              JwtService jwtService,
                              UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    /**
     * Verifies credentials and returns a signed JWT.
     */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        return buildResponse(userService.getByEmail(request.email()));
    }

    /**
     * Registers a USER or OWNER account and immediately returns a JWT.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildResponse(user));
    }

    @GetMapping("/me")
    public UserProfileResponse me(@AuthenticationPrincipal UserDetails principal) {
        return UserProfileResponse.from(userService.getByEmail(principal.getUsername()));
    }

    /**
     * JWTs are stateless; logout is a client-side action (discard the token).
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Logged out. Discard the JWT on the client."));
    }

    private AuthResponse buildResponse(User user) {
        return new AuthResponse(
            jwtService.generateToken(user),
            "Bearer",
            jwtService.getExpirationSeconds(),
            UserProfileResponse.from(user)
        );
    }
}

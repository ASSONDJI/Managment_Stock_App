package com.example.Manager_Stock_Api.controller;

import com.example.Manager_Stock_Api.config.JwtUtil;
import com.example.Manager_Stock_Api.dto.AuthRequest;
import com.example.Manager_Stock_Api.dto.AuthResponse;
import com.example.Manager_Stock_Api.dto.RegisterRequest;
import com.example.Manager_Stock_Api.entity.Tenant;
import com.example.Manager_Stock_Api.entity.User;
import com.example.Manager_Stock_Api.enums.UserRole;
import com.example.Manager_Stock_Api.repository.UserRepository;
import com.example.Manager_Stock_Api.service.SubscriptionService;
import com.example.Manager_Stock_Api.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            // Créer un tenant avec période d'essai
            Tenant tenant = subscriptionService.createTenantWithTrial(request.getCompanyName());

            // Créer l'utilisateur admin
            User user = new User();
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setRole(UserRole.ADMIN);
            user.setTenant(tenant);
            user.setActive(true);

            // Sauvegarder l'utilisateur dans la base de données
            userRepository.save(user);

            // Générer le token
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
            String token = jwtUtil.generateToken(userDetails, tenant.getId());

            return ResponseEntity.ok(new AuthResponse(token, tenant.getId(), tenant.getSubscriptionPlan().name()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Récupérer l'utilisateur et son tenant
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Tenant tenant = user.getTenant();

        String token = jwtUtil.generateToken(userDetails, tenant.getId());

        return ResponseEntity.ok(new AuthResponse(token, tenant.getId(), tenant.getSubscriptionPlan().name()));
    }
}
package com.example.auth.web;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.domain.AppUser;
import com.example.auth.domain.UserEntity;
import com.example.auth.repo.UserRepository;
import com.example.auth.security.JwtService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
            );
            // load roles from DB
            AppUser user = userRepo.findByUsername(req.username()).orElseThrow();
            String token = jwtService.generateToken(user.getUsername(), user.getRole());
            return ResponseEntity.ok(Map.of("token", token));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "invalid_credentials"));
        }
    }
    
    @PostMapping("/register")
  
    public ResponseEntity<?> rigister(@RequestBody UserEntity req) {
    	
    	AppUser req1=new AppUser();
    	req1.setPassword(passwordEncoder.encode(req.getPassword()));
    	req1.setRole(req.getRole());
    	req1.setUsername(req.getUsername());
    	try {
    		AppUser save = userRepo.save(req1);
    		System.out.println(save);
    	}catch (Exception e) {
    		System.out.println(4);
			// TODO: handle exception
		}
		return ResponseEntity.status(200).body(Map.of("success", "user details updated successfully"));
    	
    }

    // DTO
    public record AuthRequest(String username, String password) {}
}

package com.example.auth.domain;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name="users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password; // encoded
    private String role; // comma separated, e.g. "ROLE_USER,ROLE_ADMIN"
}


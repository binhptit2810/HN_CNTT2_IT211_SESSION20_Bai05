package com.attraction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "auth_session")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String refreshTokenValue;
    
    @Column(nullable = false)
    private Boolean isRevoked = false;
    
    @Column(nullable = false)
    private Boolean isExpired = false;
    
    @Column(name = "fan_id", nullable = false)
    private Long fanId;
}

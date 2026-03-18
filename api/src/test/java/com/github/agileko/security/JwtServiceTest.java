package com.github.agileko.security;

import com.github.agileko.model.UsuarioEntity;
import com.github.agileko.model.enums.ProfileEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private JwtService jwtService;

    @Mock
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        jwtService = new JwtService();
        jwtService.setSecretKey("dGhpc2lzYXZlcnlsb25nc2VjcmV0a2V5Zm9yand0dG9rZW5nZW5lcmF0aW9uYW5kaXRzaG91bGRiZWF0bGVhc3QyNTZiaXRz");
        jwtService.setJwtExpiration(86400000); // 1 hour
    }

    @Test
    void testGenerateAndValidateToken() {
        when(userDetails.getUsername()).thenReturn("user@example.com");
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setNome("User");
        usuario.setEmail("user@example.com");
        usuario.setProfile(ProfileEnum.MEMBER);

        String token = jwtService.generateToken(usuario);
        assertNotNull(token);
        String username = jwtService.extractUsername(token);
        assertEquals("user@example.com", username);
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void testExtractClaim() {
        when(userDetails.getUsername()).thenReturn("user@example.com");
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setNome("User");
        usuario.setEmail("user@example.com");
        usuario.setProfile(ProfileEnum.MEMBER);

        String token = jwtService.generateToken(usuario);
        String subject = jwtService.extractClaim(token, claims -> claims.getSubject());
        assertEquals("user@example.com", subject);
    }

    @Test
    void testIsTokenExpired() {
        when(userDetails.getUsername()).thenReturn("user@example.com");
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setNome("User");
        usuario.setEmail("user@example.com");
        usuario.setProfile(ProfileEnum.MEMBER);

        jwtService.setJwtExpiration(-1000);
        String token = jwtService.generateToken(usuario);
        assertFalse(jwtService.isTokenValid(token, userDetails));
    }
}

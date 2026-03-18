package com.github.agileko.model;

import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.model.enums.ProfileEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioEntity implements UserDetails {

    @Id
    @GeneratedValue(
        strategy = jakarta.persistence.GenerationType.IDENTITY
    )
    private Long id;

    @NotNull
    private String nome;

    @NotNull
    private String senha;

    @NotNull
    @Column(unique = true)
    private String email;

    @NotNull
    @Enumerated(EnumType.STRING)
    private ProfileEnum profile;

    public UsuarioDto toDto() {
        return new UsuarioDto(
            this.id,
            this.nome,
            this.senha,
            this.email,
            this.profile
        );
    }

    public UsuarioResponseDto toResponseDto() {
        return new UsuarioResponseDto(
            this.id,
            this.nome,
            this.email,
            this.profile
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + profile.name()));
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

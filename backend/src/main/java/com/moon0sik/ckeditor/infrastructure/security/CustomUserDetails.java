package com.moon0sik.ckeditor.infrastructure.security;

import com.moon0sik.ckeditor.domain.user.User;
import io.jsonwebtoken.Claims;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 커스텀 UserDetails
 * - JWT Payload에서 복원 가능
 * - companySeq, userSeq 포함 (멀티테넌시)
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final Long companySeq;
    private final String email;
    private final String password;
    private final String name;
    private final List<String> roles;

    private CustomUserDetails(Long id, Long companySeq, String email, String password, String name,
            List<String> roles) {
        this.id = id;
        this.companySeq = companySeq;
        this.email = email;
        this.password = password;
        this.name = name;
        this.roles = roles;
    }

    /**
     * User 엔티티로부터 생성
     */
    public static CustomUserDetails from(User user) {
        return new CustomUserDetails(
                user.getId(),
                user.getCompanySeq(),
                user.getEmail(),
                user.getPassword(),
                user.getName(),
                List.of(user.getRole().name()));
    }

    /**
     * JWT Claims로부터 복원
     */
    @SuppressWarnings("unchecked")
    public static CustomUserDetails from(Claims claims) {
        return new CustomUserDetails(
                claims.get("userSeq", Long.class),
                claims.get("companySeq", Long.class),
                claims.getSubject(),
                "", // 비밀번호는 토큰에 없음
                claims.get("name", String.class),
                claims.get("roles", List.class));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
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

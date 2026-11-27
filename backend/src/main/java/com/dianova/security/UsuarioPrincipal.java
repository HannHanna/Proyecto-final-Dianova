package com.dianova.security;

import com.dianova.domain.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Usuario autenticado tal como lo ve Spring Security. */
public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String correo;
    private final String contrasenaHash;
    private final String rol;
    private final boolean activo;
    private final int tokenVersion;

    public UsuarioPrincipal(Long id, String correo, String contrasenaHash,
                            String rol, boolean activo, int tokenVersion) {
        this.id = id;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.rol = rol;
        this.activo = activo;
        this.tokenVersion = tokenVersion;
    }

    public static UsuarioPrincipal de(Usuario usuario) {
        return new UsuarioPrincipal(
                usuario.getId(),
                usuario.getCorreo(),
                usuario.getContrasenaHash(),
                usuario.getRol().getNombre(),
                usuario.isActivo(),
                usuario.getTokenVersion());
    }

    public Long getId() { return id; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public int getTokenVersion() { return tokenVersion; }

    public boolean esAdmin() { return "ADMIN".equals(rol); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() { return contrasenaHash; }

    @Override
    public String getUsername() { return correo; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return activo; }
}

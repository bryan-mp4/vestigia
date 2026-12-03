package co.edu.uts.vestigia.seguridad;

import co.edu.uts.vestigia.usuarios.modelo.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UsuarioPrincipal implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String correo;
    private final String passwordHash;
    private final String nombreRol;
    private final boolean activo;

    public UsuarioPrincipal(Usuario usuario) {
        this.nombre = usuario.getNombre();
        this.correo = usuario.getCorreo();
        this.passwordHash = usuario.getPasswordHash();
        this.nombreRol = usuario.getRol().getNombre().name();
        this.activo = usuario.isActivo();
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + nombreRol));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return correo;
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
        return activo;
    }
}

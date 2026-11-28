package com.dianova.service;

import com.dianova.domain.Rol;
import com.dianova.domain.Usuario;
import com.dianova.dto.PaginaDto;
import com.dianova.dto.UsuarioDtos;
import com.dianova.exception.RecursoNoEncontradoException;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.repository.RolRepository;
import com.dianova.repository.UsuarioRepository;
import com.dianova.security.Actual;
import com.dianova.security.UsuarioPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Gestion de usuarios. Escritura solo para ADMIN (ver SecurityConfig). */
@Service
public class UsuarioService {

    private static final Set<String> ORDEN_PERMITIDO =
            Set.of("nombreCompleto", "correo", "creadoEn", "activo");

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDtos.RolDto> roles() {
        return roles.findAll().stream().map(UsuarioDtos.RolDto::de).toList();
    }

    /**
     * Listado con filtros y paginacion en el servidor.
     * Un DOCENTE solo puede ver estudiantes: el filtro se fuerza aqui,
     * no se confia en lo que manda el cliente.
     */
    @Transactional(readOnly = true)
    public PaginaDto<UsuarioDtos.UsuarioDto> listar(String q, String rol, Boolean activo,
                                                    Pageable pageable) {
        UsuarioPrincipal actual = Actual.usuario();
        String rolFiltro = Consultas.limpiar(rol);
        if (!actual.esAdmin()) {
            rolFiltro = "ESTUDIANTE";
        }

        Pageable saneado = Consultas.sanear(pageable, ORDEN_PERMITIDO, "nombreCompleto");
        Page<Usuario> pagina = usuarios.buscar(Consultas.limpiar(q), rolFiltro, activo, saneado);
        return PaginaDto.de(pagina, UsuarioDtos.UsuarioDto::de);
    }

    @Transactional(readOnly = true)
    public UsuarioDtos.UsuarioDto obtener(Long id) {
        Usuario usuario = usuarios.findWithRolById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", id));
        UsuarioPrincipal actual = Actual.usuario();
        if (!actual.esAdmin() && !"ESTUDIANTE".equals(usuario.getRol().getNombre())) {
            throw RecursoNoEncontradoException.de("Usuario", id);
        }
        return UsuarioDtos.UsuarioDto.de(usuario);
    }

    @Transactional
    public UsuarioDtos.UsuarioDto crear(UsuarioDtos.UsuarioCrearRequest peticion) {
        String correo = peticion.correo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw new ReglaNegocioException("correo", "Ese correo ya esta registrado");
        }
        String telefono = peticion.telefono().trim();
        if (usuarios.existsByTelefono(telefono)) {
            throw new ReglaNegocioException("telefono", "Ese telefono ya esta registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(peticion.nombreCompleto().trim());
        usuario.setCorreo(correo);
        usuario.setContrasenaHash(encoder.encode(peticion.contrasena()));
        usuario.setTelefono(telefono);
        usuario.setRol(buscarRol(peticion.rol()));
        usuario.setActivo(true);
        // La cuenta la crea el ADMIN: no hace falta confirmar el correo.
        usuario.setCorreoVerificado(true);

        return UsuarioDtos.UsuarioDto.de(usuarios.save(usuario));
    }

    @Transactional
    public UsuarioDtos.UsuarioDto actualizar(Long id, UsuarioDtos.UsuarioActualizarRequest peticion) {
        Usuario usuario = usuarios.findWithRolById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", id));

        boolean eraAdmin = "ADMIN".equals(usuario.getRol().getNombre());
        boolean seraAdmin = "ADMIN".equals(peticion.rol());

        // No dejar el sistema sin ningun administrador activo.
        if (eraAdmin && (!seraAdmin || !peticion.activo())) {
            long adminsActivos = usuarios.buscar(null, "ADMIN", true, Pageable.ofSize(2))
                    .getTotalElements();
            if (adminsActivos <= 1) {
                throw new ReglaNegocioException(
                        "rol", "No puedes dejar al sistema sin un administrador activo");
            }
        }
        if (usuario.getId().equals(Actual.id()) && !peticion.activo()) {
            throw new ReglaNegocioException("activo", "No puedes desactivar tu propia cuenta");
        }

        String telefono = peticion.telefono().trim();
        if (usuarios.existsByTelefonoAndIdNot(telefono, usuario.getId())) {
            throw new ReglaNegocioException("telefono", "Ese telefono ya esta registrado");
        }
        usuario.setNombreCompleto(peticion.nombreCompleto().trim());
        usuario.setTelefono(telefono);
        usuario.setRol(buscarRol(peticion.rol()));

        boolean quedaInactivo = Boolean.FALSE.equals(peticion.activo());
        usuario.setActivo(!quedaInactivo);

        String nueva = Consultas.limpiar(peticion.contrasenaNueva());
        if (nueva != null) {
            usuario.setContrasenaHash(encoder.encode(nueva));
            usuario.revocarSesiones();
        }
        // Desactivar una cuenta tambien cierra sus sesiones abiertas.
        if (quedaInactivo) {
            usuario.revocarSesiones();
        }

        return UsuarioDtos.UsuarioDto.de(usuarios.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = usuarios.findWithRolById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", id));

        if (usuario.getId().equals(Actual.id())) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        if ("ADMIN".equals(usuario.getRol().getNombre())) {
            long adminsActivos = usuarios.buscar(null, "ADMIN", true, Pageable.ofSize(2))
                    .getTotalElements();
            if (adminsActivos <= 1) {
                throw new ReglaNegocioException(
                        "No puedes eliminar al unico administrador del sistema");
            }
        }
        // Las materias y tareas del usuario se borran en cascada (ON DELETE CASCADE).
        usuarios.delete(usuario);
    }

    private Rol buscarRol(String nombre) {
        return roles.findByNombre(nombre)
                .orElseThrow(() -> new ReglaNegocioException("rol", "El rol " + nombre + " no existe"));
    }
}

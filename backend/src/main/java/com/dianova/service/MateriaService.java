package com.dianova.service;

import com.dianova.domain.Materia;
import com.dianova.domain.Usuario;
import com.dianova.dto.MateriaDtos;
import com.dianova.dto.PaginaDto;
import com.dianova.exception.RecursoNoEncontradoException;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.repository.MateriaRepository;
import com.dianova.repository.TareaRepository;
import com.dianova.repository.UsuarioRepository;
import com.dianova.security.Actual;
import com.dianova.security.UsuarioPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Materias. Cada usuario ve y edita unicamente las suyas; el ADMIN puede
 * consultar las de cualquiera pasando ?usuarioId=
 */
@Service
public class MateriaService {

    private static final Set<String> ORDEN_PERMITIDO =
            Set.of("nombre", "profesor", "creadoEn");

    private final MateriaRepository materias;
    private final TareaRepository tareas;
    private final UsuarioRepository usuarios;

    public MateriaService(MateriaRepository materias, TareaRepository tareas,
                          UsuarioRepository usuarios) {
        this.materias = materias;
        this.tareas = tareas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public PaginaDto<MateriaDtos.MateriaDto> listar(String q, Long usuarioId, Pageable pageable) {
        Long filtroUsuario = resolverDueno(usuarioId);
        Pageable saneado = Consultas.sanear(pageable, ORDEN_PERMITIDO, "nombre");
        Page<Materia> pagina = materias.buscar(filtroUsuario, Consultas.limpiar(q), saneado);
        return PaginaDto.de(pagina, MateriaDtos.MateriaDto::de);
    }

    /** Lista completa sin paginar: alimenta el combo de materias del formulario de tareas. */
    @Transactional(readOnly = true)
    public List<MateriaDtos.MateriaDto> misMaterias() {
        return materias.findByUsuarioIdOrderByNombreAsc(Actual.id()).stream()
                .map(MateriaDtos.MateriaDto::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public MateriaDtos.MateriaDto obtener(Long id) {
        return MateriaDtos.MateriaDto.de(buscarPropia(id));
    }

    @Transactional
    public MateriaDtos.MateriaDto crear(MateriaDtos.MateriaRequest peticion) {
        Long usuarioId = Actual.id();
        String nombre = peticion.nombre().trim();
        if (materias.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre)) {
            throw new ReglaNegocioException("nombre", "Ya tienes una materia con ese nombre");
        }

        Usuario dueno = usuarios.getReferenceById(usuarioId);

        Materia materia = new Materia();
        materia.setNombre(nombre);
        materia.setProfesor(peticion.profesor().trim());
        materia.setColor(peticion.color().toUpperCase());
        materia.setUsuario(dueno);

        return MateriaDtos.MateriaDto.de(materias.save(materia));
    }

    @Transactional
    public MateriaDtos.MateriaDto actualizar(Long id, MateriaDtos.MateriaRequest peticion) {
        Materia materia = buscarPropia(id);
        String nombre = peticion.nombre().trim();
        if (materias.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(Actual.id(), nombre, id)) {
            throw new ReglaNegocioException("nombre", "Ya tienes otra materia con ese nombre");
        }

        materia.setNombre(nombre);
        materia.setProfesor(peticion.profesor().trim());
        materia.setColor(peticion.color().toUpperCase());

        return MateriaDtos.MateriaDto.de(materias.save(materia));
    }

    @Transactional
    public void eliminar(Long id) {
        Materia materia = buscarPropia(id);
        // La FK de tareas.materia_id es ON DELETE SET NULL: las tareas
        // sobreviven y quedan sin materia. Se avisa en la respuesta del front.
        materias.delete(materia);
    }

    @Transactional(readOnly = true)
    public long tareasDe(Long materiaId) {
        buscarPropia(materiaId);
        return tareas.countByMateriaId(materiaId);
    }

    /** Devuelve la materia solo si pertenece al usuario autenticado. */
    private Materia buscarPropia(Long id) {
        UsuarioPrincipal actual = Actual.usuario();
        if (actual.esAdmin()) {
            return materias.findById(id)
                    .orElseThrow(() -> RecursoNoEncontradoException.de("Materia", id));
        }
        return materias.findByIdAndUsuarioId(id, actual.getId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Materia", id));
    }

    /** Un usuario normal solo puede filtrar por si mismo. */
    private Long resolverDueno(Long usuarioIdSolicitado) {
        UsuarioPrincipal actual = Actual.usuario();
        if (!actual.esAdmin()) {
            return actual.getId();
        }
        return usuarioIdSolicitado;
    }
}

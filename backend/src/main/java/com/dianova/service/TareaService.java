package com.dianova.service;

import com.dianova.domain.Etiqueta;
import com.dianova.domain.Materia;
import com.dianova.domain.Prioridad;
import com.dianova.domain.Tarea;
import com.dianova.domain.Usuario;
import com.dianova.dto.PaginaDto;
import com.dianova.dto.TareaDtos;
import com.dianova.exception.RecursoNoEncontradoException;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.repository.EtiquetaRepository;
import com.dianova.repository.MateriaRepository;
import com.dianova.repository.TareaRepository;
import com.dianova.repository.UsuarioRepository;
import com.dianova.security.Actual;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Tareas: CRUD, filtros y paginacion en el servidor, y datos del calendario. */
@Service
public class TareaService {

    private static final Set<String> ORDEN_PERMITIDO =
            Set.of("fechaEntrega", "titulo", "prioridad", "creadoEn", "completada");

    private static final int MAX_DIAS_CALENDARIO = 62;

    private final TareaRepository tareas;
    private final MateriaRepository materias;
    private final EtiquetaRepository etiquetas;
    private final UsuarioRepository usuarios;

    public TareaService(TareaRepository tareas, MateriaRepository materias,
                        EtiquetaRepository etiquetas, UsuarioRepository usuarios) {
        this.tareas = tareas;
        this.materias = materias;
        this.etiquetas = etiquetas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<TareaDtos.EtiquetaDto> catalogoEtiquetas() {
        return etiquetas.findAllByOrderByNombreAsc().stream()
                .map(TareaDtos.EtiquetaDto::de)
                .toList();
    }

    /**
     * Listado real del lado del servidor: los filtros van a la consulta y
     * la pagina se arma con LIMIT/OFFSET. El cliente nunca recibe todo.
     *
     * @param estado "PENDIENTE", "COMPLETADA" o null para todas.
     */
    @Transactional(readOnly = true)
    public PaginaDto<TareaDtos.TareaDto> listar(String q,
                                                Long materiaId,
                                                String estado,
                                                String prioridad,
                                                LocalDate desde,
                                                LocalDate hasta,
                                                Pageable pageable) {
        Pageable saneado = Consultas.sanear(pageable, ORDEN_PERMITIDO, "fechaEntrega");

        Page<Tarea> pagina = tareas.buscar(
                Actual.id(),
                Consultas.limpiar(q),
                materiaId,
                aCompletada(estado),
                aPrioridad(prioridad),
                desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.atTime(LocalTime.MAX),
                saneado);

        return PaginaDto.de(pagina, TareaDtos.TareaDto::de);
    }

    @Transactional(readOnly = true)
    public TareaDtos.TareaDto obtener(Long id) {
        return TareaDtos.TareaDto.de(buscarPropia(id));
    }

    @Transactional
    public TareaDtos.TareaDto crear(TareaDtos.TareaRequest peticion) {
        Usuario dueno = usuarios.getReferenceById(Actual.id());

        Tarea tarea = new Tarea();
        tarea.setUsuario(dueno);
        aplicar(tarea, peticion);

        return TareaDtos.TareaDto.de(tareas.save(tarea));
    }

    @Transactional
    public TareaDtos.TareaDto actualizar(Long id, TareaDtos.TareaRequest peticion) {
        Tarea tarea = buscarPropia(id);
        aplicar(tarea, peticion);
        return TareaDtos.TareaDto.de(tareas.save(tarea));
    }

    /** Marcar o desmarcar una tarea sin mandar el objeto completo. */
    @Transactional
    public TareaDtos.TareaDto cambiarCompletada(Long id, boolean completada) {
        Tarea tarea = buscarPropia(id);
        tarea.setCompletada(completada);
        return TareaDtos.TareaDto.de(tareas.save(tarea));
    }

    @Transactional
    public void eliminar(Long id) {
        Tarea tarea = buscarPropia(id);
        // Los vinculos de tarea_etiquetas se borran en cascada.
        tareas.delete(tarea);
    }

    /**
     * Calendario: agrupa por dia las tareas cuya fecha de entrega cae en el
     * rango. No hay tabla de calendario; se lee de tareas.fecha_entrega.
     */
    @Transactional(readOnly = true)
    public List<TareaDtos.DiaCalendarioDto> calendario(LocalDate desde, LocalDate hasta) {
        LocalDate inicio = desde != null ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate fin = hasta != null ? hasta : inicio.plusMonths(1).minusDays(1);

        if (fin.isBefore(inicio)) {
            throw new ReglaNegocioException("hasta", "La fecha final no puede ser anterior a la inicial");
        }
        if (inicio.plusDays(MAX_DIAS_CALENDARIO).isBefore(fin)) {
            throw new ReglaNegocioException("hasta",
                    "El rango del calendario no puede pasar de " + MAX_DIAS_CALENDARIO + " dias");
        }

        List<Tarea> encontradas = tareas.enRango(
                Actual.id(), inicio.atStartOfDay(), fin.atTime(LocalTime.MAX));

        Map<LocalDate, List<TareaDtos.TareaDto>> porDia = new TreeMap<>();
        for (Tarea tarea : encontradas) {
            porDia.computeIfAbsent(tarea.getFechaEntrega().toLocalDate(), dia -> new ArrayList<>())
                    .add(TareaDtos.TareaDto.de(tarea));
        }

        List<TareaDtos.DiaCalendarioDto> dias = new ArrayList<>();
        porDia.forEach((dia, lista) -> dias.add(
                new TareaDtos.DiaCalendarioDto(dia, lista.size(), lista)));
        return dias;
    }

    // ---------------- apoyo ----------------

    private void aplicar(Tarea tarea, TareaDtos.TareaRequest peticion) {
        tarea.setTitulo(peticion.titulo().trim());
        tarea.setDescripcion(Consultas.limpiar(peticion.descripcion()));
        tarea.setFechaEntrega(peticion.fechaEntrega());
        tarea.setPrioridad(Prioridad.valueOf(peticion.prioridad()));
        tarea.setMateria(resolverMateria(peticion.materiaId()));
        tarea.setEtiquetas(resolverEtiquetas(peticion.etiquetaIds()));
    }

    private Materia resolverMateria(Long materiaId) {
        if (materiaId == null) {
            return null;
        }
        // Solo se acepta una materia propia: asi un usuario no puede colgar
        // su tarea de la materia de otra persona.
        return materias.findByIdAndUsuarioId(materiaId, Actual.id())
                .orElseThrow(() -> new ReglaNegocioException(
                        "materiaId", "La materia no existe o no es tuya"));
    }

    private Set<Etiqueta> resolverEtiquetas(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<Etiqueta> encontradas = etiquetas.findAllById(ids);
        if (encontradas.size() != ids.size()) {
            throw new ReglaNegocioException("etiquetaIds", "Alguna etiqueta no existe en el catalogo");
        }
        return new LinkedHashSet<>(encontradas);
    }

    private Tarea buscarPropia(Long id) {
        return tareas.findByIdAndUsuarioId(id, Actual.id())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Tarea", id));
    }

    private static Boolean aCompletada(String estado) {
        String limpio = Consultas.limpiar(estado);
        if (limpio == null) {
            return null;
        }
        return switch (limpio.toUpperCase()) {
            case "COMPLETADA", "COMPLETADAS", "TRUE" -> Boolean.TRUE;
            case "PENDIENTE", "PENDIENTES", "FALSE" -> Boolean.FALSE;
            case "TODAS" -> null;
            default -> throw new ReglaNegocioException(
                    "estado", "El estado debe ser PENDIENTE, COMPLETADA o TODAS");
        };
    }

    private static Prioridad aPrioridad(String prioridad) {
        String limpio = Consultas.limpiar(prioridad);
        if (limpio == null) {
            return null;
        }
        try {
            return Prioridad.valueOf(limpio.toUpperCase());
        } catch (IllegalArgumentException invalida) {
            throw new ReglaNegocioException("prioridad", "La prioridad debe ser BAJA, MEDIA o ALTA");
        }
    }
}

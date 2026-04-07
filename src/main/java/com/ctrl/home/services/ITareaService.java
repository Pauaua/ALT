package com.ctrl.home.services;

import com.ctrl.home.models.Tarea;
import java.util.List;
import java.util.Optional;

public interface ITareaService {
    Tarea guardar(Tarea tarea);
    List<Tarea> listar();
    Optional<Tarea> buscarPorId(Long id);
    void eliminar(Long id);
    List<Tarea> listarPorProyecto(Long proyectoId);
    List<Tarea> listarPorPersonaACargo(Long usuarioId);
}

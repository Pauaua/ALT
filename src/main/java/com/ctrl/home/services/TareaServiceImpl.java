package com.ctrl.home.services;

import com.ctrl.home.models.Tarea;
import com.ctrl.home.repositories.TareaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TareaServiceImpl implements ITareaService {

    @Autowired
    private TareaRepository tareaRepository;

    @Override
    @Transactional
    public Tarea guardar(Tarea tarea) {
        return tareaRepository.save(tarea);
    }

    @Override
    public List<Tarea> listar() {
        return tareaRepository.findAll();
    }

    @Override
    public Optional<Tarea> buscarPorId(Long id) {
        return tareaRepository.findById(id);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        tareaRepository.deleteById(id);
    }

    @Override
    public List<Tarea> listarPorProyecto(Long proyectoId) {
        return tareaRepository.findByProyectoId(proyectoId);
    }

    @Override
    public List<Tarea> listarPorPersonaACargo(Long usuarioId) {
        return tareaRepository.findByPersonaACargoId(usuarioId);
    }
}

package com.ctrl.home.services;

import com.ctrl.home.models.Cargo;
import java.util.List;
import java.util.Optional;

public interface ICargoService {
    Cargo guardar(Cargo cargo);
    List<Cargo> listar();
    Optional<Cargo> buscarPorId(Long id);
    void eliminar(Long id);
    boolean existsByNombre(String nombre);
}

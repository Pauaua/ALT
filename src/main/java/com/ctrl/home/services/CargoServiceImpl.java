package com.ctrl.home.services;

import com.ctrl.home.models.Cargo;
import com.ctrl.home.repositories.CargoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CargoServiceImpl implements ICargoService {

    @Autowired
    private CargoRepository cargoRepository;

    @Override
    @Transactional
    public Cargo guardar(Cargo cargo) {
        return cargoRepository.save(cargo);
    }

    @Override
    public List<Cargo> listar() {
        return cargoRepository.findAll();
    }

    @Override
    public Optional<Cargo> buscarPorId(Long id) {
        return cargoRepository.findById(id);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        cargoRepository.deleteById(id);
    }

    @Override
    public boolean existsByNombre(String nombre) {
        return cargoRepository.existsByNombre(nombre);
    }
}

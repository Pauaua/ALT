package com.ctrl.home.services;

import com.ctrl.home.models.Usuario;
import java.util.List;
import java.util.Optional;

public interface IUsuarioService {
    Usuario guardar(Usuario usuario);
    List<Usuario> listar();
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorEmail(String email);
    Optional<Usuario> buscarPorUsername(String username);
    void eliminar(Long id);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    String encriptarPassword(String rawPassword);
}

package com.ctrl.home.controllers;

import com.ctrl.home.models.Cargo;
import com.ctrl.home.models.Proyectos;
import com.ctrl.home.models.Usuario;
import com.ctrl.home.services.ICargoService;
import com.ctrl.home.services.IProyectoService;
import com.ctrl.home.services.IUsuarioService;
import com.ctrl.home.services.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private ICargoService cargoService;

    @Autowired
    private IProyectoService proyectoService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("cargos", cargoService.listar());
        model.addAttribute("proyectos", proyectoService.listar());
        return "crear-usuario";
    }

    @PostMapping("/crear")
    public String crearUsuario(
            @Validated(Usuario.CreateValidation.class) @ModelAttribute("usuario") Usuario usuario,
            BindingResult bindingResult,
            @RequestParam(value = "cargoId", required = false) Long cargoId,
            @RequestParam(value = "proyectoId", required = false) Long proyectoId,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("cargos", cargoService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "crear-usuario";
        }

        if (usuarioService.existsByEmail(usuario.getEmail())) {
            model.addAttribute("errorEmail", "El email ya está registrado");
            model.addAttribute("cargos", cargoService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "crear-usuario";
        }

        if (usuarioService.existsByUsername(usuario.getUsername())) {
            model.addAttribute("errorUsername", "El username ya está en uso");
            model.addAttribute("cargos", cargoService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "crear-usuario";
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol(usuario.getRol().toUpperCase());

        if (cargoId != null) {
            cargoService.buscarPorId(cargoId).ifPresent(usuario::setCargo);
        }
        if (proyectoId != null) {
            proyectoService.buscarPorId(proyectoId).ifPresent(usuario::setProyecto);
        }
        if (foto != null && !foto.isEmpty()) {
            try {
                usuario.setFotoPerfil(fileStorageService.guardarFoto(foto));
            } catch (Exception ignored) {}
        }

        usuarioService.guardar(usuario);
        redirectAttributes.addFlashAttribute("success", "Usuario creado exitosamente");
        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        model.addAttribute("cargos", cargoService.listar());
        model.addAttribute("proyectos", proyectoService.listar());
        return "editar-usuario";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarUsuario(
            @PathVariable Long id,
            @ModelAttribute("usuario") Usuario usuarioForm,
            BindingResult bindingResult,
            @RequestParam(value = "cargoId", required = false) Long cargoId,
            @RequestParam(value = "proyectoId", required = false) Long proyectoId,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            Model model,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar campos (email y username son inmutables aquí)
        usuario.setNombre(usuarioForm.getNombre());
        usuario.setApellido(usuarioForm.getApellido());
        usuario.setTelefono(usuarioForm.getTelefono());
        usuario.setEstado(usuarioForm.getEstado());
        if (usuarioForm.getRol() != null) {
            usuario.setRol(usuarioForm.getRol().toUpperCase());
        }

        if (cargoId != null) {
            cargoService.buscarPorId(cargoId).ifPresent(usuario::setCargo);
        } else {
            usuario.setCargo(null);
        }
        if (proyectoId != null) {
            proyectoService.buscarPorId(proyectoId).ifPresent(usuario::setProyecto);
        } else {
            usuario.setProyecto(null);
        }

        if (usuarioForm.getPassword() != null && !usuarioForm.getPassword().trim().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(usuarioForm.getPassword()));
        }

        if (foto != null && !foto.isEmpty()) {
            try {
                if (usuario.getFotoPerfil() != null) {
                    fileStorageService.eliminarFoto(usuario.getFotoPerfil());
                }
                usuario.setFotoPerfil(fileStorageService.guardarFoto(foto));
            } catch (Exception ignored) {}
        }

        usuarioService.guardar(usuario);
        redirectAttributes.addFlashAttribute("success", "Usuario actualizado exitosamente");
        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.buscarPorId(id).ifPresent(u -> {
            if (u.getFotoPerfil() != null) fileStorageService.eliminarFoto(u.getFotoPerfil());
        });
        usuarioService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Usuario eliminado exitosamente");
        return "redirect:/usuarios";
    }

    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        return "detalle-usuario";
    }
}

package com.ctrl.home.controllers;

import com.ctrl.home.models.Cargo;
import com.ctrl.home.models.Proyectos;
import com.ctrl.home.models.Usuario;
import com.ctrl.home.repositories.ProyectoRepository;
import com.ctrl.home.repositories.TareaRepository;
import com.ctrl.home.repositories.UsuarioRepository;
import com.ctrl.home.services.ICargoService;
import com.ctrl.home.services.IProyectoService;
import com.ctrl.home.services.IUsuarioService;
import com.ctrl.home.services.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AppController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private TareaRepository tareaRepository;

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

    @GetMapping("/")
    public String mostrarIndex() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String mostrarDashboard(Model model) {
        model.addAttribute("totalUsuarios", usuarioRepository.count());
        model.addAttribute("usuariosActivos", usuarioRepository.countByEstado("ACTIVO"));
        model.addAttribute("totalProyectos", proyectoRepository.count());
        model.addAttribute("totalTareas", tareaRepository.count());
        model.addAttribute("totalCargos", cargoService.listar().size());
        model.addAttribute("proyectosEnDesarrollo",
                proyectoRepository.countByEstado(Proyectos.Estado.EN_DESARROLLO));
        return "dashboard";
    }

    @GetMapping("/acceso-denegado")
    public String mostrarAccesoDenegado() {
        return "acceso-denegado";
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    // ─── REGISTRO PÚBLICO ────────────────────────────────────────────────────

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("cargos", cargoService.listar());
        model.addAttribute("proyectos", proyectoService.listar());
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(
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
            return "registro";
        }

        if (usuarioService.existsByEmail(usuario.getEmail())) {
            model.addAttribute("errorEmail", "El email ya está registrado");
            model.addAttribute("cargos", cargoService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "registro";
        }

        if (usuarioService.existsByUsername(usuario.getUsername())) {
            model.addAttribute("errorUsername", "El username ya está en uso");
            model.addAttribute("cargos", cargoService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "registro";
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol("MEMBER");
        usuario.setEstado("ACTIVO");

        if (cargoId != null) {
            cargoService.buscarPorId(cargoId).ifPresent(usuario::setCargo);
        }
        if (proyectoId != null) {
            proyectoService.buscarPorId(proyectoId).ifPresent(usuario::setProyecto);
        }
        if (foto != null && !foto.isEmpty()) {
            try {
                String rutaFoto = fileStorageService.guardarFoto(foto);
                usuario.setFotoPerfil(rutaFoto);
            } catch (Exception ignored) {}
        }

        usuarioService.guardar(usuario);
        redirectAttributes.addFlashAttribute("success", "Cuenta creada exitosamente. Inicia sesión.");
        return "redirect:/login";
    }

    // ─── PERFIL PROPIO ───────────────────────────────────────────────────────

    @GetMapping("/perfil")
    public String verPerfil(Authentication auth, Model model) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        model.addAttribute("cargos", cargoService.listar());
        model.addAttribute("proyectos", proyectoService.listar());
        return "perfil";
    }

    @PostMapping("/perfil/actualizar")
    public String actualizarPerfil(
            Authentication auth,
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("telefono") String telefono,
            @RequestParam(value = "cargoId", required = false) Long cargoId,
            @RequestParam(value = "proyectoId", required = false) Long proyectoId,
            @RequestParam(value = "nuevaPassword", required = false) String nuevaPassword,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar campos permitidos (NO email, NO username)
        usuario.setNombre(nombre != null ? nombre.trim() : usuario.getNombre());
        usuario.setApellido(apellido != null ? apellido.trim() : usuario.getApellido());
        usuario.setTelefono(telefono);

        if (cargoId != null) {
            cargoService.buscarPorId(cargoId).ifPresent(usuario::setCargo);
        }
        if (proyectoId != null) {
            proyectoService.buscarPorId(proyectoId).ifPresent(usuario::setProyecto);
        }

        if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {
            if (nuevaPassword.length() >= 6) {
                usuario.setPassword(passwordEncoder.encode(nuevaPassword));
            }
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
        redirectAttributes.addFlashAttribute("success", "Perfil actualizado correctamente");
        return "redirect:/perfil";
    }
}

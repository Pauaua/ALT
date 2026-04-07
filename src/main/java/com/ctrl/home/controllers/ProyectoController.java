package com.ctrl.home.controllers;

import com.ctrl.home.models.Proyectos;
import com.ctrl.home.models.Usuario;
import com.ctrl.home.services.IProyectoService;
import com.ctrl.home.services.IUsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/proyectos")
public class ProyectoController {

    @Autowired
    private IProyectoService proyectoService;

    @Autowired
    private IUsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("proyectos", proyectoService.listar());
        return "proyectos-home";
    }

    @GetMapping("/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String nuevo(Model model) {
        model.addAttribute("proyecto", new Proyectos());
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("estados", Proyectos.Estado.values());
        return "crear-proyecto";
    }

    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(
            @Valid @ModelAttribute("proyecto") Proyectos proyecto,
            BindingResult bindingResult,
            @RequestParam(value = "personaACargoId", required = false) Long personaACargoId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listar());
            model.addAttribute("estados", Proyectos.Estado.values());
            return "crear-proyecto";
        }

        if (personaACargoId != null) {
            usuarioService.buscarPorId(personaACargoId).ifPresent(proyecto::setPersonaACargo);
        }

        proyectoService.guardar(proyecto);
        redirectAttributes.addFlashAttribute("success", "Proyecto creado exitosamente");
        return "redirect:/proyectos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEMBER')")
    public String editar(@PathVariable Long id, Model model) {
        Proyectos proyecto = proyectoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        model.addAttribute("proyecto", proyecto);
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("estados", Proyectos.Estado.values());
        return "editar-proyecto";
    }

    @PostMapping("/actualizar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEMBER')")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("proyecto") Proyectos proyectoForm,
            BindingResult bindingResult,
            @RequestParam(value = "personaACargoId", required = false) Long personaACargoId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listar());
            model.addAttribute("estados", Proyectos.Estado.values());
            return "editar-proyecto";
        }

        Proyectos proyecto = proyectoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        proyecto.setNombre(proyectoForm.getNombre());
        proyecto.setDescripcion(proyectoForm.getDescripcion());
        proyecto.setUbicacion(proyectoForm.getUbicacion());
        proyecto.setFechaInicio(proyectoForm.getFechaInicio());
        proyecto.setFechaFin(proyectoForm.getFechaFin());
        proyecto.setEstado(proyectoForm.getEstado());

        if (personaACargoId != null) {
            usuarioService.buscarPorId(personaACargoId).ifPresent(proyecto::setPersonaACargo);
        } else {
            proyecto.setPersonaACargo(null);
        }

        proyectoService.guardar(proyecto);
        redirectAttributes.addFlashAttribute("success", "Proyecto actualizado exitosamente");
        return "redirect:/proyectos";
    }

    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        proyectoService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Proyecto eliminado exitosamente");
        return "redirect:/proyectos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Proyectos proyecto = proyectoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        model.addAttribute("proyecto", proyecto);
        return "detalle-proyecto";
    }
}

package com.ctrl.home.controllers;

import com.ctrl.home.models.Tarea;
import com.ctrl.home.services.IProyectoService;
import com.ctrl.home.services.ITareaService;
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
@RequestMapping("/tareas")
public class TareaController {

    @Autowired
    private ITareaService tareaService;

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IProyectoService proyectoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tareas", tareaService.listar());
        return "tareas";
    }

    @GetMapping("/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String nuevo(Model model) {
        model.addAttribute("tarea", new Tarea());
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("proyectos", proyectoService.listar());
        return "crear-tarea";
    }

    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(
            @Valid @ModelAttribute("tarea") Tarea tarea,
            BindingResult bindingResult,
            @RequestParam(value = "personaACargoId", required = false) Long personaACargoId,
            @RequestParam("proyectoId") Long proyectoId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "crear-tarea";
        }

        if (personaACargoId != null) {
            usuarioService.buscarPorId(personaACargoId).ifPresent(tarea::setPersonaACargo);
        }
        proyectoService.buscarPorId(proyectoId).ifPresent(tarea::setProyecto);

        tareaService.guardar(tarea);
        redirectAttributes.addFlashAttribute("success", "Tarea creada exitosamente");
        return "redirect:/tareas";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEMBER')")
    public String editar(@PathVariable Long id, Model model) {
        Tarea tarea = tareaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
        model.addAttribute("tarea", tarea);
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("proyectos", proyectoService.listar());
        return "editar-tarea";
    }

    @PostMapping("/actualizar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEMBER')")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("tarea") Tarea tareaForm,
            BindingResult bindingResult,
            @RequestParam(value = "personaACargoId", required = false) Long personaACargoId,
            @RequestParam("proyectoId") Long proyectoId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listar());
            model.addAttribute("proyectos", proyectoService.listar());
            return "editar-tarea";
        }

        Tarea tarea = tareaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

        tarea.setNombre(tareaForm.getNombre());
        tarea.setActividadesARealizar(tareaForm.getActividadesARealizar());

        if (personaACargoId != null) {
            usuarioService.buscarPorId(personaACargoId).ifPresent(tarea::setPersonaACargo);
        } else {
            tarea.setPersonaACargo(null);
        }
        proyectoService.buscarPorId(proyectoId).ifPresent(tarea::setProyecto);

        tareaService.guardar(tarea);
        redirectAttributes.addFlashAttribute("success", "Tarea actualizada exitosamente");
        return "redirect:/tareas";
    }

    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tareaService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Tarea eliminada exitosamente");
        return "redirect:/tareas";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Tarea tarea = tareaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
        model.addAttribute("tarea", tarea);
        return "detalle-tarea";
    }
}

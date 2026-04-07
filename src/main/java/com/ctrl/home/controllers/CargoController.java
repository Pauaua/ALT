package com.ctrl.home.controllers;

import com.ctrl.home.models.Cargo;
import com.ctrl.home.services.ICargoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cargos")
public class CargoController {

    @Autowired
    private ICargoService cargoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cargos", cargoService.listar());
        return "cargos";
    }

    @GetMapping("/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String nuevo(Model model) {
        model.addAttribute("cargo", new Cargo());
        return "crear-cargo";
    }

    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(
            @Valid @ModelAttribute("cargo") Cargo cargo,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "crear-cargo";
        }

        if (cargoService.existsByNombre(cargo.getNombre())) {
            model.addAttribute("errorNombre", "Ya existe un cargo con ese nombre");
            return "crear-cargo";
        }

        cargoService.guardar(cargo);
        redirectAttributes.addFlashAttribute("success", "Cargo creado exitosamente");
        return "redirect:/cargos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEMBER')")
    public String editar(@PathVariable Long id, Model model) {
        Cargo cargo = cargoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cargo no encontrado"));
        model.addAttribute("cargo", cargo);
        return "editar-cargo";
    }

    @PostMapping("/actualizar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEMBER')")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("cargo") Cargo cargoForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "editar-cargo";
        }

        Cargo cargo = cargoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cargo no encontrado"));

        // Verificar nombre único solo si cambió
        if (!cargo.getNombre().equals(cargoForm.getNombre()) &&
                cargoService.existsByNombre(cargoForm.getNombre())) {
            model.addAttribute("errorNombre", "Ya existe un cargo con ese nombre");
            return "editar-cargo";
        }

        cargo.setNombre(cargoForm.getNombre());
        cargo.setDescripcion(cargoForm.getDescripcion());
        cargo.setTareasPrincipales(cargoForm.getTareasPrincipales());
        cargo.setTareasSecundarias(cargoForm.getTareasSecundarias());
        cargo.setOtros(cargoForm.getOtros());

        cargoService.guardar(cargo);
        redirectAttributes.addFlashAttribute("success", "Cargo actualizado exitosamente");
        return "redirect:/cargos";
    }

    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        cargoService.eliminar(id);
        redirectAttributes.addFlashAttribute("success", "Cargo eliminado exitosamente");
        return "redirect:/cargos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Cargo cargo = cargoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cargo no encontrado"));
        model.addAttribute("cargo", cargo);
        return "detalle-cargo";
    }
}

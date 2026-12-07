package com.wisp.app.controllers;

import com.wisp.app.dto.InstalacionDto;
import com.wisp.app.entity.Instalacion;
import com.wisp.app.entity.Cliente;
import com.wisp.app.repository.InstalacionRepository;
import com.wisp.app.servicios.ClienteService;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/instalaciones")
public class InstalacionController {

    private final InstalacionRepository instalacionRepo;
    private final ClienteService clienteService;

    public InstalacionController(InstalacionRepository instalacionRepo, ClienteService clienteService) {
        this.instalacionRepo = instalacionRepo;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(Model model, @RequestParam( required = false) String estado) {
        if (estado != null) {
            model.addAttribute("instalaciones", instalacionRepo.findByEstado(estado));
        } else {
            model.addAttribute("instalaciones", instalacionRepo.findAll());
        }
        model.addAttribute("estadoSeleccionado", estado);

        return "instalaciones";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {

        model.addAttribute("instalacion", new InstalacionDto());

        model.addAttribute(
                "clientes",
                clienteService.buscarPorEstado("Nuevo"));

        return "instalaciones-form";

    }

    @PostMapping("/guardar")
    @Transactional
    public String guardar(@ModelAttribute InstalacionDto dto, RedirectAttributes redirectAttributes) {

        Instalacion i;

        // Nueva instalación
        if (dto.getId() == null) {

            Cliente cliente = dto.getClienteId() == null ? null
                    : clienteService.obtenerClientePorId(dto.getClienteId());
            if (cliente == null || !"Nuevo".equals(cliente.getEstado())) {
                redirectAttributes.addFlashAttribute("error", "Seleccione un cliente nuevo válido.");
                return "redirect:/instalaciones";
            }
            if (instalacionRepo.existsByPreClienteIdAndEstado(cliente.getId(), "Pendiente")) {
                redirectAttributes.addFlashAttribute("error", "El cliente ya tiene una instalación pendiente.");
                return "redirect:/instalaciones";
            }
            i = toEntity(dto, cliente);

            // Siempre inicia como pendiente
            i.setEstado("Pendiente");

            // Fecha de creación de la orden
            i.setFechaRegistro(LocalDateTime.now());
            i.setFechaAtencion(null);

        } else {

            // Editar instalación existente
            i = instalacionRepo.findById(dto.getId())
                    .orElseThrow();

            // Validación: solo se puede editar si está pendiente
            if (!"Pendiente".equals(i.getEstado())) {

                return "redirect:/instalaciones";
            }

            // Estados permitidos al editar
            if (!"Pendiente".equals(dto.getEstado())
                    && !"Atendido".equals(dto.getEstado())
                    && !"Anulado".equals(dto.getEstado())) {

                return "redirect:/instalaciones";
            }

            Cliente cliente = i.getPreCliente();
            if ("Atendido".equals(dto.getEstado()) && cliente != null
                    && !"Nuevo".equals(cliente.getEstado()) && !"Pendiente".equals(cliente.getEstado())
                    && !"Activo".equals(cliente.getEstado())) {
                redirectAttributes.addFlashAttribute("error", "El cliente no se puede activar mediante esta instalación.");
                return "redirect:/instalaciones";
            }

            i.setEstado(dto.getEstado());
            i.setObservacion(dto.getObservacion());
            i.setCobrarInstalacion(dto.getCobrarInstalacion());
            i.setMontoInstalacion(dto.getMontoInstalacion());
            i.setMetodoPago(dto.getMetodoPago());

            // Registrar fecha de atención solo la primera vez
            if ("Atendido".equals(dto.getEstado())
                    && i.getFechaAtencion() == null) {

                i.setFechaAtencion(LocalDateTime.now());

            }

        }

        instalacionRepo.save(i);

        // Si la instalación fue atendida, activar el cliente cambianndo el estado
        if ("Atendido".equals(i.getEstado())
                && i.getPreCliente() != null) {

            Cliente cliente = i.getPreCliente();

            if (!"Activo".equals(cliente.getEstado())) {

                clienteService.activarPorInstalacion(cliente.getId());

            }
        }

        return "redirect:/instalaciones";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Instalacion i = instalacionRepo.findById(id).orElseThrow();
        model.addAttribute("instalacion", toDto(i));
        model.addAttribute("clientes", clienteService.listarClientes());

        // validacion para que solo se pueda editar instalaciones con estado pendiente
        if (!"Pendiente".equals(i.getEstado())) {

            return "redirect:/instalaciones";

        }
        return "instalaciones-form";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {

        Instalacion instalacion = instalacionRepo.findById(id)
                .orElseThrow();

        model.addAttribute("instalacion", instalacion);

        return "instalaciones-info";
    }

    private Instalacion toEntity(InstalacionDto dto, Cliente cliente) {
        if (dto == null)
            return null;

        Instalacion i = new Instalacion();

        i.setId(dto.getId());
        i.setTipo(dto.getTipo());
        i.setEstado(dto.getEstado());
        i.setCobrarInstalacion(dto.getCobrarInstalacion());
        i.setMontoInstalacion(dto.getMontoInstalacion());
        i.setMetodoPago(dto.getMetodoPago());
        i.setObservacion(dto.getObservacion());

        i.setFechaRegistro(dto.getFechaRegistro());
        i.setFechaAtencion(dto.getFechaAtencion());

        i.setPreCliente(cliente);
        // La dirección siempre se toma del cliente.
        i.setDireccion(cliente.getDireccion());

        return i;
    }

    private InstalacionDto toDto(Instalacion i) {

        InstalacionDto dto = new InstalacionDto();
        // validacion para evitar error de nullpointerexception al obtener el nombre del
        // cliente
        if (i.getPreCliente() != null) {
            dto.setClienteId(i.getPreCliente().getId());
            dto.setNombreCliente(i.getPreCliente().getNombre());
        }
        dto.setId(i.getId());
        dto.setTipo(i.getTipo());
        dto.setDireccion(i.getDireccion());
        dto.setEstado(i.getEstado());
        dto.setCobrarInstalacion(i.getCobrarInstalacion());
        dto.setMontoInstalacion(i.getMontoInstalacion());
        dto.setMetodoPago(i.getMetodoPago());
        dto.setObservacion(i.getObservacion());

        dto.setFechaRegistro(i.getFechaRegistro());
        dto.setFechaAtencion(i.getFechaAtencion());

        return dto;
    }
}

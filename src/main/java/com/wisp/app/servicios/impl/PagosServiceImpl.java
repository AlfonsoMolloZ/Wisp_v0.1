package com.wisp.app.servicios.impl;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wisp.app.entity.Cliente;
import com.wisp.app.entity.Pagos;
import com.wisp.app.repository.ClienteRepository;
import com.wisp.app.repository.PagosRepository;
import com.wisp.app.servicios.PagosService;

@Service
public class PagosServiceImpl implements PagosService {

    private static final Logger log = LoggerFactory.getLogger(PagosServiceImpl.class);

    private final ClienteRepository clienteRepository;
    private final PagosRepository pagosRepository;

    public PagosServiceImpl(
            ClienteRepository clienteRepository,
            PagosRepository pagosRepository) {

        this.clienteRepository = clienteRepository;
        this.pagosRepository = pagosRepository;
    }

    @Override
    @Transactional
    public void generarPagosMensuales() {
        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();
        int anioActual = hoy.getYear();

        List<Cliente> clientes = clienteRepository.findAll();

        for (Cliente cliente : clientes) {

            if (!"Activo".equals(cliente.getEstado())) {
                continue;
            }

            if (cliente.getPlan() == null || cliente.getPlan().getPrecio() == null) {
                log.warn("Cliente {} sin plan o precio: no se genero el pago mensual.", cliente.getId());
                continue;
            }

            boolean existe = pagosRepository.existsByClienteIdAndMesAndAnio(
                    cliente.getId(),
                    mesActual,
                    anioActual);

            if (existe) {
                continue;
            }

            Pagos pago = new Pagos();

            pago.setCliente(cliente);
            pago.setMonto(cliente.getPlan().getPrecio());

            pago.setMes(mesActual);
            pago.setAnio(anioActual);

            pago.setFechaEmision(hoy);
            pago.setFechaVencimiento(hoy.withDayOfMonth(1).plusMonths(1));

            pago.setEstado("Pendiente");

            pagosRepository.save(pago);
        }
    }

    @Override
    public List<Pagos> listarTodos() {
        return pagosRepository.findAll();
    }

    @Override
    public Pagos buscarPorId(Long id) {
        return pagosRepository.findById(id).orElseThrow();
    }

    @Override
    public List<Pagos> buscarPorCliente(Long clienteId) {
        return pagosRepository.findByClienteId(clienteId);
    }

    @Override
    @Transactional
    public Pagos guardar(Pagos pago) {
        if (pago.getId() == null) {
            throw new IllegalArgumentException("El pago no existe.");
        }

        Pagos original = pagosRepository.findById(pago.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado."));

        String estadoAnterior = original.getEstado();
        String estadoNuevo = pago.getEstado();

        // Un pago anulado es definitivo; no puede reabrirse.
        boolean permitida = estadoAnterior != null && switch (estadoAnterior) {
            case "Pendiente", "Vencido" -> estadoAnterior.equals(estadoNuevo) || "Pagado".equals(estadoNuevo);
            case "Pagado" -> "Pagado".equals(estadoNuevo) || "Anulado".equals(estadoNuevo);
            case "Anulado" -> false;
            default -> false;
        };
        if (!permitida) {
            throw new IllegalArgumentException("Transición de estado de pago no permitida.");
        }

        if (pago.getMonto() == null || !Double.isFinite(pago.getMonto()) || pago.getMonto() < 0) {
            throw new IllegalArgumentException("El monto debe ser un valor válido no negativo.");
        }

        original.setMonto(pago.getMonto());
        // La emisión y el vencimiento pertenecen al periodo original.
        original.setFechaPago(pago.getFechaPago());
        original.setEstado(pago.getEstado());
        original.setMetodoPago(pago.getMetodoPago());
        original.setObservacion(pago.getObservacion());

        return pagosRepository.save(original);
    }

    // metodo para actualizar el estado de los pagos vencidos cada vez q sea habra
    // el modulo de pagos
    @Override
    public void actualizarPagosVencidos() {

        List<Pagos> pagos = pagosRepository.findAll();

        for (Pagos pago : pagos) {

            if ("Pendiente".equals(pago.getEstado())
                    && pago.getFechaVencimiento() != null
                    && LocalDate.now().isAfter(pago.getFechaVencimiento())) {

                pago.setEstado("Vencido");
                pagosRepository.save(pago);
            }
        }

    }
}

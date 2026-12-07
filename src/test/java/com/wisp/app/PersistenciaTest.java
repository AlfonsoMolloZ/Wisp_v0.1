package com.wisp.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.wisp.app.entity.Cliente;
import com.wisp.app.entity.Pagos;
import com.wisp.app.repository.PagosRepository;
import org.springframework.dao.DataIntegrityViolationException;
import com.wisp.app.entity.Planes;
import com.wisp.app.entity.RedWan;
import com.wisp.app.repository.ClienteRepository;
import com.wisp.app.repository.PlanesRepository;
import com.wisp.app.repository.RedWanRepository;

@SpringBootTest
@Transactional
class PersistenciaTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RedWanRepository redWanRepository;

    @Autowired
    private PlanesRepository planesRepository;

    @Autowired
    private PagosRepository pagosRepository;

    @Test
    void noPermiteDosPagosDelMismoClienteYPeriodo() {
        Cliente cliente = crearCliente();
        Pagos primero = new Pagos();
        primero.setCliente(cliente);
        primero.setMes(12);
        primero.setAnio(2026);
        pagosRepository.saveAndFlush(primero);

        Pagos duplicado = new Pagos();
        duplicado.setCliente(cliente);
        duplicado.setMes(12);
        duplicado.setAnio(2026);

        assertThatThrownBy(() -> pagosRepository.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void detectaClientesAsignadosARedYPlan() {
        Cliente cliente = crearCliente();
        assertThat(clienteRepository.existsByRedWanId(cliente.getRedWan().getId())).isTrue();
        assertThat(clienteRepository.existsByPlanId(cliente.getPlan().getId())).isTrue();
        assertThat(clienteRepository.existsByRedWanId(cliente.getRedWan().getId() + 1)).isFalse();
        assertThat(clienteRepository.existsByPlanId(cliente.getPlan().getId() + 1)).isFalse();
    }

    private Cliente crearCliente() {
        RedWan red = new RedWan();
        red.setNombre("Red principal");
        red.setDireccionRed("192.168.20.0");
        red.setMascara("255.255.255.0");
        red.setGateway("192.168.20.1");
        red.setEstado("Activa");
        red = redWanRepository.save(red);

        Planes plan = new Planes();
        plan.setNombre("Básico");
        plan.setPrecio(50.0);
        plan.setVelocidad(10);
        plan = planesRepository.save(plan);

        Cliente cliente = new Cliente();
        cliente.setNombres("Ana");
        cliente.setApellidos("Perez");
        cliente.setDni("87654321");
        cliente.setTelefono("999999999");
        cliente.setDireccion("Calle 1");
        cliente.setCorreo("ana.persistencia@example.com");
        cliente.setEstado("Activo");
        cliente.setPlan(plan);
        cliente.setRedWan(red);
        cliente.setIp("192.168.20.2");
        return clienteRepository.saveAndFlush(cliente);
    }
}

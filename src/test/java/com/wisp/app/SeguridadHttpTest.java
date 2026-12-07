package com.wisp.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class SeguridadHttpTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter securityFilter;

    private MockMvc mvc;

    @BeforeEach
    void configurarMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(securityFilter)
                .build();
    }

    @Test
    void tecnicoNoPuedeCrearInstalaciones() throws Exception {
        mvc.perform(get("/instalaciones/nueva").session(sesion("Tecnico")))
                .andExpect(status().isForbidden());
    }

    @Test
    void tecnicoNoPuedeVerPagos() throws Exception {
        mvc.perform(get("/pagos").session(sesion("Tecnico")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminNoPuedeGenerarPagosMedianteGet() throws Exception {
        mvc.perform(get("/pagos/generar").session(sesion("ADMIN")))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void generacionPorPostExigeProteccionCsrf() throws Exception {
        mvc.perform(post("/pagos/generar").session(sesion("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void versionEsPublica() throws Exception {
        mvc.perform(get("/version")).andExpect(status().isOk());
    }

    private MockHttpSession sesion(String rol) {
        var autenticacion = new UsernamePasswordAuthenticationToken(
                "prueba", "credencial-no-utilizada",
                List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
        var session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(autenticacion));
        return session;
    }
}

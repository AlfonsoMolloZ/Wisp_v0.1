package com.wisp.app.controllers;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VersionControllerTest {

    @Test
    void informaRevisionYEvitaCache() {
        var respuesta = new VersionController("revision-prueba").version();

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        assertThat(respuesta.getBody()).isEqualTo("revision-prueba");
        assertThat(respuesta.getHeaders().getCacheControl()).contains("no-store");
    }
}

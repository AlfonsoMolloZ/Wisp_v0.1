package com.wisp.app.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import com.wisp.app.dto.StockDto;
import com.wisp.app.repository.StockRepository;

class StockControllerTest {

    @Test
    void noGuardaCantidadNegativa() {
        StockRepository repository = mock(StockRepository.class);
        StockController controller = new StockController(repository);
        StockDto dto = new StockDto();
        dto.setCantidad(-1);
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.guardar(dto, model)).isEqualTo("stock-form");
        assertThat(model.getAttribute("error")).isNotNull();
        verify(repository, never()).save(any());
    }
}

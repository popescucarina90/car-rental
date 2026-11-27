package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.ExtraResponse;
import ro.unibuc.carrental.service.FleetService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExtraController.class)
class ExtraControllerTest extends AbstractControllerTest {

    @MockitoBean
    private FleetService fleetService;

    @Test
    @DisplayName("GET /api/extras")
    void getAllExtras() throws Exception {
        when(fleetService.getAllExtras()).thenReturn(List.of(new ExtraResponse(2L, "GPS", new BigDecimal("10.00"))));

        mockMvc.perform(get("/api/extras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("GPS"))
                .andExpect(jsonPath("$[0].pricePerDay").value(10.00));
    }
}

package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.BranchResponse;
import ro.unibuc.carrental.dto.CarRequest;
import ro.unibuc.carrental.dto.CarResponse;
import ro.unibuc.carrental.dto.CarStatusRequest;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.model.CarCategory;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.service.FleetService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CarController.class)
class CarControllerTest extends AbstractControllerTest {

    @MockitoBean
    private FleetService fleetService;

    private final CarResponse response = new CarResponse(9L, "TM 55 NEW", "Ford", "Focus", CarCategory.COMPACT,
            new BigDecimal("180.00"), 1000, CarStatus.AVAILABLE,
            new BranchResponse(4L, "Timisoara Nord", "Timisoara", "Str. Garii 2"));

    @Test
    @DisplayName("POST /api/cars - created")
    void addCar() throws Exception {
        CarRequest request = new CarRequest("TM 55 NEW", "Ford", "Focus", CarCategory.COMPACT,
                new BigDecimal("180.00"), 1000, 4L);
        when(fleetService.addCar(any(CarRequest.class))).thenReturn(response);

        postJson("/api/cars", request)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/cars/9")))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    @DisplayName("POST /api/cars - invalid plate number")
    void addCarInvalidPlate() throws Exception {
        CarRequest request = new CarRequest("TM55NEW", "Ford", "Focus", CarCategory.COMPACT,
                new BigDecimal("180.00"), 1000, 4L);

        postJson("/api/cars", request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("plateNumber: must be a Romanian plate number, e.g. B 123 ABC"));
    }

    @Test
    @DisplayName("GET /api/cars")
    void getAllCars() throws Exception {
        when(fleetService.getAllCars()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].plateNumber").value("TM 55 NEW"));
    }

    @Test
    @DisplayName("GET /api/cars/{id}")
    void getCar() throws Exception {
        when(fleetService.getCar(9L)).thenReturn(response);

        mockMvc.perform(get("/api/cars/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plateNumber").value("TM 55 NEW"))
                .andExpect(jsonPath("$.branch.city").value("Timisoara"));
    }

    @Test
    @DisplayName("GET /api/cars/available")
    void findAvailableCars() throws Exception {
        when(fleetService.findAvailableCars(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), "Timisoara",
                CarCategory.COMPACT)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/cars/available")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-05")
                        .param("city", "Timisoara")
                        .param("category", "COMPACT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/cars/available - missing startDate")
    void findAvailableCarsMissingParameter() throws Exception {
        mockMvc.perform(get("/api/cars/available").param("endDate", "2026-12-05"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing required parameter 'startDate'"));
    }

    @Test
    @DisplayName("GET /api/cars/available - unknown category")
    void findAvailableCarsInvalidCategory() throws Exception {
        mockMvc.perform(get("/api/cars/available")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-05")
                        .param("category", "BOAT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'BOAT' for parameter 'category'"));
    }

    @Test
    @DisplayName("PATCH /api/cars/{id}/status")
    void changeStatus() throws Exception {
        CarResponse inMaintenance = new CarResponse(9L, "TM 55 NEW", "Ford", "Focus", CarCategory.COMPACT,
                new BigDecimal("180.00"), 1000, CarStatus.MAINTENANCE, response.branch());
        when(fleetService.changeStatus(9L, CarStatus.MAINTENANCE)).thenReturn(inMaintenance);

        patchJson("/api/cars/9/status", new CarStatusRequest(CarStatus.MAINTENANCE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));
    }

    @Test
    @DisplayName("PATCH /api/cars/{id}/status - car is rented")
    void changeStatusOfRentedCar() throws Exception {
        when(fleetService.changeStatus(3L, CarStatus.MAINTENANCE))
                .thenThrow(new BusinessRuleException("The status of a rented car cannot be changed"));

        patchJson("/api/cars/3/status", new CarStatusRequest(CarStatus.MAINTENANCE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The status of a rented car cannot be changed"));
    }
}

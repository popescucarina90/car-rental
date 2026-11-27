package ro.unibuc.carrental.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ro.unibuc.carrental.dto.BranchRequest;
import ro.unibuc.carrental.dto.BranchResponse;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.service.FleetService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BranchController.class)
class BranchControllerTest extends AbstractControllerTest {

    @MockitoBean
    private FleetService fleetService;

    private final BranchResponse response = new BranchResponse(4L, "Timisoara Nord", "Timisoara", "Str. Garii 2");

    @Test
    @DisplayName("POST /api/branches - created")
    void createBranch() throws Exception {
        BranchRequest request = new BranchRequest("Timisoara Nord", "Timisoara", "Str. Garii 2");
        when(fleetService.createBranch(any(BranchRequest.class))).thenReturn(response);

        postJson("/api/branches", request)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/branches/4")))
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    @DisplayName("POST /api/branches - blank name")
    void createBranchInvalid() throws Exception {
        BranchRequest request = new BranchRequest("", "Timisoara", "Str. Garii 2");

        postJson("/api/branches", request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("name: must not be blank"));
    }

    @Test
    @DisplayName("GET /api/branches")
    void getAllBranches() throws Exception {
        when(fleetService.getAllBranches())
                .thenReturn(List.of(new BranchResponse(1L, "Bucuresti Centru", "Bucuresti", "Bd. Unirii 10")));

        mockMvc.perform(get("/api/branches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bucuresti Centru"));
    }

    @Test
    @DisplayName("GET /api/branches/{id}")
    void getBranch() throws Exception {
        when(fleetService.getBranch(4L)).thenReturn(response);

        mockMvc.perform(get("/api/branches/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Timisoara"));
    }

    @Test
    @DisplayName("GET /api/branches/{id} - not found")
    void getBranchNotFound() throws Exception {
        when(fleetService.getBranch(99L)).thenThrow(new ResourceNotFoundException("Branch", 99L));

        mockMvc.perform(get("/api/branches/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Branch with id 99 was not found"));
    }
}

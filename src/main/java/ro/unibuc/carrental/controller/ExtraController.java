package ro.unibuc.carrental.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.unibuc.carrental.dto.ExtraResponse;
import ro.unibuc.carrental.service.FleetService;

import java.util.List;

@RestController
@RequestMapping("/api/extras")
@Tag(name = "Extras", description = "F2 - extra options that can be added to a rental")
public class ExtraController {

    private final FleetService fleetService;

    public ExtraController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @GetMapping
    @Operation(summary = "Get all extras")
    @ApiResponse(responseCode = "200", description = "List of extras")
    public ResponseEntity<List<ExtraResponse>> getAllExtras() {
        return ResponseEntity.ok(fleetService.getAllExtras());
    }
}

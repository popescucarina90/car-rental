package ro.unibuc.carrental.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.unibuc.carrental.dto.CarRequest;
import ro.unibuc.carrental.dto.CarResponse;
import ro.unibuc.carrental.dto.CarStatusRequest;
import ro.unibuc.carrental.model.CarCategory;
import ro.unibuc.carrental.service.FleetService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@Tag(name = "Cars", description = "F2 - fleet management and search for available cars")
public class CarController {

    private final FleetService fleetService;

    public CarController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @PostMapping
    @Operation(summary = "Add a car", description = "Adds a car to a branch. New cars are AVAILABLE.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Car added"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "404", description = "Branch not found"),
            @ApiResponse(responseCode = "409", description = "Plate number already used")})
    public ResponseEntity<CarResponse> addCar(@Valid @RequestBody CarRequest request) {
        CarResponse response = fleetService.addCar(request);
        return ResponseEntity.created(LocationUtils.locationOf(response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all cars", description = "Returns the whole fleet, whatever the status of the cars.")
    @ApiResponse(responseCode = "200", description = "List of cars")
    public ResponseEntity<List<CarResponse>> getAllCars() {
        return ResponseEntity.ok(fleetService.getAllCars());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a car by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car found"),
            @ApiResponse(responseCode = "404", description = "Car not found")})
    public ResponseEntity<CarResponse> getCar(@Parameter(description = "Car id", example = "1")
                                              @PathVariable Long id) {
        return ResponseEntity.ok(fleetService.getCar(id));
    }

    @GetMapping("/available")
    @Operation(summary = "Search available cars",
            description = "Returns the cars that are not in maintenance and have no reserved or active rental "
                    + "in the given period, optionally filtered by city and category (BR-04).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of available cars"),
            @ApiResponse(responseCode = "400", description = "Invalid or missing parameters")})
    public ResponseEntity<List<CarResponse>> findAvailableCars(
            @Parameter(description = "First day of the rental", example = "2027-03-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Return day", example = "2027-03-05")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "City of the branch", example = "Cluj-Napoca")
            @RequestParam(required = false) String city,
            @Parameter(description = "Car category")
            @RequestParam(required = false) CarCategory category) {
        return ResponseEntity.ok(fleetService.findAvailableCars(startDate, endDate, city, category));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change the status of a car",
            description = "Moves a car to MAINTENANCE or back to AVAILABLE. A rented car cannot change its "
                    + "status (BR-04).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status changed"),
            @ApiResponse(responseCode = "400", description = "Status change not allowed"),
            @ApiResponse(responseCode = "404", description = "Car not found")})
    public ResponseEntity<CarResponse> changeStatus(@Parameter(description = "Car id", example = "1")
                                                    @PathVariable Long id,
                                                    @Valid @RequestBody CarStatusRequest request) {
        return ResponseEntity.ok(fleetService.changeStatus(id, request.status()));
    }
}

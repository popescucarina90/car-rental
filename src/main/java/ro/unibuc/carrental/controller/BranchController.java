package ro.unibuc.carrental.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.unibuc.carrental.dto.BranchRequest;
import ro.unibuc.carrental.dto.BranchResponse;
import ro.unibuc.carrental.service.FleetService;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
@Tag(name = "Branches", description = "F2 - branches of the company")
public class BranchController {

    private final FleetService fleetService;

    public BranchController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @PostMapping
    @Operation(summary = "Add a branch")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Branch added"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "409", description = "Branch name already used")})
    public ResponseEntity<BranchResponse> createBranch(@Valid @RequestBody BranchRequest request) {
        BranchResponse response = fleetService.createBranch(request);
        return ResponseEntity.created(LocationUtils.locationOf(response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all branches")
    @ApiResponse(responseCode = "200", description = "List of branches")
    public ResponseEntity<List<BranchResponse>> getAllBranches() {
        return ResponseEntity.ok(fleetService.getAllBranches());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a branch by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Branch found"),
            @ApiResponse(responseCode = "404", description = "Branch not found")})
    public ResponseEntity<BranchResponse> getBranch(@Parameter(description = "Branch id", example = "1")
                                                    @PathVariable Long id) {
        return ResponseEntity.ok(fleetService.getBranch(id));
    }
}

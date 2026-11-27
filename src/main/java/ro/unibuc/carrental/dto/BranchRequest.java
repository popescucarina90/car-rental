package ro.unibuc.carrental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ro.unibuc.carrental.model.Branch;

public record BranchRequest(
        @NotBlank @Size(max = 100) @Schema(example = "Timisoara Nord") String name,
        @NotBlank @Size(max = 50) @Schema(example = "Timisoara") String city,
        @NotBlank @Size(max = 200) @Schema(example = "Str. Garii 2") String address) {

    public Branch toEntity() {
        Branch branch = new Branch();
        branch.setName(name);
        branch.setCity(city);
        branch.setAddress(address);
        return branch;
    }
}

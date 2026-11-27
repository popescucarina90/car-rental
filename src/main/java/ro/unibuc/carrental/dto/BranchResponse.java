package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Branch;

public record BranchResponse(Long id, String name, String city, String address) {

    public static BranchResponse from(Branch branch) {
        return new BranchResponse(branch.getId(), branch.getName(), branch.getCity(), branch.getAddress());
    }
}

package ro.unibuc.carrental.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.carrental.dto.BranchRequest;
import ro.unibuc.carrental.dto.BranchResponse;
import ro.unibuc.carrental.dto.CarRequest;
import ro.unibuc.carrental.dto.CarResponse;
import ro.unibuc.carrental.dto.ExtraResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.DuplicateResourceException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Branch;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarCategory;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.model.Extra;
import ro.unibuc.carrental.repository.BranchRepository;
import ro.unibuc.carrental.repository.CarRepository;
import ro.unibuc.carrental.repository.ExtraRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * F2 - fleet management: branches, cars and the extra options offered with a rental.
 */
@Service
public class FleetService {

    private static final Sort BY_ID = Sort.by("id");

    private final BranchRepository branchRepository;
    private final CarRepository carRepository;
    private final ExtraRepository extraRepository;

    public FleetService(BranchRepository branchRepository, CarRepository carRepository,
                        ExtraRepository extraRepository) {
        this.branchRepository = branchRepository;
        this.carRepository = carRepository;
        this.extraRepository = extraRepository;
    }

    // ---------- branches ----------

    @Transactional
    public BranchResponse createBranch(BranchRequest request) {
        if (branchRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("A branch named " + request.name() + " already exists");
        }
        return BranchResponse.from(branchRepository.save(request.toEntity()));
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getAllBranches() {
        return branchRepository.findAll(BY_ID).stream()
                .map(BranchResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BranchResponse getBranch(Long id) {
        return BranchResponse.from(findBranchById(id));
    }

    public Branch findBranchById(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", id));
    }

    // ---------- cars ----------

    @Transactional
    public CarResponse addCar(CarRequest request) {
        if (carRepository.existsByPlateNumber(request.plateNumber())) {
            throw new DuplicateResourceException("A car with plate number " + request.plateNumber()
                    + " already exists");
        }
        Car car = request.toEntity();
        car.setBranch(findBranchById(request.branchId()));
        car.setStatus(CarStatus.AVAILABLE);
        return CarResponse.from(carRepository.save(car));
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getAllCars() {
        return carRepository.findAll(BY_ID).stream()
                .map(CarResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CarResponse getCar(Long id) {
        return CarResponse.from(findCarById(id));
    }

    @Transactional(readOnly = true)
    public List<CarResponse> findAvailableCars(LocalDate startDate, LocalDate endDate, String city,
                                               CarCategory category) {
        if (!endDate.isAfter(startDate)) {
            throw new BusinessRuleException("endDate must be after startDate");
        }
        return carRepository.findAvailableCars(startDate, endDate, city, category).stream()
                .map(CarResponse::from)
                .toList();
    }

    // BR-04: RENTED is set only by pickup and a rented car cannot change its status
    @Transactional
    public CarResponse changeStatus(Long id, CarStatus newStatus) {
        if (newStatus == CarStatus.RENTED) {
            throw new BusinessRuleException("The RENTED status is set automatically when the car is picked up");
        }
        Car car = findCarById(id);
        if (car.getStatus() == CarStatus.RENTED) {
            throw new BusinessRuleException("The status of a rented car cannot be changed");
        }
        // car is a managed entity, the change is saved when the transaction commits
        car.setStatus(newStatus);
        return CarResponse.from(car);
    }

    public Car findCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car", id));
    }

    // ---------- extras ----------

    @Transactional(readOnly = true)
    public List<ExtraResponse> getAllExtras() {
        return extraRepository.findAll(BY_ID).stream()
                .map(ExtraResponse::from)
                .toList();
    }

    public List<Extra> findExtrasByIds(List<Long> ids) {
        List<Extra> extras = extraRepository.findAllById(ids);
        if (extras.size() != ids.stream().distinct().count()) {
            throw new ResourceNotFoundException("One or more extras were not found: " + ids);
        }
        return extras;
    }
}

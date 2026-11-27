package ro.unibuc.carrental.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import ro.unibuc.carrental.TestData;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FleetServiceTest {

    @InjectMocks
    private FleetService fleetService;

    @Mock
    private BranchRepository branchRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private ExtraRepository extraRepository;

    private final Branch branch = TestData.branch(1L);
    private final BranchRequest branchRequest = new BranchRequest("Timisoara Nord", "Timisoara", "Str. Garii 2");
    private final CarRequest carRequest = new CarRequest("TM 55 NEW", "Ford", "Focus", CarCategory.COMPACT,
            new BigDecimal("180.00"), 1000, 1L);

    private Car car(CarStatus status) {
        return TestData.car(1L, branch, "150.00", status);
    }

    // ---------- branches ----------

    @Test
    @DisplayName("Create branch - happy flow")
    void createBranchHappyFlow() {
        // arrange
        when(branchRepository.existsByName("Timisoara Nord")).thenReturn(false);
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        BranchResponse result = fleetService.createBranch(branchRequest);

        // assert
        assertEquals("Timisoara Nord", result.name());
        assertEquals("Timisoara", result.city());
    }

    @Test
    @DisplayName("Create branch - name already used")
    void createBranchDuplicateName() {
        // arrange
        when(branchRepository.existsByName("Timisoara Nord")).thenReturn(true);

        // act
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class,
                () -> fleetService.createBranch(branchRequest));

        // assert
        assertEquals("A branch named Timisoara Nord already exists", exception.getMessage());
        verify(branchRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get all branches")
    void getAllBranches() {
        // arrange
        when(branchRepository.findAll(any(Sort.class))).thenReturn(List.of(branch, TestData.branch(2L)));

        // act
        List<BranchResponse> result = fleetService.getAllBranches();

        // assert
        assertEquals(2, result.size());
        assertEquals("Branch 2", result.get(1).name());
    }

    @Test
    @DisplayName("Get branch - happy flow")
    void getBranchHappyFlow() {
        // arrange
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));

        // act
        BranchResponse result = fleetService.getBranch(1L);

        // assert
        assertEquals("Branch 1", result.name());
    }

    @Test
    @DisplayName("Get branch - not found")
    void getBranchNotFound() {
        // arrange
        when(branchRepository.findById(99L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> fleetService.getBranch(99L));

        // assert
        assertEquals("Branch with id 99 was not found", exception.getMessage());
    }

    // ---------- cars ----------

    @Test
    @DisplayName("Add car - happy flow")
    void addCarHappyFlow() {
        // arrange
        when(carRepository.existsByPlateNumber("TM 55 NEW")).thenReturn(false);
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(carRepository.save(any(Car.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        CarResponse result = fleetService.addCar(carRequest);

        // assert
        assertEquals("TM 55 NEW", result.plateNumber());
        assertEquals(CarStatus.AVAILABLE, result.status());
        assertEquals(1L, result.branch().id());
    }

    @Test
    @DisplayName("Add car - plate number already used")
    void addCarDuplicatePlate() {
        // arrange
        when(carRepository.existsByPlateNumber("TM 55 NEW")).thenReturn(true);

        // act
        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class,
                () -> fleetService.addCar(carRequest));

        // assert
        assertEquals("A car with plate number TM 55 NEW already exists", exception.getMessage());
        verify(carRepository, never()).save(any());
    }

    @Test
    @DisplayName("Add car - branch not found")
    void addCarBranchNotFound() {
        // arrange
        when(carRepository.existsByPlateNumber("TM 55 NEW")).thenReturn(false);
        when(branchRepository.findById(1L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> fleetService.addCar(carRequest));

        // assert
        assertEquals("Branch with id 1 was not found", exception.getMessage());
        verify(carRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get all cars")
    void getAllCars() {
        // arrange
        Car inMaintenance = TestData.car(2L, branch, "200.00", CarStatus.MAINTENANCE);
        when(carRepository.findAll(any(Sort.class))).thenReturn(List.of(car(CarStatus.AVAILABLE), inMaintenance));

        // act
        List<CarResponse> result = fleetService.getAllCars();

        // assert
        assertEquals(2, result.size());
        assertEquals(CarStatus.MAINTENANCE, result.get(1).status());
    }

    @Test
    @DisplayName("Get car - happy flow")
    void getCarHappyFlow() {
        // arrange
        when(carRepository.findById(1L)).thenReturn(Optional.of(car(CarStatus.AVAILABLE)));

        // act
        CarResponse result = fleetService.getCar(1L);

        // assert
        assertEquals(1L, result.id());
        assertEquals(new BigDecimal("150.00"), result.dailyRate());
    }

    @Test
    @DisplayName("Get car - not found")
    void getCarNotFound() {
        // arrange
        when(carRepository.findById(99L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> fleetService.getCar(99L));

        // assert
        assertEquals("Car with id 99 was not found", exception.getMessage());
    }

    @Test
    @DisplayName("Find available cars - happy flow")
    void findAvailableCarsHappyFlow() {
        // arrange
        LocalDate start = LocalDate.of(2026, 7, 1);
        LocalDate end = LocalDate.of(2026, 7, 5);
        when(carRepository.findAvailableCars(start, end, "Bucuresti", CarCategory.ECONOMY))
                .thenReturn(List.of(car(CarStatus.AVAILABLE)));

        // act
        List<CarResponse> result = fleetService.findAvailableCars(start, end, "Bucuresti", CarCategory.ECONOMY);

        // assert
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Find available cars - end date before start date")
    void findAvailableCarsInvalidPeriod() {
        // arrange
        LocalDate start = LocalDate.of(2026, 7, 5);
        LocalDate end = LocalDate.of(2026, 7, 1);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> fleetService.findAvailableCars(start, end, null, null));

        // assert
        assertEquals("endDate must be after startDate", exception.getMessage());
    }

    @Test
    @DisplayName("Change status - happy flow")
    void changeStatusHappyFlow() {
        // arrange
        when(carRepository.findById(1L)).thenReturn(Optional.of(car(CarStatus.AVAILABLE)));

        // act
        CarResponse result = fleetService.changeStatus(1L, CarStatus.MAINTENANCE);

        // assert
        assertEquals(CarStatus.MAINTENANCE, result.status());
    }

    @Test
    @DisplayName("Change status - RENTED cannot be set manually")
    void changeStatusToRented() {
        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> fleetService.changeStatus(1L, CarStatus.RENTED));

        // assert
        assertEquals("The RENTED status is set automatically when the car is picked up", exception.getMessage());
    }

    @Test
    @DisplayName("Change status - car is rented")
    void changeStatusOfRentedCar() {
        // arrange
        when(carRepository.findById(1L)).thenReturn(Optional.of(car(CarStatus.RENTED)));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> fleetService.changeStatus(1L, CarStatus.MAINTENANCE));

        // assert
        assertEquals("The status of a rented car cannot be changed", exception.getMessage());
    }

    // ---------- extras ----------

    @Test
    @DisplayName("Get all extras")
    void getAllExtras() {
        // arrange
        when(extraRepository.findAll(any(Sort.class))).thenReturn(List.of(TestData.extra(1L, "GPS", "10.00")));

        // act
        List<ExtraResponse> result = fleetService.getAllExtras();

        // assert
        assertEquals(1, result.size());
        assertEquals("GPS", result.get(0).name());
    }

    @Test
    @DisplayName("Find extras by ids - happy flow")
    void findExtrasByIdsHappyFlow() {
        // arrange
        List<Extra> extras = List.of(TestData.extra(1L, "GPS", "10.00"), TestData.extra(2L, "Child seat", "15.00"));
        when(extraRepository.findAllById(List.of(1L, 2L))).thenReturn(extras);

        // act
        List<Extra> result = fleetService.findExtrasByIds(List.of(1L, 2L));

        // assert
        assertEquals(extras, result);
    }

    @Test
    @DisplayName("Find extras by ids - one id does not exist")
    void findExtrasByIdsNotFound() {
        // arrange
        when(extraRepository.findAllById(List.of(1L, 99L))).thenReturn(List.of(TestData.extra(1L, "GPS", "10.00")));

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> fleetService.findExtrasByIds(List.of(1L, 99L)));

        // assert
        assertEquals("One or more extras were not found: [1, 99]", exception.getMessage());
    }
}

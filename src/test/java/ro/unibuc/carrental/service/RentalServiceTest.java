package ro.unibuc.carrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.unibuc.carrental.TestData;
import ro.unibuc.carrental.dto.RentalRequest;
import ro.unibuc.carrental.dto.RentalResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Branch;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.model.Customer;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.repository.RentalRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ro.unibuc.carrental.TestData.TODAY;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    private RentalService rentalService;

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private CustomerService customerService;
    @Mock
    private FleetService fleetService;

    private final Branch pickupBranch = TestData.branch(1L);
    private final Branch returnBranch = TestData.branch(2L);
    private Customer customer;
    private Car car;

    @BeforeEach
    void setUp() {
        rentalService = new RentalService(rentalRepository, customerService, fleetService, TestData.FIXED_CLOCK);
        customer = TestData.customer(1L, LocalDate.of(2030, 1, 1));
        car = TestData.car(1L, pickupBranch, "150.00", CarStatus.AVAILABLE);
    }

    private RentalRequest request(LocalDate start, LocalDate end, List<Long> extraIds) {
        return new RentalRequest(1L, 1L, 2L, start, end, extraIds);
    }

    private Rental rental(RentalStatus status, LocalDate start, LocalDate end) {
        return TestData.rental(1L, customer, car, status, start, end);
    }

    // ---------- create rental ----------

    @Test
    @DisplayName("Create rental - 8 days with GPS gets the 10% discount")
    void createRentalLongRentalWithDiscount() {
        // arrange
        RentalRequest request = request(TODAY.plusDays(1), TODAY.plusDays(9), List.of(2L));
        when(customerService.findCustomerById(1L)).thenReturn(customer);
        when(fleetService.findCarById(1L)).thenReturn(car);
        when(rentalRepository.existsOverlappingRental(1L, request.startDate(), request.endDate())).thenReturn(false);
        when(rentalRepository.countByCustomerIdAndStatusIn(any(), anyCollection())).thenReturn(0L);
        when(fleetService.findBranchById(2L)).thenReturn(returnBranch);
        when(fleetService.findExtrasByIds(List.of(2L))).thenReturn(List.of(TestData.extra(2L, "GPS", "10.00")));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        RentalResponse result = rentalService.createRental(request);

        // assert: (150 + 10) * 8 = 1280, minus 10% = 1152
        assertEquals(new BigDecimal("1152.00"), result.totalPrice());
        assertEquals(RentalStatus.RESERVED, result.status());
        assertEquals("Branch 1", result.pickupBranch());
        assertEquals("Branch 2", result.returnBranch());
        assertEquals(List.of("GPS"), result.extras());
    }

    @Test
    @DisplayName("Create rental - 3 days without extras has no discount")
    void createRentalShortRentalWithoutDiscount() {
        // arrange
        RentalRequest request = request(TODAY, TODAY.plusDays(3), List.of());
        when(customerService.findCustomerById(1L)).thenReturn(customer);
        when(fleetService.findCarById(1L)).thenReturn(car);
        when(rentalRepository.existsOverlappingRental(1L, request.startDate(), request.endDate())).thenReturn(false);
        when(rentalRepository.countByCustomerIdAndStatusIn(any(), anyCollection())).thenReturn(1L);
        when(fleetService.findBranchById(2L)).thenReturn(returnBranch);
        when(fleetService.findExtrasByIds(List.of())).thenReturn(List.of());
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // act
        RentalResponse result = rentalService.createRental(request);

        // assert: 150 * 3 = 450
        assertEquals(new BigDecimal("450.00"), result.totalPrice());
    }

    @Test
    @DisplayName("Create rental - driving license expires during the rental")
    void createRentalLicenseExpires() {
        // arrange
        customer.getDrivingLicense().setExpiryDate(TODAY.plusDays(2));
        when(customerService.findCustomerById(1L)).thenReturn(customer);
        when(fleetService.findCarById(1L)).thenReturn(car);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.createRental(request(TODAY, TODAY.plusDays(5), List.of())));

        // assert
        assertEquals("The driving license expires before the end of the rental", exception.getMessage());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create rental - car is in maintenance")
    void createRentalCarInMaintenance() {
        // arrange
        car.setStatus(CarStatus.MAINTENANCE);
        when(customerService.findCustomerById(1L)).thenReturn(customer);
        when(fleetService.findCarById(1L)).thenReturn(car);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.createRental(request(TODAY, TODAY.plusDays(2), List.of())));

        // assert
        assertEquals("The car is in maintenance and cannot be booked", exception.getMessage());
    }

    @Test
    @DisplayName("Create rental - car already booked in the period")
    void createRentalOverlapping() {
        // arrange
        RentalRequest request = request(TODAY, TODAY.plusDays(2), List.of());
        when(customerService.findCustomerById(1L)).thenReturn(customer);
        when(fleetService.findCarById(1L)).thenReturn(car);
        when(rentalRepository.existsOverlappingRental(1L, request.startDate(), request.endDate())).thenReturn(true);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.createRental(request));

        // assert
        assertEquals("The car is already booked in the selected period", exception.getMessage());
    }

    @Test
    @DisplayName("Create rental - customer already has 2 open rentals")
    void createRentalTooManyOpenRentals() {
        // arrange
        RentalRequest request = request(TODAY, TODAY.plusDays(2), List.of());
        when(customerService.findCustomerById(1L)).thenReturn(customer);
        when(fleetService.findCarById(1L)).thenReturn(car);
        when(rentalRepository.existsOverlappingRental(1L, request.startDate(), request.endDate())).thenReturn(false);
        when(rentalRepository.countByCustomerIdAndStatusIn(any(), anyCollection())).thenReturn(2L);

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.createRental(request));

        // assert
        assertEquals("A customer can have at most 2 open rentals", exception.getMessage());
    }

    // ---------- read ----------

    @Test
    @DisplayName("Get all rentals - filtered by status")
    void getAllRentals() {
        // arrange
        when(rentalRepository.findAllByOptionalStatus(RentalStatus.ACTIVE))
                .thenReturn(List.of(rental(RentalStatus.ACTIVE, TODAY.minusDays(1), TODAY.plusDays(2))));

        // act
        List<RentalResponse> result = rentalService.getAllRentals(RentalStatus.ACTIVE);

        // assert
        assertEquals(1, result.size());
        assertEquals(RentalStatus.ACTIVE, result.get(0).status());
    }

    @Test
    @DisplayName("Get rental - happy flow")
    void getRentalHappyFlow() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.RESERVED, TODAY,
                TODAY.plusDays(2))));

        // act
        RentalResponse result = rentalService.getRental(1L);

        // assert
        assertEquals(1L, result.id());
        assertEquals("Andrei Popescu", result.customerName());
    }

    @Test
    @DisplayName("Get rental - not found")
    void getRentalNotFound() {
        // arrange
        when(rentalRepository.findById(99L)).thenReturn(Optional.empty());

        // act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> rentalService.getRental(99L));

        // assert
        assertEquals("Rental with id 99 was not found", exception.getMessage());
    }

    @Test
    @DisplayName("Get customer rentals")
    void getCustomerRentals() {
        // arrange
        customer.getRentals().add(rental(RentalStatus.COMPLETED, TODAY.minusDays(5), TODAY.minusDays(2)));
        when(customerService.findCustomerById(1L)).thenReturn(customer);

        // act
        List<RentalResponse> result = rentalService.getCustomerRentals(1L);

        // assert
        assertEquals(1, result.size());
        assertEquals(RentalStatus.COMPLETED, result.get(0).status());
    }

    // ---------- cancel ----------

    @Test
    @DisplayName("Cancel rental - happy flow")
    void cancelRentalHappyFlow() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.RESERVED, TODAY.plusDays(1),
                TODAY.plusDays(3))));

        // act
        RentalResponse result = rentalService.cancelRental(1L);

        // assert
        assertEquals(RentalStatus.CANCELLED, result.status());
    }

    @Test
    @DisplayName("Cancel rental - rental is not RESERVED")
    void cancelRentalWrongStatus() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.ACTIVE, TODAY.minusDays(1),
                TODAY.plusDays(3))));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.cancelRental(1L));

        // assert
        assertEquals("Only RESERVED rentals can be cancelled, this rental is ACTIVE", exception.getMessage());
    }

    @Test
    @DisplayName("Cancel rental - start date already reached")
    void cancelRentalAfterStart() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.RESERVED, TODAY,
                TODAY.plusDays(3))));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.cancelRental(1L));

        // assert
        assertEquals("A rental can only be cancelled before its start date", exception.getMessage());
    }

    // ---------- pickup ----------

    @Test
    @DisplayName("Pick up car - happy flow")
    void pickUpCarHappyFlow() {
        // arrange
        Rental rental = rental(RentalStatus.RESERVED, TODAY, TODAY.plusDays(3));
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        // act
        RentalResponse result = rentalService.pickUpCar(1L);

        // assert
        assertEquals(RentalStatus.ACTIVE, result.status());
        assertEquals(CarStatus.RENTED, car.getStatus());
    }

    @Test
    @DisplayName("Pick up car - before the start date")
    void pickUpCarTooEarly() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.RESERVED, TODAY.plusDays(1),
                TODAY.plusDays(3))));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.pickUpCar(1L));

        // assert
        assertEquals("The car can only be picked up during the rental period", exception.getMessage());
    }

    @Test
    @DisplayName("Pick up car - car not returned yet by the previous customer")
    void pickUpCarNotAvailable() {
        // arrange
        car.setStatus(CarStatus.RENTED);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.RESERVED, TODAY,
                TODAY.plusDays(3))));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.pickUpCar(1L));

        // assert
        assertEquals("The car is not available for pickup, its status is RENTED", exception.getMessage());
    }

    // ---------- return ----------

    @Test
    @DisplayName("Return car - on time, no late fee")
    void returnCarOnTime() {
        // arrange
        car.setStatus(CarStatus.RENTED);
        Rental rental = rental(RentalStatus.ACTIVE, TODAY.minusDays(3), TODAY);
        rental.setReturnBranch(returnBranch);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        // act
        RentalResponse result = rentalService.returnCar(1L, 10500);

        // assert
        assertEquals(RentalStatus.COMPLETED, result.status());
        assertEquals(new BigDecimal("0.00"), result.lateFee());
        assertEquals(new BigDecimal("1000.00"), result.totalPrice());
        assertEquals(TODAY, result.actualReturnDate());
        assertEquals(CarStatus.AVAILABLE, car.getStatus());
        assertEquals(10500, car.getMileage());
        assertEquals(returnBranch, car.getBranch());
    }

    @Test
    @DisplayName("Return car - 2 days late pays 150% of the daily rate per day")
    void returnCarLate() {
        // arrange
        car.setStatus(CarStatus.RENTED);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.ACTIVE, TODAY.minusDays(5),
                TODAY.minusDays(2))));

        // act
        RentalResponse result = rentalService.returnCar(1L, 10500);

        // assert: 150 * 1.5 * 2 = 450
        assertEquals(new BigDecimal("450.00"), result.lateFee());
        assertEquals(new BigDecimal("1450.00"), result.totalPrice());
    }

    @Test
    @DisplayName("Return car - mileage lower than the current one")
    void returnCarLowerMileage() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.ACTIVE, TODAY.minusDays(3),
                TODAY)));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.returnCar(1L, 500));

        // assert
        assertEquals("The mileage cannot be lower than the current one (10000)", exception.getMessage());
    }

    @Test
    @DisplayName("Return car - rental is not ACTIVE")
    void returnCarWrongStatus() {
        // arrange
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental(RentalStatus.RESERVED, TODAY,
                TODAY.plusDays(2))));

        // act
        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> rentalService.returnCar(1L, 10500));

        // assert
        assertEquals("Only ACTIVE rentals can be returned, this rental is RESERVED", exception.getMessage());
    }
}

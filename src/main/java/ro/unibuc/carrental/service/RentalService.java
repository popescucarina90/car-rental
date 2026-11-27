package ro.unibuc.carrental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.carrental.dto.RentalRequest;
import ro.unibuc.carrental.dto.RentalResponse;
import ro.unibuc.carrental.exception.BusinessRuleException;
import ro.unibuc.carrental.exception.ResourceNotFoundException;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.model.Customer;
import ro.unibuc.carrental.model.Extra;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;
import ro.unibuc.carrental.repository.RentalRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

    static final int MAX_OPEN_RENTALS = 2;
    static final int LONG_RENTAL_DAYS = 7;
    static final BigDecimal LONG_RENTAL_PRICE_FACTOR = new BigDecimal("0.90");
    static final BigDecimal LATE_FEE_FACTOR = new BigDecimal("1.50");
    private static final List<RentalStatus> OPEN_STATUSES = List.of(RentalStatus.RESERVED, RentalStatus.ACTIVE);

    private final RentalRepository rentalRepository;
    private final CustomerService customerService;
    private final FleetService fleetService;
    private final Clock clock;

    public RentalService(RentalRepository rentalRepository, CustomerService customerService,
                         FleetService fleetService, Clock clock) {
        this.rentalRepository = rentalRepository;
        this.customerService = customerService;
        this.fleetService = fleetService;
        this.clock = clock;
    }

    // BR-03 (period) is validated on the request
    @Transactional
    public RentalResponse createRental(RentalRequest request) {
        Customer customer = customerService.findCustomerById(request.customerId());
        Car car = fleetService.findCarById(request.carId());

        // BR-02
        if (customer.getDrivingLicense().getExpiryDate().isBefore(request.endDate())) {
            throw new BusinessRuleException("The driving license expires before the end of the rental");
        }
        // BR-04
        if (car.getStatus() == CarStatus.MAINTENANCE) {
            throw new BusinessRuleException("The car is in maintenance and cannot be booked");
        }
        if (rentalRepository.existsOverlappingRental(car.getId(), request.startDate(), request.endDate())) {
            throw new BusinessRuleException("The car is already booked in the selected period");
        }
        // BR-05
        if (rentalRepository.countByCustomerIdAndStatusIn(customer.getId(), OPEN_STATUSES) >= MAX_OPEN_RENTALS) {
            throw new BusinessRuleException("A customer can have at most " + MAX_OPEN_RENTALS + " open rentals");
        }

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setCar(car);
        rental.setPickupBranch(car.getBranch());
        rental.setReturnBranch(fleetService.findBranchById(request.returnBranchId()));
        rental.setExtras(fleetService.findExtrasByIds(request.extraIds()));
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());
        rental.setStatus(RentalStatus.RESERVED);
        rental.setTotalPrice(calculatePrice(car, rental.getExtras(),
                ChronoUnit.DAYS.between(request.startDate(), request.endDate())));
        return RentalResponse.from(rentalRepository.save(rental));
    }

    // All rentals, newest first, optionally only the ones with the given status
    @Transactional(readOnly = true)
    public List<RentalResponse> getAllRentals(RentalStatus status) {
        return rentalRepository.findAllByOptionalStatus(status).stream()
                .map(RentalResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RentalResponse getRental(Long id) {
        return RentalResponse.from(findRentalById(id));
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getCustomerRentals(Long customerId) {
        return customerService.findCustomerById(customerId).getRentals().stream()
                .map(RentalResponse::from)
                .toList();
    }

    // BR-07
    @Transactional
    public RentalResponse cancelRental(Long id) {
        Rental rental = findRentalById(id);
        checkStatus(rental, RentalStatus.RESERVED, "cancelled");
        if (!today().isBefore(rental.getStartDate())) {
            throw new BusinessRuleException("A rental can only be cancelled before its start date");
        }
        // rental is a managed entity, the changes are saved when the transaction commits
        rental.setStatus(RentalStatus.CANCELLED);
        return RentalResponse.from(rental);
    }

    // BR-07
    @Transactional
    public RentalResponse pickUpCar(Long id) {
        Rental rental = findRentalById(id);
        checkStatus(rental, RentalStatus.RESERVED, "picked up");
        LocalDate today = today();
        if (today.isBefore(rental.getStartDate()) || today.isAfter(rental.getEndDate())) {
            throw new BusinessRuleException("The car can only be picked up during the rental period");
        }
        Car car = rental.getCar();
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException("The car is not available for pickup, its status is " + car.getStatus());
        }
        rental.setStatus(RentalStatus.ACTIVE);
        car.setStatus(CarStatus.RENTED);
        return RentalResponse.from(rental);
    }

    // BR-08
    @Transactional
    public RentalResponse returnCar(Long id, int mileage) {
        Rental rental = findRentalById(id);
        checkStatus(rental, RentalStatus.ACTIVE, "returned");
        Car car = rental.getCar();
        if (mileage < car.getMileage()) {
            throw new BusinessRuleException("The mileage cannot be lower than the current one (" + car.getMileage()
                    + ")");
        }
        LocalDate today = today();
        long lateDays = Math.max(0, ChronoUnit.DAYS.between(rental.getEndDate(), today));
        BigDecimal lateFee = car.getDailyRate()
                .multiply(LATE_FEE_FACTOR)
                .multiply(BigDecimal.valueOf(lateDays))
                .setScale(2, RoundingMode.HALF_UP);

        rental.setActualReturnDate(today);
        rental.setLateFee(lateFee);
        rental.setTotalPrice(rental.getTotalPrice().add(lateFee));
        rental.setStatus(RentalStatus.COMPLETED);
        car.setStatus(CarStatus.AVAILABLE);
        car.setMileage(mileage);
        car.setBranch(rental.getReturnBranch());
        return RentalResponse.from(rental);
    }

    public Rental findRentalById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental", id));
    }

    // BR-06
    private BigDecimal calculatePrice(Car car, List<Extra> extras, long days) {
        BigDecimal pricePerDay = extras.stream()
                .map(Extra::getPricePerDay)
                .reduce(car.getDailyRate(), BigDecimal::add);
        BigDecimal price = pricePerDay.multiply(BigDecimal.valueOf(days));
        if (days >= LONG_RENTAL_DAYS) {
            price = price.multiply(LONG_RENTAL_PRICE_FACTOR);
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private void checkStatus(Rental rental, RentalStatus expected, String action) {
        if (rental.getStatus() != expected) {
            throw new BusinessRuleException("Only " + expected + " rentals can be " + action
                    + ", this rental is " + rental.getStatus());
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}

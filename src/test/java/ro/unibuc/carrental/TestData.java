package ro.unibuc.carrental;

import ro.unibuc.carrental.model.Branch;
import ro.unibuc.carrental.model.Car;
import ro.unibuc.carrental.model.CarCategory;
import ro.unibuc.carrental.model.CarStatus;
import ro.unibuc.carrental.model.Customer;
import ro.unibuc.carrental.model.DrivingLicense;
import ro.unibuc.carrental.model.Extra;
import ro.unibuc.carrental.model.Rental;
import ro.unibuc.carrental.model.RentalStatus;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Entities shared by the service tests.
 */
public final class TestData {

    public static final LocalDate TODAY = LocalDate.of(2026, 6, 15);
    public static final Clock FIXED_CLOCK = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC),
            ZoneOffset.UTC);

    private TestData() {
    }

    public static Branch branch(Long id) {
        Branch branch = new Branch();
        branch.setId(id);
        branch.setName("Branch " + id);
        branch.setCity("Bucuresti");
        branch.setAddress("Street " + id);
        return branch;
    }

    public static Car car(Long id, Branch branch, String dailyRate, CarStatus status) {
        Car car = new Car();
        car.setId(id);
        car.setPlateNumber("B 10" + id + " ABC");
        car.setBrand("Dacia");
        car.setModel("Logan");
        car.setCategory(CarCategory.ECONOMY);
        car.setDailyRate(new BigDecimal(dailyRate));
        car.setMileage(10000);
        car.setStatus(status);
        car.setBranch(branch);
        return car;
    }

    public static Customer customer(Long id, LocalDate licenseExpiryDate) {
        DrivingLicense license = new DrivingLicense();
        license.setId(id);
        license.setLicenseNumber("RO000000" + id);
        license.setIssueDate(LocalDate.of(2015, 1, 1));
        license.setExpiryDate(licenseExpiryDate);

        Customer customer = new Customer();
        customer.setId(id);
        customer.setFirstName("Andrei");
        customer.setLastName("Popescu");
        customer.setEmail("customer" + id + "@email.com");
        customer.setPhone("0722111222");
        customer.setBirthDate(LocalDate.of(1990, 5, 14));
        customer.setDrivingLicense(license);
        return customer;
    }

    public static Extra extra(Long id, String name, String pricePerDay) {
        Extra extra = new Extra();
        extra.setId(id);
        extra.setName(name);
        extra.setPricePerDay(new BigDecimal(pricePerDay));
        return extra;
    }

    public static Rental rental(Long id, Customer customer, Car car, RentalStatus status, LocalDate startDate,
                                LocalDate endDate) {
        Rental rental = new Rental();
        rental.setId(id);
        rental.setCustomer(customer);
        rental.setCar(car);
        rental.setPickupBranch(car.getBranch());
        rental.setReturnBranch(car.getBranch());
        rental.setStartDate(startDate);
        rental.setEndDate(endDate);
        rental.setStatus(status);
        rental.setTotalPrice(new BigDecimal("1000.00"));
        return rental;
    }
}

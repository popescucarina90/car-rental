package ro.unibuc.carrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.unibuc.carrental.model.Extra;

@Repository
public interface ExtraRepository extends JpaRepository<Extra, Long> {
}

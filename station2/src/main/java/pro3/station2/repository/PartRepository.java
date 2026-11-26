package pro3.station2.repository;

import java.math.BigDecimal;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pro3.station2.model.Part;

public interface PartRepository extends JpaRepository<Part, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select part from Part part where part.registrationNumber = :number")
    Optional<Part> findForUpdate(@Param("number") String number);

    boolean existsByTrayNumberAndPartTypeNot(String trayNumber, String partType);

    @Query("select coalesce(sum(part.weight), 0) from Part part where part.trayNumber = :trayNumber")
    BigDecimal getTrayWeight(@Param("trayNumber") String trayNumber);
}

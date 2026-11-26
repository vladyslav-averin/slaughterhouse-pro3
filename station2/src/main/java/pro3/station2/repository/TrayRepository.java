package pro3.station2.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pro3.station2.model.Tray;

public interface TrayRepository extends JpaRepository<Tray, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select tray from Tray tray where tray.trayNumber = :number")
    Optional<Tray> findForUpdate(@Param("number") String number);
}

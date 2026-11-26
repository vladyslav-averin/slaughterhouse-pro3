package pro3.station2.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pro3.station2.model.PendingEvent;

public interface PendingEventRepository extends JpaRepository<PendingEvent, Long> {
    List<PendingEvent> findTop50BySentFalseOrderByIdAsc();
}

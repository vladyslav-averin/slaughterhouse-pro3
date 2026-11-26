package pro3.station2.service;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import pro3.station2.model.Part;
import pro3.station2.model.Tray;
import pro3.station2.repository.PartRepository;
import pro3.station2.repository.TrayRepository;
import pro3.station2.repository.PendingEventRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PartsAndTraysServiceTest {
    private final PartRepository parts = mock(PartRepository.class);
    private final TrayRepository trays = mock(TrayRepository.class);
    private final PendingEventRepository events = mock(PendingEventRepository.class);
    private final PartsAndTraysService service = new PartsAndTraysService(parts, trays, events, new JsonMapper());

    @BeforeEach
    void setUp() {
        when(trays.findForUpdate("T1")).thenReturn(Optional.of(new Tray("T1", new BigDecimal("0.3"))));
        when(parts.getTrayWeight("T1")).thenReturn(new BigDecimal("0.2"));
    }

    @Test
    void acceptsExactlyFullTrayWithDecimalWeights() {
        Part part = new Part("P1", new BigDecimal("0.1"), "loin", "A1", "T1");
        assertDoesNotThrow(() -> service.addPart(part));
        verify(parts).save(part);
        verify(events).save(any());
    }

    @Test
    void rejectsExcessWeightWithoutSavingAnything() {
        Part part = new Part("P1", new BigDecimal("0.1001"), "loin", "A1", "T1");
        assertEquals(409, assertThrows(ResponseStatusException.class, () -> service.addPart(part)).getStatusCode().value());
        verify(parts, never()).save(any());
        verifyNoInteractions(events);
    }

    @Test
    void rejectsMixedPartTypes() {
        when(parts.existsByTrayNumberAndPartTypeNot("T1", "ham")).thenReturn(true);
        Part part = new Part("P1", new BigDecimal("0.1"), "ham", "A1", "T1");
        assertEquals(409, assertThrows(ResponseStatusException.class, () -> service.addPart(part)).getStatusCode().value());
        verify(parts, never()).save(any());
        verifyNoInteractions(events);
    }

    @Test
    void repeatingPlacementIsIdempotent() {
        when(parts.findForUpdate("P1")).thenReturn(Optional.of(new Part("P1", new BigDecimal("0.1"), "loin", "A1", "T1")));
        service.placePart("T1", "P1");
        verifyNoInteractions(trays, events);
        verify(parts, never()).save(any());
    }
}

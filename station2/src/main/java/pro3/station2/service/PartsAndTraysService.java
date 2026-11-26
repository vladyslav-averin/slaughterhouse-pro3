package pro3.station2.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import pro3.station2.model.Part;
import pro3.station2.model.Tray;
import pro3.station2.model.PendingEvent;
import pro3.station2.repository.PartRepository;
import pro3.station2.repository.TrayRepository;
import pro3.station2.repository.PendingEventRepository;

@Service
public class PartsAndTraysService {
    private final PartRepository parts;
    private final TrayRepository trays;
    private final PendingEventRepository events;
    private final JsonMapper json;

    public PartsAndTraysService(PartRepository parts, TrayRepository trays,
                                   PendingEventRepository events, JsonMapper json) {
        this.parts = parts;
        this.trays = trays;
        this.events = events;
        this.json = json;
    }

    @Transactional
    public void addTray(Tray tray) {
        if (trays.existsById(tray.getTrayNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tray already registered");
        }
        trays.save(tray);
    }

    @Transactional
    public void addPart(Part part) {
        if (parts.existsById(part.getRegistrationNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Part already registered");
        }
        if (part.getTrayNumber() != null) {
            checkTray(part, part.getTrayNumber());
        }
        parts.save(part);
        if (part.getTrayNumber() != null) {
            events.save(new PendingEvent(json.writeValueAsString(part)));
        }
    }

    @Transactional
    public void placePart(String trayNumber, String partNumber) {
        Part part = parts.findForUpdate(partNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Part not found"));
        if (trayNumber.equals(part.getTrayNumber())) {
            return; // Repeating the same PUT does not count the part twice.
        }
        if (part.getTrayNumber() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Part already belongs to a tray");
        }
        checkTray(part, trayNumber);
        part.setTrayNumber(trayNumber);
        parts.save(part);
        events.save(new PendingEvent(json.writeValueAsString(part)));
    }

    private void checkTray(Part part, String trayNumber) {
        // Serialize changes to this tray, including registrations arriving at the same time.
        Tray tray = trays.findForUpdate(trayNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tray not found"));
        if (parts.existsByTrayNumberAndPartTypeNot(trayNumber, part.getPartType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tray contains another part type");
        }
        if (parts.getTrayWeight(trayNumber).add(part.getWeight()).compareTo(tray.getMaximumWeight()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tray maximum weight exceeded");
        }
    }

    public Part getPart(String registrationNumber) {
        return parts.findById(registrationNumber).orElse(null);
    }

    public Tray getTray(String trayNumber) {
        return trays.findById(trayNumber).orElse(null);
    }
}

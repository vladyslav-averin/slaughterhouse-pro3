package pro3.station2.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pro3.station2.model.Tray;
import pro3.station2.service.PartsAndTraysService;

@RestController
@RequestMapping("/api/v1/trays")
public class TrayController {
    private final PartsAndTraysService service;

    public TrayController(PartsAndTraysService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> addTray(@Valid @RequestBody Tray tray) {
        service.addTray(tray);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{number}")
                .buildAndExpand(tray.getTrayNumber()).encode().toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/{number}")
    public ResponseEntity<Tray> getTray(@PathVariable String number) {
        Tray tray = service.getTray(number);
        return tray == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(tray);
    }

    @PutMapping("/{trayNumber}/parts/{partNumber}")
    public ResponseEntity<Void> placePart(@PathVariable String trayNumber, @PathVariable String partNumber) {
        service.placePart(trayNumber, partNumber);
        return ResponseEntity.noContent().build();
    }
}

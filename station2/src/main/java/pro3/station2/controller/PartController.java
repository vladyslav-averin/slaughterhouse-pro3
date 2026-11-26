package pro3.station2.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pro3.station2.model.Part;
import pro3.station2.service.PartsAndTraysService;

@RestController
@RequestMapping("/api/v1/parts")
public class PartController {
    private final PartsAndTraysService service;

    public PartController(PartsAndTraysService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> addPart(@Valid @RequestBody Part part) {
        service.addPart(part);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{number}")
                .buildAndExpand(part.getRegistrationNumber()).encode().toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/{number}")
    public ResponseEntity<Part> getPart(@PathVariable String number) {
        Part part = service.getPart(number);
        return part == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(part);
    }
}

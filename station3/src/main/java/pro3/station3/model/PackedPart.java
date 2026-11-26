package pro3.station3.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

/** Values read from the physical part and tray labels at packing time. */
@Embeddable
public record PackedPart(
        @NotBlank @Column(nullable = false) String partNumber,
        @NotBlank @Column(nullable = false) String trayNumber,
        @NotBlank @Column(nullable = false) String partType) {}

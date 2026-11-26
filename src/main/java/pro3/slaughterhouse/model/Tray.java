package pro3.slaughterhouse.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.Set;

@Entity
@Table(name = "trays")
public class Tray {
    @Id
    private String trayNumber;

    @Column(nullable = false, check = @CheckConstraint(constraint = "maximum_weight > 0"))
    private double maximumWeight;

    @OneToMany(mappedBy = "tray")
    private Set<Part> parts;
}

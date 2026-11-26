package pro3.slaughterhouse.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "parts")
public class Part {
    @Id
    private String registrationNumber;

    @Column(nullable = false, check = @CheckConstraint(constraint = "weight > 0"))
    private double weight;

    @Column(nullable = false)
    private String partType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "animal_registration_number")
    private Animal animal;

    @ManyToOne
    @JoinColumn(name = "tray_number")
    private Tray tray;
}

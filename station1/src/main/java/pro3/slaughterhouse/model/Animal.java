package pro3.slaughterhouse.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Entity
@Table(name = "animals")
public class Animal {
    @Id
    @NotBlank
    private String registrationNumber;
    @Column(nullable = false)
    @NotNull
    private LocalDate arrivalDate;
    @Column(nullable = false, check = @CheckConstraint(constraint = "weight > 0"))
    @Positive
    private double weight;
    @Column(nullable = false)
    @NotBlank
    private String origin;

    // A new registration has an assigned number and a null version, so save() inserts it.
    @Version
    @JsonIgnore
    private Long version;

    public Animal() {
    }

    public Animal(String registrationNumber, LocalDate arrivalDate,
                  double weight, String origin) {
        this.registrationNumber = registrationNumber;
        this.arrivalDate = arrivalDate;
        this.weight = weight;
        this.origin = origin;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }
}
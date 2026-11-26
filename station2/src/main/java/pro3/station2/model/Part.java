package pro3.station2.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "parts")
public class Part {
    @Id
    @NotBlank
    private String registrationNumber;

    @NotNull
    @Positive
    @Digits(integer = 13, fraction = 6)
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal weight;

    @NotBlank
    @Column(nullable = false)
    private String partType;

    @NotBlank
    @Column(nullable = false)
    private String animalRegistrationNumber;

    @Pattern(regexp = ".*\\S.*", message = "must contain a tray number or be null")
    private String trayNumber;

    @Version
    @JsonIgnore
    private Long version;

    public Part() {
    }

    public Part(String registrationNumber, BigDecimal weight, String partType, String animalRegistrationNumber, String trayNumber) {
        this.registrationNumber = registrationNumber;
        this.weight = weight;
        this.partType = partType;
        this.animalRegistrationNumber = animalRegistrationNumber;
        this.trayNumber = trayNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getPartType() {
        return partType;
    }

    public void setPartType(String partType) {
        this.partType = partType;
    }

    public String getAnimalRegistrationNumber() {
        return animalRegistrationNumber;
    }

    public void setAnimalRegistrationNumber(String animalRegistrationNumber) {
        this.animalRegistrationNumber = animalRegistrationNumber;
    }

    public String getTrayNumber() {
        return trayNumber;
    }

    public void setTrayNumber(String trayNumber) {
        this.trayNumber = trayNumber;
    }
}

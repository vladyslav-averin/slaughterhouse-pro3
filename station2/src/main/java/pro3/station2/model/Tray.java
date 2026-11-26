package pro3.station2.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "trays")
public class Tray {
    @Id
    @NotBlank
    private String trayNumber;

    @NotNull
    @Positive
    @Digits(integer = 13, fraction = 6)
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal maximumWeight;

    @Version
    @JsonIgnore
    private Long version;

    public Tray() {
    }

    public Tray(String trayNumber, BigDecimal maximumWeight) {
        this.trayNumber = trayNumber;
        this.maximumWeight = maximumWeight;
    }

    public String getTrayNumber() {
        return trayNumber;
    }

    public void setTrayNumber(String trayNumber) {
        this.trayNumber = trayNumber;
    }

    public BigDecimal getMaximumWeight() {
        return maximumWeight;
    }

    public void setMaximumWeight(BigDecimal maximumWeight) {
        this.maximumWeight = maximumWeight;
    }
}

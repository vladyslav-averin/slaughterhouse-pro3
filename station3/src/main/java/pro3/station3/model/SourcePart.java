package pro3.station3.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Immutable cutting record received once the part has a source tray. */
@Entity
@Table(name = "source_parts")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SourcePart {
    @Id
    private String registrationNumber;
    @Column(nullable = false)
    private String animalRegistrationNumber;
    @Column(nullable = false)
    private String trayNumber;

    public String getRegistrationNumber() { return registrationNumber; }
    public String getAnimalRegistrationNumber() { return animalRegistrationNumber; }
    public String getTrayNumber() { return trayNumber; }

    public void setRegistrationNumber(String value) { registrationNumber = value; }
    public void setAnimalRegistrationNumber(String value) { animalRegistrationNumber = value; }
    public void setTrayNumber(String value) { trayNumber = value; }
}

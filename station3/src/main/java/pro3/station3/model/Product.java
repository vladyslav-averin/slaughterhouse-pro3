package pro3.station3.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {
    public enum Type { SAME_TYPE, HALF_ANIMAL }

    @Id @NotBlank
    private String registrationNumber;

    @NotNull @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Type productType;

    @NotEmpty @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "packed_parts", joinColumns = @JoinColumn(name = "product_number"),
            uniqueConstraints = @UniqueConstraint(columnNames = "part_number"))
    private List<@NotNull @Valid PackedPart> parts;

    @Version @JsonIgnore
    private Long version;

    public Product() {}

    public Product(String registrationNumber, Type productType, List<PackedPart> parts) {
        this.registrationNumber = registrationNumber;
        this.productType = productType;
        this.parts = parts;
    }

    public String getRegistrationNumber() { return registrationNumber; }
    public Type getProductType() { return productType; }
    public List<PackedPart> getParts() { return parts; }
}

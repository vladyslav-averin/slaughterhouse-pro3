package pro3.slaughterhouse.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.Set;

@Entity
@Table(name = "products")
public class Product {
    @Id
    private String registrationNumber;

    @Column(nullable = false)
    private String productType;

    @ManyToMany
    @JoinTable(name = "product_trays",
            joinColumns = @JoinColumn(name = "product_registration_number"),
            inverseJoinColumns = @JoinColumn(name = "tray_number"))
    private Set<Tray> trays;
}

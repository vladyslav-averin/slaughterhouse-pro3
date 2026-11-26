package pro3.slaughterhouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pro3.slaughterhouse.model.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {
    @Query("""
            select distinct part.animal.registrationNumber
            from Product product join product.trays tray join tray.parts part
            where product.registrationNumber = :productNumber
            order by part.animal.registrationNumber
            """)
    List<String> findAnimalsForProduct(String productNumber);

    @Query("""
            select distinct product.registrationNumber
            from Product product join product.trays tray join tray.parts part
            where part.animal.registrationNumber = :animalNumber
            order by product.registrationNumber
            """)
    List<String> findProductsForAnimal(String animalNumber);
}

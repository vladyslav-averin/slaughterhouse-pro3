package pro3.station3.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pro3.station3.model.Product;

public interface ProductRepository extends JpaRepository<Product, String> {
    @Query("""
            select distinct s.animalRegistrationNumber
            from Product p join p.parts item, SourcePart s
            where p.registrationNumber = :productNumber and item.partNumber = s.registrationNumber
            order by s.animalRegistrationNumber
            """)
    List<String> findAnimalsForProduct(String productNumber);

    @Query("""
            select distinct p.registrationNumber
            from Product p join p.parts item, SourcePart s
            where s.animalRegistrationNumber = :animalNumber and item.partNumber = s.registrationNumber
            order by p.registrationNumber
            """)
    List<String> findProductsForAnimal(String animalNumber);

    @Query("""
            select distinct p.registrationNumber
            from Product p join p.parts item, SourcePart s
            where s.animalRegistrationNumber = :animalNumber and item.trayNumber = s.trayNumber
            order by p.registrationNumber
            """)
    List<String> findRecallProductsForAnimal(String animalNumber);
}

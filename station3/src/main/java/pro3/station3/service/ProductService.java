package pro3.station3.service;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pro3.station3.model.PackedPart;
import pro3.station3.model.Product;
import pro3.station3.repository.ProductRepository;

@Service
public class ProductService {
    // The case leaves the recipe open. This simulation uses one ham and one loin.
    private static final Set<String> HALF_ANIMAL_TYPES = Set.of("ham", "loin");
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public void addProduct(Product product) {
        var parts = product.getParts();
        var types = parts.stream().map(PackedPart::partType).collect(Collectors.toSet());
        boolean matchesRecipe = switch (product.getProductType()) {
            case SAME_TYPE -> types.size() == 1;
            case HALF_ANIMAL -> types.equals(HALF_ANIMAL_TYPES) && parts.size() == HALF_ANIMAL_TYPES.size();
        };
        if (!matchesRecipe) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Part types do not match the product recipe");
        }
        // The product ID and the unique part number in packed_parts also cover concurrent requests.
        products.save(product);
    }

    public Product getProduct(String registrationNumber) {
        return products.findById(registrationNumber).orElse(null);
    }
}

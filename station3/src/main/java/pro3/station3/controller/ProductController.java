package pro3.station3.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pro3.station3.model.Product;
import pro3.station3.service.ProductService;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> addProduct(@Valid @RequestBody Product product) {
        service.addProduct(product);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{number}")
                .buildAndExpand(product.getRegistrationNumber()).encode().toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/{number}")
    public ResponseEntity<Product> getProduct(@PathVariable String number) {
        Product product = service.getProduct(number);
        return product == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(product);
    }
}

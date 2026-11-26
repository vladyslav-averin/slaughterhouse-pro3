package pro3.slaughterhouse.service;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.dao.DataAccessException;
import org.springframework.grpc.server.service.GrpcService;
import pro3.slaughterhouse.grpc.GetAnimalsForProductRequest;
import pro3.slaughterhouse.grpc.GetAnimalsForProductResponse;
import pro3.slaughterhouse.grpc.GetProductsForAnimalRequest;
import pro3.slaughterhouse.grpc.GetProductsForAnimalResponse;
import pro3.slaughterhouse.grpc.TraceabilityServiceGrpc;
import pro3.slaughterhouse.repository.ProductRepository;

@GrpcService
public class GrpcTraceabilityServer
        extends TraceabilityServiceGrpc.TraceabilityServiceImplBase {

    private final ProductRepository products;

    public GrpcTraceabilityServer(ProductRepository products) {
        this.products = products;
    }

    @Override
    public void getAnimalsForProduct(
            GetAnimalsForProductRequest request,
            StreamObserver<GetAnimalsForProductResponse> responseObserver) {

        String productNumber = request.getProductRegistrationNumber();

        if (productNumber.isBlank()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Product registration number is required")
                            .asRuntimeException()
            );
            return;
        }

        try {
            var animals = products.findAnimalsForProduct(productNumber);

            var response = GetAnimalsForProductResponse.newBuilder()
                    .addAllAnimalRegistrationNumbers(animals)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (DataAccessException exception) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Could not read traceability data")
                            .withCause(exception)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void getProductsForAnimal(
            GetProductsForAnimalRequest request,
            StreamObserver<GetProductsForAnimalResponse> responseObserver) {

        String animalNumber = request.getAnimalRegistrationNumber();

        if (animalNumber.isBlank()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Animal registration number is required")
                            .asRuntimeException()
            );
            return;
        }

        try {
            var productNumbers = products.findProductsForAnimal(animalNumber);

            var response = GetProductsForAnimalResponse.newBuilder()
                    .addAllProductRegistrationNumbers(productNumbers)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (DataAccessException exception) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Could not read traceability data")
                            .withCause(exception)
                            .asRuntimeException()
            );
        }
    }
}

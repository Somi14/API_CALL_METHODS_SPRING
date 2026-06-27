package OrderService;

@FeignClient(name="payment-service", path="/api/v1/payments")
public interface FeignClient {

    @Postmapping("/{orderId}")
    public ResponseEntity<String> makePayment(@PathVariable Integer orderId);
}

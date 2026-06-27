package OrderService;


@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderServiceClass orderServiceClass;

    public OrderController(OrderServiceClass orderServiceClass) {
        this.orderServiceClass = orderServiceClass;
    }


    @PostMapping
    public ResponseEnity<Order> createOrder(Order order)
    {
        retun ResponseEntity.ok(orderServiceClass.createOrder(order));
    }

}

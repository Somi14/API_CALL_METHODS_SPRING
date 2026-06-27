package OrderService;

@Service
public class OrderServiceClass {

  private final OrderRepo orderRepo;
  private final FeignClient feignClient;

    public OrderServiceClass(OrderRepo orderRepo, FeignClient feignClient) {
        this.orderRepo = orderRepo;
        this.feignClient = feignClient;
    }


    @Transactional
    @CircuitBreaker(name="payment-service", fallbackMethod="fallbackPaymentService")
    public Order createOrder(Order order)
    {
       List<OrderItems> orderItemsList=order.getorderItemsList();

       for(item: orderItemsList)
       {
           if(inventory.checkStock(item)<item.getQuantity())
           {
               throw new RuntimeException("Items not in Stock.");
           }
       }

       order.setPaymentStatus("pending");
       //save order in the db
        orderRepo.save(order);

       //make payment service call
       feignClient.makePayment(order.getOrderId);

       //update payment status
        order.setPaymentStatus("completed");
        orderRepo.save(order);

        return order;

    }

    public Order fallbackPaymentService(Order order, Throwable ex)
    {
      order.setPaymentStatus("failed");
      orderRepo.save(order);
      throw new RuntimeException("Payment Service failed");
    }
}

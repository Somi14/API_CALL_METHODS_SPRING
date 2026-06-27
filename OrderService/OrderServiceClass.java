package OrderService;

import java.util.List;

import static jdk.internal.org.jline.reader.impl.LineReaderImpl.CompletionType.List;

@Service
public class OrderServiceClass {

  private final OrderRepo orderRepo;
  private final FeignClient feignClient;

    public OrderServiceClass(OrderRepo orderRepo, FeignClient feignClient) {
        this.orderRepo = orderRepo;
        this.feignClient = feignClient;
    }


//Transactional will not work in this case becaus two diff services are involved, if things only
// involved orderservice no problem but here we are calling payment service as well in between, which cannot be rollback. For that we use "SAGA".
    @Transactional
    @CircuitBreaker(name="payment-service", fallbackMethod="fallbackPaymentService")
    public Order placeOrder(Order order)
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

        feignClient.inventoryReduceItem(List <Item>);

        return order;

    }

    public Order fallbackPaymentService(Order order, Throwable ex)
    {
      order.setPaymentStatus("failed");
      orderRepo.save(order);
      throw new RuntimeException("Payment Service failed");
    }


    //SAGA
    public Order placeOrderSaga(Order order)
    {
        boolean paymentDone = false; //flags to check if service is even called or not?
        boolean inventoryDone = false;

        try {
            orderRepo.save(order);

            feignClient.makePayment(order.getOrderId());
            paymentDone = true;

            feignClient.inventoryReduceItem(order.getOrderItems());
            inventoryDone = true;

            order.setPaymentStatus("completed");
            return orderRepo.save(order);

        } catch(Exception ex) {

            if(inventoryDone) {
                feignClient.restoreInventory(order.getOrderItems());
            }

            if(paymentDone) {
                feignClient.reversePayment(order.getOrderId());
            }

            order.setStatus("CANCELLED");
            orderRepo.save(order);

            throw ex;
        }
    }
}

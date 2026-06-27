package AccountingService;

@FeignClient(name="account-service")
public interface UserClientInterface {

  @Getmapping("/accounts/{clientId}")
  AccountModal getAccountDetails(@Pathvariable int clientId);

  @PutMapping("/accounts/create")
  AccountModal createAccount(@RequestBody AccountModal account);

  @DeleteMapping("/accounts/{accountNo}")
  ResponseEntity<String> deleteAccount(@PathVariable int accountNo);
}

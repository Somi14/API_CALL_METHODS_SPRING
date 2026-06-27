package AccountingService;

@Service
public class AccountService {
    UserClientInterface userClientInterface;

    public AccountModal getAccountDetailsByClientID(int clientId)
    {
       return userClientInterface.getAccountDetails(clientId);
    }

    public AccountModal createAccount(AccountModal account){

         return userClientInterface.createAccount(account);
    }

    public ResponseEntity<String> deleteAccount(int accountNo)
    {
        return userClientInterface.deleteAccount(accountNo);
    }
}

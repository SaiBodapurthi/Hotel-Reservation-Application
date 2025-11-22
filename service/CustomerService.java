package service;
import model.Customer;
import java.util.*;

public class CustomerService {
    private static Map<String,Customer> allCustomers =  new HashMap<>();
    private static CustomerService customerService = new CustomerService();
    private CustomerService(){}

    public static CustomerService getInstance(){
        return customerService;
    }

    public void addCustomer(String email, String firstName, String lastName){
        Customer customer =new Customer(firstName,lastName,email);
        allCustomers.put(email,customer);
    }

    public Customer getCustomer(String customerEmail){
        return allCustomers.get(customerEmail);
    }

    public Collection<Customer> getAllCustomers(){
        return allCustomers.values();
    }
}

package lexicon.se.dao;


import lexicon.se.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerDAO {
    Customer save(Customer customer); // Saves a new customer

    Optional<Customer> findById(int customerId); // Finds customer by ID

    Optional<Customer> findByEmail(String email); // Finds customer by email

    List<Customer> findAll(); // Returns all customers

    boolean update(Customer customer); // Updates customer details

    boolean delete(int customerId); // Deletes a customer

}

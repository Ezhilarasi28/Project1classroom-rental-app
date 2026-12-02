package lexicon.se.dao;
import lexicon.se.model.UserAccount;

import java.util.List;
import java.util.Optional;

public interface UserAccountDAO { UserAccount save(UserAccount userAccount); // Registers a new user

    Optional<UserAccount> findById(int userId); // Finds user by ID

    Optional<UserAccount> findByEmail(String email); // Finds user by email

    List<UserAccount> findByCustomerId(int customerId); // Finds users of a customer

    List<UserAccount> findAll(); // Returns all user accounts

    boolean update(UserAccount userAccount); // Updates user details

    boolean delete(int userId); // Deletes a user account
}
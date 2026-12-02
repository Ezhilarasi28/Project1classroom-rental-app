package lexicon.se.model;

public class UserAccount {
    private int userId; // Stores the unique user ID
    private Customer customer; // Links the user to a customer
    private Role role; // Stores the user's role
    private String fullName; // Stores the user's full name
    private String email; // Stores the login email
    private String passwordHash; // Stores the protected password hash

    public UserAccount() { // Creates an empty user account
    }

    // Creates a new user account before saving to the database
    public UserAccount(Customer customer, Role role,
                       String fullName, String email,
                       String passwordHash) {

        this.customer = customer;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // Creates an existing user account from the database
    public UserAccount(int userId, Customer customer,
                       Role role, String fullName,
                       String email, String passwordHash) {

        this(customer, role, fullName, email, passwordHash);
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

}

package lexicon.se.model;
import lexicon.se.enums.CustomerType; // uses the customer types defined in my enum

public class Customer {

    private int customerId; //stores the unique customer ID
    private CustomerType customerType; // Stores individual or corporate type
    private String name;//stores customers name
    private String email;//stores customers email
    private String phone; //stores customers phone number
    private String organisationName;

    public Customer()// allows to create an empty customer object
    {
    }


    public Customer(CustomerType customerType, String name, String email, String phone, String organisationName) {
        this.customerType = customerType;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.organisationName = organisationName;
    }
    //used to create a customer object with an existing database ID
    public Customer(int customerId, CustomerType customerType, String name, String email, String phone, String organisationName)
    {
        this.customerType = customerType;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.organisationName = organisationName;
        this.customerId = customerId;
    }

    public int getCustomerId() { //Returns the customer ID
        return customerId;
    }
    public void setCustomerId(int customerId) {//updates the customer ID
        this.customerId = customerId;
    }
    public CustomerType getCustomerType() { //Returns the customer type
        return customerType;
    }
    public void setCustomerType(CustomerType customerType) { //updates the customer type
        this.customerType = customerType;
    }
    public String getName() { //returns the customer name
        return name;
    }
    public void setName(String name) {//updates the customer name
        this.name = name;
    }
    public String getEmail() {//returns the customer email
        return email;

    }
    public void setEmail(String email) { //updates the customer email
        this.email = email;
    }
    public String getPhone() { //returns the phone number
        return phone;
    }
    public void setPhone(String phone) { // updates the phone number
        this.phone = phone;
    }
    public String getOrganisationName() { //returns comapany name
        return organisationName;
    }
    public void setOrganisationName(String organisationName) {// updates the comapany name
        this.organisationName = organisationName;
    }

}



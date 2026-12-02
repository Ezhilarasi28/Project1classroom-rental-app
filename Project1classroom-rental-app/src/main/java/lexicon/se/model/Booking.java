package lexicon.se.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {

    private int bookingId; // Stores the unique booking ID
    private Customer customer; // Stores the customer who makes the booking
    private UserAccount userAccount;
    private Classroom classroom; // Stores the selected classroom
    private LocalDate bookingDate; // Stores the booking date
    private LocalTime startTime; // Stores the booking start time
    private LocalTime endTime; // Stores the booking end time
    private String comments; // Stores optional special requirements

    public Booking() { // Creates an empty booking object
    }


    // Creates a new booking before saving to the database
    public Booking(Customer customer, UserAccount userAccount,
                   Classroom classroom, LocalDate bookingDate,
                   LocalTime startTime, LocalTime endTime,
                   String comments) {

        this.customer = customer;
        this.userAccount = userAccount;
        this.classroom = classroom;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.comments = comments;
    }

    // Creates an existing booking from the database
    public Booking(int bookingId, Customer customer,
                   UserAccount userAccount, Classroom classroom,
                   LocalDate bookingDate, LocalTime startTime,
                   LocalTime endTime, String comments) {

        this(customer, userAccount, classroom, bookingDate,
                startTime, endTime, comments);

        this.bookingId = bookingId;
    }

    // Getters and setters

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(UserAccount userAccount) {
        this.userAccount = userAccount;
    }

    public Classroom getClassroom() {
        return classroom;
    }

    public void setClassroom(Classroom classroom) {
        this.classroom = classroom;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
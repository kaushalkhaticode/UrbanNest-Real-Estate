package com.urbannest.realestate.models;

/**
 * Plain customer values used only in memory. The database stores the sensitive fields encrypted.
 * {@link #toString()} deliberately omits personal information.
 */
public class Customer {

    private long id = -1L;
    private String fullName = "";
    private String phone = "";
    private String address = "";
    private String email = "";
    private String licenceNumber = "";
    private String registrationState = "";
    private String dateOfBirth = "";
    private String registrationDate = "";

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public String getRegistrationState() {
        return registrationState;
    }

    public void setRegistrationState(String registrationState) {
        this.registrationState = registrationState;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    public void clearSensitive() {
        fullName = "";
        phone = "";
        address = "";
        email = "";
        licenceNumber = "";
        registrationState = "";
        dateOfBirth = "";
        registrationDate = "";
    }

    @Override
    public String toString() {
        return "Customer{id=" + id + "}";
    }
}

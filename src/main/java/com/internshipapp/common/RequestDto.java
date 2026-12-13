package com.internshipapp.common;

import com.internshipapp.entities.Request;

/*************************
 *Purpose of DTO Pattern:
 * 1.Data Transfer: Moves data between layers (Database → Business Logic → UI)
 * 2. Decoupling: Separates database entities from API/UI models
 * 3. Security: Controls what data gets exposed (avoid exposing sensitive fields)
 * 4. Customization: Combine data from multiple entities into one object
 * NOTE: Not all fields need to be used
 ************************/
public class RequestDto {
    private Long id;
    private String companyName;
    private String companyEmail;
    private String hqAddress;
    private String phoneNumber;
    private String password;
    private String token;
    private String status;

    /*************************
     *        Constructors
     *  - we have more type of constructors
     *  - adjust params as needed
     *  - NOTE : constructors called based on feature
     ************************/
    /****************************************************************
     *               PERFORMANCE NOTES
     *  - Lazy relationships should not be initialized in constructors
     *   - Consider using factory methods for complex object creation
     **************************************************************/
    // Constructors
    public RequestDto() {}

    // For String status (to be used by servlet)
    public RequestDto(Long id, String companyName, String companyEmail,
                      String hqAddress, String phoneNumber, String password,
                      String token, String status) {
        this.id = id;
        this.companyName = companyName;
        this.companyEmail = companyEmail;
        this.hqAddress = hqAddress;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.token = token;
        this.status = status;
    }

    // For ENUM status (to be used by bean)
    public RequestDto(Long id, String companyName, String companyEmail,
                      String hqAddress, String phoneNumber, String password,
                      String token, Request.RequestStatus status) {
        this(id, companyName, companyEmail, hqAddress, phoneNumber, password, token,
                status != null ? status.name() : null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getHqAddress() {
        return hqAddress;
    }

    public void setHqAddress(String hqAddress) {
        this.hqAddress = hqAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

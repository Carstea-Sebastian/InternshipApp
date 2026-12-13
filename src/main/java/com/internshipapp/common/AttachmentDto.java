package com.internshipapp.common;

import java.io.Serializable;

/*************************
 *Purpose of DTO Pattern:
 * 1.Data Transfer: Moves data between layers (Database → Business Logic → UI)
 * 2. Decoupling: Separates database entities from API/UI models
 * 3. Security: Controls what data gets exposed (avoid exposing sensitive fields)
 * 4. Customization: Combine data from multiple entities into one object
 * NOTE: Not all fields need to be used
 ************************/
public class AttachmentDto implements Serializable {
    private Long id;
    private byte[] cv;
    private String cvFileName;
    private String cvContentType;
    private Boolean isCvAvailable;
    private byte[] profilePic;
    private Boolean isProfilePicAvailable;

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
    public AttachmentDto(Long id, boolean isCvAvailable, boolean isProfilePicAvailable) {
        this.id = id;
        this.isCvAvailable = isCvAvailable;
        this.isProfilePicAvailable = isProfilePicAvailable;
        this.cv = null;
        this.profilePic = null;
    }

    public AttachmentDto(Long id, byte[] cv, String cvFileName, String cvContentType, Boolean isCvAvailable, byte[] profilePic, Boolean isProfilePicAvailable) {
        this.id = id;
        this.cv = cv;
        this.cvFileName = cvFileName;
        this.cvContentType = cvContentType;
        this.isCvAvailable = isCvAvailable;
        this.profilePic = profilePic;
        this.isProfilePicAvailable = isProfilePicAvailable;
    }

    public AttachmentDto(Long id, byte[] cv, byte[] profilePic) {
        this.id = id;
        this.cv = cv;
        this.profilePic = profilePic;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) { this.id = id; }

    public byte[] getCv() {
        return cv;
    }

    public void setCv(byte[] cv) { this.cv = cv; }

    public String getCvFileName() {
        return cvFileName;
    }

    public void setCvFileName(String cvFileName) { this.cvFileName = cvFileName; }

    public String getCvContentType() {
        return cvContentType;
    }

    public void setCvContentType(String cvContentType) { this.cvContentType = cvContentType; }

    public Boolean isCvAvailable() {
        return isCvAvailable;
    }

    public void setIsCvAvailable(Boolean isCvAvailable) { this.isCvAvailable = isCvAvailable; }

    public byte[] getProfilePic() {
        return profilePic;
    }

    public void setProfilePic(byte[] profilePic) { this.profilePic = profilePic; }

    public Boolean isProfilePicAvailable() {
        return isProfilePicAvailable;
    }

    public void setIsProfilePicAvailable(Boolean isProfilePicAvailable) { this.isProfilePicAvailable = isProfilePicAvailable; }
}
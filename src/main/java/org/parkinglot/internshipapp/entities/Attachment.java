package org.parkinglot.internshipapp.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "attachment")

/************************
 *      FORMAT
 *      1. Ids
 *      2. Relationships (FKs)
 *      3. Columns
 *      4. Constructor
 *      5. Getter & Setter
 ************************/
/*************************
 *      Notes:
 *      1. Long for Ids
 *      2. Length on varchar is def 255
 ************************/
public class Attachment {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Lob
    @Column(name = "cv", length = 10000000)
    private byte[] cv;

    @Column(name = "cv_file_name")
    private String cvFileName;

    @Column(name = "cv_content_type")
    private String cvContentType;

    @Column(name = "has_cv")
    private Boolean hasCv = false;

    @Lob
    @Column(name = "profile_pic", length = 5000000)
    private byte[] profilePic;

    @Column(name = "has_profile_pic")
    private Boolean hasProfilePic = false;

    public Attachment() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public byte[] getCv() { return cv; }

    public void setCv(byte[] cv) { this.cv = cv; }

    public String getCvFileName() {
        return cvFileName;
    }

    public void setCvFileName(String cvFileName) {
        this.cvFileName = cvFileName;
    }

    public String getCvContentType() {
        return cvContentType;
    }

    public void setCvContentType(String cvContentType) {
        this.cvContentType = cvContentType;
    }

    public byte[] getProfilePic() {
        return profilePic;
    }

    public void setProfilePic(byte[] profilePic) {
        this.profilePic = profilePic;
    }

    public Boolean hasCv() {
        return hasCv != null && hasCv;
    }

    public void setHasCv(Boolean hasCv) {
        this.hasCv = hasCv;
    }

    public Boolean hasProfilePic() {
        return hasProfilePic != null && hasProfilePic;
    }

    public void setHasProfilePic(Boolean hasProfilePic) {
        this.hasProfilePic = hasProfilePic;
    }
}
package org.parkinglot.internshipapp.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "Approval")

/************************
 *      FORMAT
 *      1. Id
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
public class Approval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private Request request;

    // Constructors
    public Approval() {}

    public Approval(Long id, Request request) {
        this.id = id;
        this.request = request;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Request getRequest() {
        return request;
    }

    public void setRequest(Request request) {
        this.request = request;
    }

}
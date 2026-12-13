package com.internshipapp.ejb;

import com.internshipapp.common.RequestDto;
import com.internshipapp.entities.Request;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/*******************************************************************
 *      Format of the Bean
 *      1. User proper java EE annotations
 *      2. Declare one log + entityManager
 *      3. Functions which involve calling DTO's
 *      4. CRUD Operations / Other SQL Statement Execution functions
 *      NOTE:  Follow consistent naming conventions and code organization
 *******************************************************************/
@Stateless
public class RequestBean {
    private static final Logger LOG = Logger.getLogger(RequestBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    /*******************************************************
     *  Implement conversion methods between entities and DTOs
     *  Write specific sentence about what each function does
     *  Copy function example is standard
     **********************************************************/

    public List<RequestDto> copyRequestsToDto(List<Request> requests) {
        List<RequestDto> dtos = new ArrayList<>();
        for (Request request : requests) {
            RequestDto dto = new RequestDto(
                    request.getId(),
                    request.getCompanyName(),
                    request.getCompanyEmail(),
                    request.getHqAddress(),
                    request.getPhoneNumber(),
                    request.getPassword(),
                    request.getToken(),
                    request.getStatus()
            );
            dtos.add(dto);
        }
        return dtos;
    }

    public RequestDto createRequest(RequestDto requestDto) {
        LOG.info("createRequest: " + requestDto.getCompanyName());

        try {
            // Convert DTO to entity
            Request requestEntity = new Request();
            requestEntity.setCompanyName(requestDto.getCompanyName());
            requestEntity.setCompanyEmail(requestDto.getCompanyEmail());
            requestEntity.setHqAddress(requestDto.getHqAddress());
            requestEntity.setPhoneNumber(requestDto.getPhoneNumber());
            requestEntity.setPassword(requestDto.getPassword());
            requestEntity.setToken(requestDto.getToken());

            // Set status from string to enum
            if (requestDto.getStatus() != null) {
                try {
                    Request.RequestStatus status = Request.RequestStatus.valueOf(
                            requestDto.getStatus().toLowerCase()
                    );
                    requestEntity.setStatus(status);
                } catch (IllegalArgumentException e) {
                    // Default to pending if status is invalid
                    requestEntity.setStatus(Request.RequestStatus.pending);
                }
            } else {
                requestEntity.setStatus(Request.RequestStatus.pending);
            }

            // Save to database
            entityManager.persist(requestEntity);
            entityManager.flush();

            requestDto.setId(requestEntity.getId());
            return requestDto;

        } catch (Exception ex) {
            LOG.severe("Error creating request: " + ex.getMessage());
            throw ex;
        }
    }

    public List<RequestDto> getPendingRequests() {
        LOG.info("getPendingRequests");
        try {
            TypedQuery<Request> query = entityManager.createQuery(
                    "SELECT r FROM Request r WHERE r.status = com.internshipapp.entities.Request.RequestStatus.pending ORDER BY r.id",
                    Request.class
            );
            List<Request> requests = query.getResultList();
            return copyRequestsToDto(requests);
        } catch (Exception ex) {
            LOG.severe("Error getting pending requests: " + ex.getMessage());
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }
}


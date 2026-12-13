package com.internshipapp.ejb;

import com.internshipapp.common.InternshipApplicationDto;
import com.internshipapp.common.InternshipPositionDto;
import com.internshipapp.entities.CompanyInfo;
import com.internshipapp.entities.InternshipApplication;
import com.internshipapp.entities.InternshipPosition;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/*******************************************************************
 *      Format of the Bean
 *      1. User proper java EE annotations
 *      2. Declare one log + entityManager
 *      3. Functions which involve calling DTO's
 *      4. CRUD Operations / Other SQL Statement Execution functions
 *      NOTE:  Follow consistent naming conventions and code organization
 *******************************************************************/

@Stateless
public class InternshipPositionBean {
    private static final Logger LOG = Logger.getLogger(InternshipPositionBean.class.getName());

    @PersistenceContext(unitName = "default")
    EntityManager entityManager;
    /*******************************************************
     *  Implement conversion methods between entities and DTOs
     *  Write specific sentence about what each function does
     *  Copy function example is standard
     **********************************************************/
    public InternshipPositionDto copyPositionToDto(InternshipPosition position) {
        if (position == null) return null;

        Long id = position.getId();

        // Use the direct counts from the entity instead of separate database calls
        Integer applicationsCount = position.getApplicationsCount();
        Integer acceptedCount = position.getAcceptedCount();
        Integer maxSpots = position.getMaxSpots();

        // Logic for available spots
        Integer availableSpots = Math.max(0, maxSpots - (acceptedCount != null ? acceptedCount : 0));

        // Convert Date to LocalDateTime
        LocalDateTime deadline = position.getDeadline() != null ?
                LocalDateTime.ofInstant(position.getDeadline().toInstant(),
                        java.time.ZoneId.systemDefault()) : null;

        // Calculate active status based on deadline
        Boolean isActive = deadline != null ?
                deadline.isAfter(LocalDateTime.now()) : false;

        // New Fields from your Entity
        String status = position.getStatus() != null ? position.getStatus().name() : "Pending";
        Date datePosted = position.getDatePosted();

        // Map to the full constructor we just updated in the DTO
        return new InternshipPositionDto(
                id,
                position.getCompany() != null ? position.getCompany().getId() : null,
                position.getCompany() != null ? position.getCompany().getName() : null,
                position.getTitle(),
                position.getDescription(),
                position.getRequirements(),
                deadline,
                maxSpots,
                acceptedCount,      // REPLACED filledSpots
                applicationsCount,
                isActive,
                availableSpots,
                status,             // NEW
                datePosted          // NEW
        );
    }

    public List<InternshipPositionDto> copyPositionsToDto(List<InternshipPosition> positions) {
        List<InternshipPositionDto> dtos = new ArrayList<>();
        for (InternshipPosition position : positions) {
            dtos.add(copyPositionToDto(position));
        }
        return dtos;
    }

    // Get filled spots for a position is NOT needed, we have an acceptedCount field now.

    // Get total applications for a position
    private Integer getApplicationsCountForPosition(Long positionId) {
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                    "SELECT COUNT(a) FROM InternshipApplication a " +
                            "WHERE a.internshipPosition.id = :positionId",
                    Long.class
            );
            query.setParameter("positionId", positionId);
            Long count = query.getSingleResult();
            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            LOG.warning("Error getting applications count for position " + positionId + ": " + e.getMessage());
            return 0;
        }
    }

    public List<InternshipPositionDto> findByCompanyId(Long companyId) {
        LOG.info("Finding position DTOs for Company ID: " + companyId);
        try {
            // 1. Fetch Entities
            TypedQuery<InternshipPosition> query = entityManager.createQuery(
                    "SELECT p FROM InternshipPosition p WHERE p.company.id = :companyId",
                    InternshipPosition.class
            );
            query.setParameter("companyId", companyId);
            List<InternshipPosition> entities = query.getResultList();

            // 2. Convert to DTOs
            List<InternshipPositionDto> dtos = new ArrayList<>();
            for (InternshipPosition entity : entities) {
                dtos.add(copyPositionToDto(entity));
            }
            return dtos;

        } catch (Exception ex) {
            LOG.warning("Error finding positions: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    public List<InternshipApplicationDto> getApplicantsForPosition(Long positionId) {
        try {
            // Use JOIN FETCH to get the StudentInfo entity immediately with the Application
            TypedQuery<InternshipApplication> query = entityManager.createQuery(
                    "SELECT a FROM InternshipApplication a " +
                            "JOIN FETCH a.student " +
                            "WHERE a.internshipPosition.id = :pid",
                    InternshipApplication.class
            );
            query.setParameter("pid", positionId);
            List<InternshipApplication> results = query.getResultList();

            List<InternshipApplicationDto> dtos = new ArrayList<>();
            for (InternshipApplication app : results) {
                // Check for null student just in case of DB integrity issues
                String fullName = "Unknown Student";
                if (app.getStudent() != null) {
                    fullName = app.getStudent().getFirstName() + " " + app.getStudent().getLastName();
                }

                dtos.add(new InternshipApplicationDto(
                        app.getId(),
                        app.getStudent() != null ? app.getStudent().getId() : null,
                        fullName,
                        app.getStatus() != null ? app.getStatus().name() : "Pending",
                        app.getAppliedAt()
                ));
            }
            return dtos;
        } catch (Exception e) {
            System.err.println("Error fetching applicants: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get all internship positions
    public List<InternshipPositionDto> findAllPositions() {
        LOG.info("findAllPositions");
        try {
            TypedQuery<InternshipPosition> query = entityManager.createQuery(
                    "SELECT p FROM InternshipPosition p LEFT JOIN FETCH p.company ORDER BY p.deadline",
                    InternshipPosition.class
            );
            List<InternshipPosition> positions = query.getResultList();
            return copyPositionsToDto(positions);
        } catch (Exception ex) {
            LOG.severe("Error in findAllPositions: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }

    // Count total positions
    public long countAllPositions() {
        LOG.info("countAllPositions");
        try {
            TypedQuery<Long> query = entityManager.createQuery(
                    "SELECT COUNT(p) FROM InternshipPosition p", Long.class
            );
            return query.getSingleResult();
        } catch (Exception ex) {
            LOG.severe("Error in countAllPositions: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }

    public InternshipPositionDto findPositionById(Long positionId) {
        LOG.info("findById: " + positionId);
        try {
            InternshipPosition position = entityManager.find(InternshipPosition.class, positionId);
            return copyPositionToDto(position);
        } catch (Exception ex) {
            LOG.severe("Error in findById: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }

    public void createPosition(Long companyId, String title, String description,
                               String requirements, Date deadline, Integer maxSpots, String status) {
        LOG.info("createPosition with status: " + status);
        try {
            // Verify company exists
            CompanyInfo company = entityManager.find(CompanyInfo.class, companyId);
            if (company == null) {
                throw new IllegalArgumentException("Company not found with ID: " + companyId);
            }

            // Create new position
            InternshipPosition position = new InternshipPosition();
            position.setCompany(company);
            position.setTitle(title);
            position.setDescription(description);
            position.setRequirements(requirements);
            position.setDeadline(deadline);
            position.setMaxSpots(maxSpots);

            // Set initial status (Open for Faculty, Pending for Company)
            position.setStatus(InternshipPosition.PositionStatus.valueOf(status));

            // Persist
            entityManager.persist(position);
            entityManager.flush(); // Get the generated ID
            entityManager.refresh(position);

            LOG.info("Created position with ID: " + position.getId());

        } catch (Exception ex) {
            LOG.severe("Error in createPosition: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }

    public List<InternshipPositionDto> findPendingPositions() {
        LOG.info("findPendingPositions");
        try {
            List<InternshipPosition> pending = entityManager.createQuery(
                            "SELECT p FROM InternshipPosition p WHERE p.status = :status", InternshipPosition.class)
                    .setParameter("status", InternshipPosition.PositionStatus.Pending)
                    .getResultList();

            return pending.stream().map(this::copyPositionToDto).collect(Collectors.toList());
        } catch (Exception ex) {
            LOG.severe("Error in findPendingPositions: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }

    // Update position status (e.g. Pending -> Open)
    public void updateStatus(Long positionId, String status) {
        LOG.info("updateStatus: " + positionId + " to " + status);
        try {
            InternshipPosition position = entityManager.find(InternshipPosition.class, positionId);
            if (position == null) {
                throw new IllegalArgumentException("Position not found with ID: " + positionId);
            }

            // Using Enum valueOf to convert the String status to the Entity's Enum type
            position.setStatus(InternshipPosition.PositionStatus.valueOf(status));

            entityManager.merge(position);
            LOG.info("Updated status for position: " + positionId);

        } catch (Exception ex) {
            LOG.severe("Error in updateStatus: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }

    // Delete position (Reused your reference style for rejection)
    public void deletePosition(Long positionId) {
        LOG.info("deletePosition: " + positionId);
        try {
            InternshipPosition position = entityManager.find(InternshipPosition.class, positionId);
            if (position != null) {
                entityManager.remove(position);
                LOG.info("Deleted position: " + positionId);
            }
        } catch (Exception ex) {
            LOG.severe("Error in deletePosition: " + ex.getMessage());
            throw new EJBException(ex);
        }
    }
}
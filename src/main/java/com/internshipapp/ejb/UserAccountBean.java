package com.internshipapp.ejb;

import com.internshipapp.common.CompanyInfoDto;
import com.internshipapp.common.StudentInfoDto;
import com.internshipapp.common.UserAccountDto;
import com.internshipapp.entities.CompanyInfo;
import com.internshipapp.entities.Permission;
import com.internshipapp.entities.Request;
import com.internshipapp.entities.UserAccount;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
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
public class UserAccountBean {
    private static final Logger LOG = Logger.getLogger(UserAccountBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    @Inject
    private StudentInfoBean studentInfoBean;

    @Inject
    private CompanyInfoBean companyInfoBean;

    public List<UserAccountDto> copyUsersToDto(List<UserAccount> users) {
        List<UserAccountDto> dtos = new ArrayList<>();
        for (UserAccount user : users) {
            UserAccountDto userDto = new UserAccountDto(
                    user.getUserId(),
                    user.getUsername(),
                    user.getPassword(),
                    user.getEmail(),
                    user.getStudentInfo() != null ? user.getStudentInfo().getId() : null,
                    user.getStudentInfo() != null ? user.getStudentInfo().getFirstName() + " " + user.getStudentInfo().getLastName() : null,
                    user.getCompanyInfo() != null ? user.getCompanyInfo().getId() : null,
                    user.getCompanyInfo() != null ? user.getCompanyInfo().getName() : null,
                    user.getIsActive()
            );

            if (user.getStudentInfo() != null && user.getStudentInfo().getStatus() != null) {
                userDto.setStudentStatus(user.getStudentInfo().getStatus().name());
            }

            dtos.add(userDto);
        }
        return dtos;
    }

    public StudentInfoDto getStudentInfoByEmail(String email) {
        LOG.info("getStudentInfoByEmail: " + email);
        try {
            // Retrieve UserAccount, eagerly fetching studentInfo
            TypedQuery<UserAccount> query = entityManager.createQuery(
                    "SELECT u FROM UserAccount u LEFT JOIN FETCH u.studentInfo WHERE u.email = :email",
                    UserAccount.class
            );
            query.setParameter("email", email);
            UserAccount user = query.getSingleResult();

            if (user != null && user.getStudentInfo() != null) {
                return studentInfoBean.copyStudentToDto(user.getStudentInfo());
            }
            return null;
        } catch (Exception ex) {
            LOG.info("Student info not found for email: " + email + " - Error: " + ex.getMessage());
            return null;
        }
    }

    public UserAccountDto findByEmail(String email) {
        LOG.info("findByEmail: " + email);
        try {
            TypedQuery<UserAccount> query = entityManager.createQuery(
                    "SELECT u FROM UserAccount u WHERE u.email = :email", UserAccount.class);
            query.setParameter("email", email);
            UserAccount user = query.getSingleResult();

            List<UserAccount> userAsList = new ArrayList<>();
            userAsList.add(user);

            return copyUsersToDto(userAsList).get(0);
        } catch (Exception ex) {
            LOG.info("User not found with email: " + email + " - Error: " + ex.getMessage());
            return null;
        }
    }

    /**
     * Approves a request by creating a company user account
     * This is a wrapper method that combines finding the request and creating the account
     *
     * @param requestId The ID of the request to approve
     * @return true if successful, false otherwise
     */
    public boolean approveRequestAndCreateAccount(Long requestId) {
        LOG.info("Approving request and creating account for request ID: " + requestId);

        try {
            // Find the request entity
            Request request = entityManager.find(Request.class, requestId);
            if (request == null) {
                LOG.warning("Request not found with ID: " + requestId);
                return false;
            }

            // Create the company account
            boolean accountCreated = createCompanyUserFromRequest(
                    request.getCompanyName(),
                    request.getCompanyEmail(),
                    request.getPassword(),
                    request.getPhoneNumber()
            );

            if (accountCreated) {
                // Update request status to approved
                request.setStatus(Request.RequestStatus.approved);
                entityManager.merge(request);
                LOG.info("Request approved and account created successfully for: " + request.getCompanyEmail());
                return true;
            } else {
                LOG.warning("Failed to create account for request ID: " + requestId);
                return false;
            }

        } catch (Exception e) {
            LOG.severe("Error approving request: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**********************************************************************
     *  Reject Request by admin to the company so no account will be created
     **********************************************************************/
    public boolean rejectRequest(Long requestId) {
        LOG.info("Rejecting request with ID: " + requestId);

        try {
            // Find the request entity
            Request request = entityManager.find(Request.class, requestId);
            if (request == null) {
                LOG.warning("Request not found with ID: " + requestId);
                return false;
            }

            // Update request status to rejected
            request.setStatus(Request.RequestStatus.rejected);
            entityManager.merge(request);

            LOG.info("Request rejected successfully for: " + request.getCompanyEmail());
            return true;

        } catch (Exception e) {
            LOG.severe("Error rejecting request: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**************************************************************************
     * NOTE : In database password are encrypted already, remove the BCrypt prefix
     * Admin is hardcoded in the database with proper password
     ****************************************************************************/
    public boolean authenticate(String email, String password) {
        LOG.info("authenticate: " + email);

        UserAccountDto user = findByEmail(email);
        if (user == null) {
            LOG.info("User not found: " + email);
            return false;
        }

        String storedPassword = user.getPassword();

        if (storedPassword == null || storedPassword.trim().isEmpty()) {
            LOG.warning("No password stored for user: " + email);
            return false;
        }

        if (storedPassword.startsWith("$2a$")) {
            try {
                boolean match = org.mindrot.jbcrypt.BCrypt.checkpw(password, storedPassword);
                LOG.info("Login cu BCrypt pentru " + email + ": " + match);
                return match;
            } catch (Exception e) {
                LOG.severe("Eroare BCrypt la login pentru " + email + ": " + e.getMessage());
                return false;
            }
        } else {
            boolean match = password.equals(storedPassword);
            LOG.info("Login cu Plain Text pentru " + email + ": " + match);
            return match;
        }
    }

    public String getUserRoleByEmail(String email) {
        try {
            // Query for the Enum object, then call .name()
            TypedQuery<Permission.Role> query = entityManager.createQuery(
                    "SELECT p.role FROM Permission p WHERE p.user.email = :email", Permission.Role.class);
            query.setParameter("email", email);
            Permission.Role role = query.getSingleResult();
            return role.name(); // Converts Enum 'Faculty' to String "Faculty"
        } catch (Exception ex) {
            LOG.warning("Database role check failed: " + ex.getMessage());
            return "";
        }
    }

    public UserAccount findUserEntityByEmail(String email) {
        try {
            TypedQuery<UserAccount> query = entityManager.createQuery(
                    "SELECT u FROM UserAccount u WHERE u.email = :email", UserAccount.class);
            query.setParameter("email", email);
            return query.getSingleResult();
        } catch (Exception ex) {
            return null;
        }
    }

    public boolean updatePassword(Long userId, String oldPass, String newPass) {
        UserAccount user = entityManager.find(UserAccount.class, userId);
        if (user == null) return false;

        if (user.getPassword().equals(oldPass)) {
            user.setPassword(newPass);
            entityManager.merge(user);
            return true;
        }
        return false;
    }

    public boolean createCompanyUserFromRequest(String companyName, String companyEmail, String password, String phoneNumber) {
        LOG.info("Creating company user account for: " + companyEmail);

        try {
            // Check if user already exists
            UserAccount existingUser = findUserEntityByEmail(companyEmail);
            if (existingUser != null) {
                LOG.warning("User already exists with email: " + companyEmail);
                return false;
            }

            // Create CompanyInfo
            CompanyInfo companyInfo = new CompanyInfo();
            companyInfo.setName(companyName);
            companyInfo.setPhoneNumber(phoneNumber);
            entityManager.persist(companyInfo);

            // Create UserAccount
            UserAccount userAccount = new UserAccount();
            userAccount.setUsername(companyName.replaceAll("\\s+", "").toLowerCase());

            // FIX: If password already has $2a$10$, DON'T add another!
            String passwordToStore;
            if (password.startsWith("$2a$10$")) {
                // Remove the existing $2a$10$, then add our own
                // So we have SINGLE $2a$10$ prefix
                String withoutPrefix = password.substring(7); // Remove "$2a$10$"
                passwordToStore = "$2a$10$" + withoutPrefix;
                LOG.info("Removed existing BCrypt prefix, adding new one");
            } else {
                // Add prefix
                passwordToStore = "$2a$10$" + password;
            }

            userAccount.setPassword(passwordToStore);
            userAccount.setEmail(companyEmail);
            userAccount.setCompanyInfo(companyInfo);

            entityManager.persist(userAccount);

            // Create Permission
            Permission permission = new Permission();
            permission.setUser(userAccount);
            permission.setRole(Permission.Role.Company);
            entityManager.persist(permission);

            LOG.info("Company user account created successfully for: " + companyEmail);
            LOG.info("Password stored as: " + passwordToStore.substring(0, Math.min(30, passwordToStore.length())) + "...");

            return true;

        } catch (Exception e) {
            LOG.severe("Error creating company user account: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public CompanyInfoDto getCompanyInfoByEmail(String email) {
        LOG.info("getCompanyInfoByEmail: " + email);
        try {
            // Retrieve UserAccount, eagerly fetching companyInfo
            TypedQuery<UserAccount> query = entityManager.createQuery(
                    "SELECT u FROM UserAccount u LEFT JOIN FETCH u.companyInfo WHERE u.email = :email",
                    UserAccount.class
            );
            query.setParameter("email", email);
            UserAccount user = query.getSingleResult();

            if (user != null && user.getCompanyInfo() != null) {
                return companyInfoBean.copyCompanyInfoToDto(user.getCompanyInfo());
            }
            return null;
        } catch (Exception ex) {
            LOG.info("Company info not found for email: " + email + " - Error: " + ex.getMessage());
            return null;
        }
    }

    public List<UserAccountDto> findByCompanyId(Long companyId) {
        TypedQuery<UserAccount> query = entityManager.createQuery(
                "SELECT u FROM UserAccount u WHERE u.companyInfo.id = :companyId", UserAccount.class);
        query.setParameter("companyId", companyId);
        List<UserAccount> entities = query.getResultList();

        List<UserAccountDto> dtos = new ArrayList<>();
        for (UserAccount entity : entities) {
            UserAccountDto dto = new UserAccountDto();
            dto.setUserId(entity.getUserId());
            dto.setEmail(entity.getEmail());
            dto.setUsername(entity.getUsername());
            dto.setCompanyId(companyId);
            dtos.add(dto);
        }
        return dtos;
    }

    public String getRoleByUserId(Long userId) {
        try {
            TypedQuery<Permission.Role> query = entityManager.createQuery(
                    "SELECT p.role FROM Permission p WHERE p.user.id = :userId",
                    Permission.Role.class
            );
            query.setParameter("userId", userId);
            return query.getSingleResult().name();
        } catch (NoResultException e) {
            return "Unknown";
        }
    }

    public UserAccountDto getUserById(Long userId) {
        LOG.info("getUserAccountDtoById: " + userId);
        try {
            // Fetch cu FETCH JOINs
            TypedQuery<UserAccount> query = entityManager.createQuery(
                    "SELECT u FROM UserAccount u " +
                            "LEFT JOIN FETCH u.studentInfo " +
                            "LEFT JOIN FETCH u.companyInfo " +
                            "WHERE u.id = :userId", UserAccount.class);
            query.setParameter("userId", userId);
            UserAccount user = query.getSingleResult();

            // Use your existing copy logic to ensure consistency
            List<UserAccount> userList = new ArrayList<>();
            userList.add(user);
            return copyUsersToDto(userList).get(0);

        } catch (NoResultException ex) {
            LOG.warning("UserAccount not found with ID: " + userId);
            return null;
        } catch (Exception ex) {
            LOG.severe("Error retrieving user account by ID: " + ex.getMessage());
            return null;
        }
    }
    public List<UserAccountDto> findAllUsers() {
        List<UserAccount> entities = entityManager
                .createQuery("SELECT u FROM UserAccount u", UserAccount.class)
                .getResultList();

        List<UserAccountDto> dtoList = new ArrayList<>();

        for (UserAccount entity : entities) {
            UserAccountDto dto = new UserAccountDto();

            dto.setUserId(entity.getUserId());
            dto.setUsername(entity.getUsername());
            dto.setEmail(entity.getEmail());
            dto.setPassword(entity.getPassword());
            dto.setIsActive(entity.getIsActive());

            if (entity.getStudentInfo() != null) {
                dto.setStudentId(entity.getStudentInfo().getId());
                dto.setStudentName(entity.getStudentInfo().getFirstName());
            }

            if (entity.getCompanyInfo() != null) {
                dto.setCompanyId(entity.getCompanyInfo().getId());
                dto.setCompanyName(entity.getCompanyInfo().getName());
            }

            dtoList.add(dto);
        }
        return dtoList;
    }

    public UserAccountDto findUserById(Long userId) {
        UserAccount entity = entityManager.find(UserAccount.class, userId);
        if(entity == null){
            return null;
        }
        UserAccountDto dto = new UserAccountDto();
        dto.setUserId(entity.getUserId());
        dto.setUsername(entity.getUsername());
        dto.setEmail(entity.getEmail());
        dto.setPassword(entity.getPassword());
        dto.setIsActive(entity.getIsActive());

        if (entity.getStudentInfo() != null) {
            dto.setStudentId(entity.getStudentInfo().getId());
            dto.setStudentName(entity.getStudentInfo().getFirstName());
        }
        if (entity.getCompanyInfo() != null) {
            dto.setCompanyId(entity.getCompanyInfo().getId());
            dto.setCompanyName(entity.getCompanyInfo().getName());
        }
        return dto;
    }

    public void updateUser(UserAccountDto dto) {
        UserAccount entity = entityManager.find(UserAccount.class, dto.getUserId());
        if (entity != null) {
            entity.setUsername(dto.getUsername());
            entity.setEmail(dto.getEmail());

            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(dto.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt());
                entity.setPassword(hashedPassword);
                LOG.info("Password hashed with BCrypt for: " + entity.getUsername());
            }

            entityManager.merge(entity);
        }
    }

    public void deleteUser(Long userId) {
        UserAccount entity = entityManager.find(UserAccount.class, userId);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }
    public void toggleUserStatus(Long userId, Long currentAdminId) {
        UserAccount entity = entityManager.find(UserAccount.class, userId);
        if (entity != null) {
            boolean isCurrentlyActive = (entity.getIsActive() != null) ? entity.getIsActive() : false;

            if (isCurrentlyActive) {
                entity.setIsActive(false);
                entity.setDeactivatedBy(currentAdminId);
                entity.setDeactivatedAt(java.time.LocalDateTime.now());
            } else {
                Long deactivatedBy = entity.getDeactivatedBy();
                if (deactivatedBy != null && !deactivatedBy.equals(currentAdminId)) {
                    throw new SecurityException("Acces interzis! Contul a fost dezactivat de Admin ID: " + deactivatedBy);
                }
                entity.setIsActive(true);
                entity.setDeactivatedBy(null);

                entity.setDeactivatedAt(null);
            }
            entityManager.merge(entity);
        }
    }
}
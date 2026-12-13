package com.internshipapp.servlet;

import com.internshipapp.ejb.AccountActivityBean;
import com.internshipapp.ejb.UserAccountBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(name = "AccountServlet", value = "/ChangePassword")
public class AccountServlet extends HttpServlet {

    @Inject
    private UserAccountBean userAccountBean;

    @Inject
    private AccountActivityBean activityBean;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/UserLogin");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            // 1. Basic Validation
            if (newPassword == null || !newPassword.equals(confirmPassword)) {
                response.sendRedirect(request.getContextPath() + "/CompanyProfile?error=mismatch");
                return;
            }

            if (newPassword.length() < 6) { // Example constraint
                response.sendRedirect(request.getContextPath() + "/CompanyProfile?error=too_short");
                return;
            }

            // 2. Call EJB to update (assuming updatePassword handles hashing/verification)
            boolean success = userAccountBean.updatePassword(userId, oldPassword, newPassword);
            String redirectTarget = "Student".equals(session.getAttribute("userRole")) ? "StudentProfile" : "CompanyProfile";

            if (success) {
                activityBean.logActivity(userId, "ChangePassword", "User updated account password.");
                response.sendRedirect(request.getContextPath() + "/" + redirectTarget + "?update=pass_success");
            } else {
                response.sendRedirect(request.getContextPath() + "/" + redirectTarget + "?error=wrong_old_pass");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/CompanyProfile?error=system_error");
        }
    }
}
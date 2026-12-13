package com.internshipapp.servlet;

import com.internshipapp.ejb.UserAccountBean;
import com.internshipapp.common.UserAccountDto;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "ManageUsersServlet", value = "/ManageUsers")
public class ManageUsersServlet extends HttpServlet {

    @Inject
    private UserAccountBean userAccountBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"Admin".equals(session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath() + "/UserLogin");
            return;
        }

        try {
            List<UserAccountDto> allUsers = userAccountBean.findAllUsers();
            request.setAttribute("allUsers", allUsers);

        } catch (Exception e) {
            System.err.println("ERROR in ManageUsersServlet: " + e.getMessage());
            e.printStackTrace();
        }
        request.getRequestDispatcher("/pages/panels/manageUsers.jsp").forward(request, response);
    }
}
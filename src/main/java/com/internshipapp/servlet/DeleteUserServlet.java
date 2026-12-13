package com.internshipapp.servlet;

import com.internshipapp.ejb.UserAccountBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(name = "DeleteUserServlet", value = "/DeleteUser")
public class DeleteUserServlet extends HttpServlet {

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
            Long userId = Long.parseLong(request.getParameter("id"));

            // Previne ștergerea propriului cont
            Long currentUserId = (Long) session.getAttribute("userId");
            if (userId.equals(currentUserId)) {
                request.getSession().setAttribute("error", "Nu poti sa-ti stergi propriul cont!");
                response.sendRedirect(request.getContextPath() + "/ManageUsers");
                return;
            }

            userAccountBean.deleteUser(userId);
            request.getSession().setAttribute("success", "User sters cu succes!");

        } catch (Exception e) {
            System.err.println("ERROR in DeleteUserServlet: " + e.getMessage());
            e.printStackTrace();
            request.getSession().setAttribute("error", "Eroare la stergerea user-ului!");
        }

        response.sendRedirect(request.getContextPath() + "/ManageUsers");
    }
}
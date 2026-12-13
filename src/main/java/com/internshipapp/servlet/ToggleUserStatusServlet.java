package com.internshipapp.servlet;

import com.internshipapp.common.UserAccountDto;
import com.internshipapp.ejb.UserAccountBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name="ToggleUserStatusServlet", value = "/ToggleUserStatus")
public class ToggleUserStatusServlet extends HttpServlet {
    @Inject
    private UserAccountBean userAccountBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
        HttpSession session = request.getSession(false);
        if (session == null || !"Admin".equals(session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath()+"/UserLogin");
            return;
        }
        try{
            Long userId = Long.parseLong(request.getParameter("id"));

            Long currentAdminId = (Long)session.getAttribute("userId");
            if(userId.equals(currentAdminId)){
                session.setAttribute("error", "Nu poți sa-ti dezactivezi propriul cont!");
                response.sendRedirect(request.getContextPath()+"/ManageUsers");
                return;
            }
            userAccountBean.toggleUserStatus(userId,currentAdminId);
            session.setAttribute("success", "Status schimbat cu succes!");
        }catch (Exception e) {
            Throwable rootCause = e;
            while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
                rootCause = rootCause.getCause();
            }

            if (rootCause instanceof SecurityException) {
                session.setAttribute("error", rootCause.getMessage());
            } else {
                System.err.println("EROARE in ToggleUserStatusServlet: " + rootCause.getMessage());
                rootCause.printStackTrace();
                session.setAttribute("error", "Eroare internă la schimbarea statusului!");
            }
        }

        response.sendRedirect(request.getContextPath() + "/ManageUsers");
    }
}
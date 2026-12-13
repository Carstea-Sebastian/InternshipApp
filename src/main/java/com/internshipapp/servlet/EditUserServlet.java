package com.internshipapp.servlet;

import com.internshipapp.ejb.UserAccountBean;
import com.internshipapp.common.UserAccountDto;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(name="EditUserServlet",value ="/EditUser" )
public class EditUserServlet extends HttpServlet {
    @Inject
    private UserAccountBean userAccountBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if(session==null || !"Admin".equals(session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath()+"/UserLogin");
            return;
        }
        try {
            Long userId = Long.parseLong(request.getParameter("id"));
            UserAccountDto user = userAccountBean.findUserById(userId);

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/ManageUsers");
            } else {
                request.setAttribute("user", user);
                request.getRequestDispatcher("/pages/panels/editUser.jsp").forward(request, response);
            }
        }catch (Exception e){
            response.sendRedirect(request.getContextPath()+"/ManageUsers");
        }
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if(session==null || !"Admin".equals(session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath()+"/UserLogin");
            return;
        }
        try {
            Long userId = Long.parseLong(request.getParameter("userId"));
            String username = request.getParameter("username");
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            if (username == null || username.trim().isEmpty()) {
                session.setAttribute("error", "Username cannot be empty!");
                response.sendRedirect(request.getContextPath() + "/EditUser?id=" + userId);
                return;
            }

            if (email == null || email.trim().isEmpty()) {
                session.setAttribute("error", "Email cannot be empty!");
                response.sendRedirect(request.getContextPath() + "/EditUser?id=" + userId);
                return;
            }
            UserAccountDto dto = new UserAccountDto();
            dto.setUserId(userId);
            dto.setUsername(username);
            dto.setEmail(email);
            if (password != null && !password.trim().isEmpty()) {
                dto.setPassword(password.trim());
            }
            userAccountBean.updateUser(dto);
            response.sendRedirect(request.getContextPath()+"/ManageUsers");

        }catch (Exception e){
            response.sendRedirect(request.getContextPath()+"/ManageUsers");
        }
    }
}

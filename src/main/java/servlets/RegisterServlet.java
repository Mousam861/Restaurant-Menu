package servlets;

import dao.UserDAO;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class RegisterServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        User user = new User(name, email, password, "customer");
        HttpSession session = request.getSession();

        boolean created = userDAO.registerUser(user);
        if (created) {
            session.setAttribute("message", "Registration successful. Please login.");
            session.setAttribute("messageType", "success");
            response.sendRedirect(request.getContextPath() + "/LoginServlet");
        } else {
            session.setAttribute("message", "Email already registered. Try another email.");
            session.setAttribute("messageType", "danger");
            response.sendRedirect(request.getContextPath() + "/RegisterServlet");
        }
    }
}

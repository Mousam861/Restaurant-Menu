package servlets.admin;

import dao.OrderDAO;
import model.Order;
import util.EmailUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

public class ManageOrderServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"admin".equalsIgnoreCase((String) session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int page = 1;
        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException ignored) {
        }

        String sortBy = request.getParameter("sortBy");
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "orderDate";
        }

        String sortOrder = request.getParameter("sortOrder");
        if (sortOrder == null || sortOrder.isEmpty()) {
            sortOrder = "desc";
        }

        long totalOrders = orderDAO.getTotalOrders();
        int totalPages = (int) Math.max(1, Math.ceil(totalOrders / (double) PAGE_SIZE));
        if (page < 1) {
            page = 1;
        } else if (page > totalPages) {
            page = totalPages;
        }

        List<Order> orders = orderDAO.getAllOrders(page, PAGE_SIZE, sortBy, sortOrder);
        request.setAttribute("orders", orders);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("sortBy", sortBy);
        request.setAttribute("sortOrder", sortOrder);
        request.getRequestDispatcher("/admin/manageOrders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"admin".equalsIgnoreCase((String) session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String orderId = request.getParameter("orderId");
        String newStatus = request.getParameter("status");
        if (orderId != null && newStatus != null) {
            orderDAO.updateStatus(orderId, newStatus);
            Order order = orderDAO.getOrderById(orderId);
            if (order != null) {
                EmailUtil.sendStatusUpdate(order.getCustomerEmail(), orderId, newStatus);
            }
            session.setAttribute("message", "Order status updated.");
            session.setAttribute("messageType", "success");
        }

        String pageParam = request.getParameter("page") == null ? "1" : request.getParameter("page");
        response.sendRedirect(request.getContextPath() + "/admin/ManageOrderServlet?page=" + pageParam);
    }
}

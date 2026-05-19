package servlets;

import dao.MenuDAO;
import dao.OrderDAO;
import model.MenuItem;
import model.Order;
import util.EmailUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class OrderServlet extends HttpServlet {
    private final MenuDAO menuDAO = new MenuDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");
        if ("history".equalsIgnoreCase(action)) {
            String userId = (String) session.getAttribute("userId");
            request.setAttribute("orders", orderDAO.getOrdersByCustomerId(userId));
            request.getRequestDispatcher("/orderHistory.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/MenuServlet");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        @SuppressWarnings("unchecked")
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            session.setAttribute("message", "Your cart is empty. Add items before checkout.");
            session.setAttribute("messageType", "warning");
            response.sendRedirect(request.getContextPath() + "/CartServlet");
            return;
        }

        String customerId = (String) session.getAttribute("userId");
        String customerName = (String) session.getAttribute("userName");
        String customerEmail = (String) session.getAttribute("userEmail");

        if (customerEmail == null) {
            customerEmail = request.getParameter("email");
        }

        List<Order.Item> items = new ArrayList<>();
        double total = 0;

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String itemId = entry.getKey();
            int quantity = entry.getValue();
            MenuItem menuItem = menuDAO.getItemById(itemId);
            if (menuItem == null) {
                continue;
            }
            Order.Item item = new Order.Item(itemId, menuItem.getName(), quantity, menuItem.getPrice());
            items.add(item);
            total += item.getSubTotal();
        }

        if (items.isEmpty()) {
            session.setAttribute("message", "Unable to create order because cart items were invalid.");
            session.setAttribute("messageType", "danger");
            response.sendRedirect(request.getContextPath() + "/CartServlet");
            return;
        }

        Order order = new Order(customerId, customerName, customerEmail, items, total, "Pending", new Date());
        orderDAO.placeOrder(order);
        EmailUtil.sendOrderConfirmation(customerEmail, order.getId(), total);

        session.removeAttribute("cart");
        session.setAttribute("message", "Order placed successfully. A confirmation email was sent.");
        session.setAttribute("messageType", "success");
        response.sendRedirect(request.getContextPath() + "/OrderServlet?action=history");
    }
}

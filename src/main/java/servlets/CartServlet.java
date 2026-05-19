package servlets;

import dao.MenuDAO;
import model.MenuItem;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CartServlet extends HttpServlet {
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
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
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }

        String action = request.getParameter("action");
        String itemId = request.getParameter("itemId");

        if ("addFullCourse".equalsIgnoreCase(action)) {
            String starterId = request.getParameter("starterId");
            String mainId = request.getParameter("mainId");
            String dessertId = request.getParameter("dessertId");
            int added = 0;
            if (starterId != null && !starterId.isEmpty()) {
                try {
                    model.MenuItem mi = menuDAO.getItemById(starterId);
                    if (mi != null && mi.isAvailable()) {
                        cart.put(starterId, cart.getOrDefault(starterId, 0) + 1);
                        added++;
                    }
                } catch (Exception ignored) {}
            }
            if (mainId != null && !mainId.isEmpty()) {
                try {
                    model.MenuItem mi = menuDAO.getItemById(mainId);
                    if (mi != null && mi.isAvailable()) {
                        cart.put(mainId, cart.getOrDefault(mainId, 0) + 1);
                        added++;
                    }
                } catch (Exception ignored) {}
            }
            if (dessertId != null && !dessertId.isEmpty()) {
                try {
                    model.MenuItem mi = menuDAO.getItemById(dessertId);
                    if (mi != null && mi.isAvailable()) {
                        cart.put(dessertId, cart.getOrDefault(dessertId, 0) + 1);
                        added++;
                    }
                } catch (Exception ignored) {}
            }

            if (added > 0) {
                session.setAttribute("message", "Full course added to cart.");
                session.setAttribute("messageType", "success");
            } else {
                session.setAttribute("message", "No valid items were selected for the full course.");
                session.setAttribute("messageType", "danger");
            }
            response.sendRedirect(request.getContextPath() + "/CartServlet");
            return;
        }

        if ("add".equalsIgnoreCase(action) && itemId != null) {
            MenuItem item = menuDAO.getItemById(itemId);
            if (item != null && item.isAvailable()) {
                cart.put(itemId, cart.getOrDefault(itemId, 0) + 1);
                session.setAttribute("message", item.getName() + " added to cart.");
                session.setAttribute("messageType", "success");
            } else {
                session.setAttribute("message", "Item is not available.");
                session.setAttribute("messageType", "danger");
            }
        } else if ("update".equalsIgnoreCase(action) && itemId != null) {
            String quantityValue = request.getParameter("quantity");
            int quantity = 1;
            try {
                quantity = Integer.parseInt(quantityValue);
            } catch (NumberFormatException ignored) {
            }
            if (quantity > 0) {
                cart.put(itemId, quantity);
                session.setAttribute("message", "Cart updated.");
                session.setAttribute("messageType", "success");
            } else {
                cart.remove(itemId);
                session.setAttribute("message", "Item removed from cart.");
                session.setAttribute("messageType", "success");
            }
        } else if ("remove".equalsIgnoreCase(action) && itemId != null) {
            cart.remove(itemId);
            session.setAttribute("message", "Item removed from cart.");
            session.setAttribute("messageType", "success");
        }

        response.sendRedirect(request.getContextPath() + "/CartServlet");
    }
}

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.List" %>
<%@ page import="dao.MenuDAO" %>
<%@ page import="model.MenuItem" %>
<%
    String userId = (String) session.getAttribute("userId");
    if (userId == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    String userName = (String) session.getAttribute("userName");
    String role = (String) session.getAttribute("role");
    if ("admin".equalsIgnoreCase(role)) {
        response.sendRedirect(request.getContextPath() + "/admin/AdminDashboardServlet");
        return;
    }
    String message = (String) session.getAttribute("message");
    String messageType = (String) session.getAttribute("messageType");
    if (message != null) {
        session.removeAttribute("message");
        session.removeAttribute("messageType");
    }
    Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");
    MenuDAO menuDAO = new MenuDAO();
    List<MenuItem> cartItems = new ArrayList<>();
    double total = 0;
    if (cart != null) {
        for (String itemId : cart.keySet()) {
            MenuItem item = menuDAO.getItemById(itemId);
            if (item != null) {
                cartItems.add(item);
                total += item.getPrice() * cart.get(itemId);
            }
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Cart - Restaurant Ordering</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet" />
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container-fluid">
        <a class="navbar-brand" href="MenuServlet">Restaurant</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="#">Hello, <%= userName %></a></li>
                <li class="nav-item"><a class="nav-link" href="MenuServlet">Menu</a></li>
                <li class="nav-item"><a class="nav-link" href="OrderServlet?action=history">Orders</a></li>
                <li class="nav-item"><a class="nav-link" href="LogoutServlet">Logout</a></li>
            </ul>
        </div>
    </div>
</nav>
<div class="container py-4">
    <% if (message != null) { %>
        <div class="alert alert-<%= messageType != null ? messageType : "info" %>">
            <%= message %>
        </div>
    <% } %>
    <div class="row mb-3">
        <div class="col-12">
            <h2>Your Cart</h2>
        </div>
    </div>
    <div class="row">
        <div class="col-12">
            <table class="table table-striped">
                <thead>
                <tr>
                    <th>Item</th>
                    <th>Price</th>
                    <th>Quantity</th>
                    <th>Subtotal</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <%
                    if (cartItems.isEmpty()) {
                %>
                <tr>
                    <td colspan="5" class="text-center">Your cart is empty.</td>
                </tr>
                <%
                    } else {
                        for (MenuItem item : cartItems) {
                            int quantity = cart.get(item.getId());
                %>
                <tr>
                    <td><%= item.getName() %></td>
                    <td>$<%= String.format("%.2f", item.getPrice()) %></td>
                    <td>
                        <form method="post" action="CartServlet" class="d-flex gap-2 align-items-center">
                            <input type="hidden" name="action" value="update" />
                            <input type="hidden" name="itemId" value="<%= item.getId() %>" />
                            <input type="number" class="form-control" name="quantity" value="<%= quantity %>" min="0" style="width: 100px;" />
                            <button type="submit" class="btn btn-outline-secondary btn-sm">Update</button>
                        </form>
                    </td>
                    <td>$<%= String.format("%.2f", item.getPrice() * quantity) %></td>
                    <td>
                        <form method="post" action="CartServlet">
                            <input type="hidden" name="action" value="remove" />
                            <input type="hidden" name="itemId" value="<%= item.getId() %>" />
                            <button type="submit" class="btn btn-danger btn-sm">Remove</button>
                        </form>
                    </td>
                </tr>
                <%
                        }
                    }
                %>
                </tbody>
            </table>
        </div>
    </div>
    <div class="row justify-content-end">
        <div class="col-md-4">
            <div class="card p-3">
                <h5>Total</h5>
                <p class="fs-4">$<%= String.format("%.2f", total) %></p>
                <form method="post" action="OrderServlet">
                    <button type="submit" class="btn btn-success w-100" <%= cartItems.isEmpty() ? "disabled" : "" %>>Place Order</button>
                </form>
            </div>
        </div>
    </div>
</div>
</body>
</html>

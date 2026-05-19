<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    String userId = (String) session.getAttribute("userId");
    if (userId == null || !"admin".equalsIgnoreCase((String) session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    String userName = (String) session.getAttribute("userName");
    String message = (String) session.getAttribute("message");
    String messageType = (String) session.getAttribute("messageType");
    if (message != null) {
        session.removeAttribute("message");
        session.removeAttribute("messageType");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet" />
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container-fluid">
        <a class="navbar-brand" href="AdminDashboardServlet">Admin Panel</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="#">Hello, <%= userName %></a></li>
                <li class="nav-item"><a class="nav-link" href="ManageMenuServlet">Menu</a></li>
                <li class="nav-item"><a class="nav-link" href="ManageOrderServlet">Orders</a></li>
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
    <div class="row">
        <div class="col-md-6 mb-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title">Menu Items</h5>
                    <p class="card-text">Total items: <strong><%= request.getAttribute("menuCount") %></strong></p>
                </div>
            </div>
        </div>
        <div class="col-md-6 mb-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title">Orders</h5>
                    <p class="card-text">Total orders: <strong><%= request.getAttribute("orderCount") %></strong></p>
                </div>
            </div>
        </div>
    </div>
    <div class="row">
        <div class="col-12">
            <a href="ManageMenuServlet" class="btn btn-primary me-2">Manage Menu</a>
            <a href="ManageOrderServlet" class="btn btn-secondary">Manage Orders</a>
        </div>
    </div>
</div>
</body>
</html>

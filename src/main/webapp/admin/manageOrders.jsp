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
    <title>Manage Orders - Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet" />
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container-fluid">
        <a class="navbar-brand" href="AdminDashboardServlet">Admin Panel</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="#">Hello, <%= userName %></a></li>
                <li class="nav-item"><a class="nav-link" href="AdminDashboardServlet">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="ManageMenuServlet">Menu</a></li>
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
            <h2>Manage Orders</h2>
            <p class="text-muted">Use the links below to sort orders and update status.</p>
        </div>
    </div>
    <div class="row mb-3">
        <div class="col-md-12">
            <div class="btn-group" role="group">
                <a href="ManageOrderServlet?sortBy=customerName&sortOrder=asc" class="btn btn-outline-secondary">Customer &#8593;</a>
                <a href="ManageOrderServlet?sortBy=customerName&sortOrder=desc" class="btn btn-outline-secondary">Customer &#8595;</a>
                <a href="ManageOrderServlet?sortBy=orderDate&sortOrder=desc" class="btn btn-outline-secondary">Date &#8595;</a>
                <a href="ManageOrderServlet?sortBy=orderDate&sortOrder=asc" class="btn btn-outline-secondary">Date &#8593;</a>
                <a href="ManageOrderServlet?sortBy=totalAmount&sortOrder=desc" class="btn btn-outline-secondary">Total &#8595;</a>
                <a href="ManageOrderServlet?sortBy=totalAmount&sortOrder=asc" class="btn btn-outline-secondary">Total &#8593;</a>
            </div>
        </div>
    </div>
    <div class="row">
        <div class="col-12">
            <table class="table table-bordered">
                <thead>
                <tr>
                    <th>Order ID</th>
                    <th>Customer</th>
                    <th>Total</th>
                    <th>Status</th>
                    <th>Order Date</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td>${order.id}</td>
                        <td>${order.customerName}</td>
                        <td>$${order.totalAmount}</td>
                        <td>${order.status}</td>
                        <td>${order.orderDate}</td>
                        <td>
                            <form method="post" action="ManageOrderServlet" class="d-flex gap-2">
                                <input type="hidden" name="orderId" value="${order.id}" />
                                <input type="hidden" name="page" value="${page}" />
                                <select name="status" class="form-select form-select-sm">
                                    <option value="Pending" <c:if test="${order.status == 'Pending'}">selected</c:if>>Pending</option>
                                    <option value="Confirmed" <c:if test="${order.status == 'Confirmed'}">selected</c:if>>Confirmed</option>
                                    <option value="Out for Delivery" <c:if test="${order.status == 'Out for Delivery'}">selected</c:if>>Out for Delivery</option>
                                    <option value="Delivered" <c:if test="${order.status == 'Delivered'}">selected</c:if>>Delivered</option>
                                </select>
                                <button type="submit" class="btn btn-sm btn-primary">Update</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <div class="row">
        <div class="col-12 d-flex justify-content-between">
            <c:if test="${page > 1}">
                <a href="ManageOrderServlet?page=${page - 1}&sortBy=${sortBy}&sortOrder=${sortOrder}" class="btn btn-outline-primary">Previous</a>
            </c:if>
            <span class="align-self-center">Page ${page} of ${totalPages}</span>
            <c:if test="${page < totalPages}">
                <a href="ManageOrderServlet?page=${page + 1}&sortBy=${sortBy}&sortOrder=${sortOrder}" class="btn btn-outline-primary">Next</a>
            </c:if>
        </div>
    </div>
</div>
</body>
</html>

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
    <title>Manage Menu - Admin</title>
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
    <div class="row mb-3">
        <div class="col-12">
            <h2>Manage Menu</h2>
            <p class="text-muted">Add, edit, or delete menu items.</p>
        </div>
    </div>
    <div class="row mb-4">
        <div class="col-md-12">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h5 class="card-title">Add New Item</h5>
                    <form method="post" action="ManageMenuServlet" enctype="multipart/form-data">
                        <input type="hidden" name="action" value="add" />
                        <div class="row g-3">
                            <div class="col-md-4">
                                <label class="form-label">Name</label>
                                <input type="text" class="form-control" name="name" required />
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Category</label>
                                <input type="text" class="form-control" name="category" required />
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Price</label>
                                <input type="number" step="0.01" class="form-control" name="price" required />
                            </div>
                            <div class="col-md-8">
                                <label class="form-label">Image URL (or upload)</label>
                                <input type="text" class="form-control" name="imageUrl" placeholder="https://..." />
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Upload Image</label>
                                <input type="file" class="form-control" name="imageFile" accept="image/*" />
                            </div>
                            <div class="col-md-8">
                                <label class="form-label">Description</label>
                                <input type="text" class="form-control" name="description" required />
                            </div>
                            <div class="col-md-4 d-flex align-items-end">
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox" name="isAvailable" id="isAvailable" checked />
                                    <label class="form-check-label" for="isAvailable">Available</label>
                                </div>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary mt-3">Add Item</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
    <div class="row">
        <div class="col-12">
            <table class="table table-hover">
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Category</th>
                    <th>Description</th>
                    <th>Price</th>
                    <th>Available</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr>
                        <form method="post" action="ManageMenuServlet" enctype="multipart/form-data">
                            <input type="hidden" name="itemId" value="${item.id}" />
                            <td><input type="text" class="form-control" name="name" value="${item.name}" required /></td>
                            <td><input type="text" class="form-control" name="category" value="${item.category}" required /></td>
                            <td><input type="text" class="form-control" name="description" value="${item.description}" required /></td>
                            <td>
                                <div class="d-flex align-items-center">
                                    <c:if test="${not empty item.imageUrl}">
                                        <img src="${item.imageUrl}" alt="img" style="width:60px;height:40px;object-fit:cover;margin-right:8px;border-radius:4px;" />
                                    </c:if>
                                    <input type="text" class="form-control" name="imageUrl" value="${item.imageUrl}" />
                                </div>
                                <div class="mt-1">
                                    <input type="file" class="form-control" name="imageFile" accept="image/*" />
                                </div>
                            </td>
                            <td><input type="number" step="0.01" class="form-control" name="price" value="${item.price}" required /></td>
                            <td class="align-middle text-center">
                                <input type="checkbox" name="isAvailable" <c:if test="${item.available}">checked</c:if> />
                            </td>
                            <td>
                                <button type="submit" name="action" value="update" class="btn btn-sm btn-success mb-1">Update</button>
                                <button type="submit" name="action" value="delete" class="btn btn-sm btn-danger" onclick="return confirm('Delete this item?');">Delete</button>
                            </td>
                        </form>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>

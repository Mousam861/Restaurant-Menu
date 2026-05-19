<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Menu - Restaurant Ordering</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet" />
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container-fluid">
        <a class="navbar-brand" href="MenuServlet">Restaurant</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="#">Hello, <%= userName %></a></li>
                <li class="nav-item"><a class="nav-link" href="CartServlet">Cart</a></li>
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
    <div class="row">
        <div class="col-12 mb-3">
            <h2>Menu</h2>
            <p class="text-muted">Browse available items and add them to your cart.</p>
        </div>
    </div>
    <div class="row">
        <!-- Full Course Card: select starter, main, dessert -->
        <div class="col-md-12 mb-4">
            <div class="card">
                <div class="card-body">
                    <h5 class="card-title">Full Course</h5>
                    <p class="card-text">Choose one Starter, one Main and one Dessert as a bundled full course.</p>
                    <form method="post" action="CartServlet" class="row g-2">
                        <input type="hidden" name="action" value="addFullCourse" />
                        <div class="col-md-4">
                            <label class="form-label">Starter</label>
                            <select name="starterId" class="form-select">
                                <option value="">-- select starter --</option>
                                <c:forEach var="si" items="${items}">
                                    <c:if test="${si.category == 'Starter'}">
                                        <option value="${si.id}">${si.name} - $${si.price}</option>
                                    </c:if>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Main</label>
                            <select name="mainId" class="form-select">
                                <option value="">-- select main --</option>
                                <c:forEach var="mi" items="${items}">
                                    <c:if test="${mi.category == 'Main'}">
                                        <option value="${mi.id}">${mi.name} - $${mi.price}</option>
                                    </c:if>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Dessert</label>
                            <select name="dessertId" class="form-select">
                                <option value="">-- select dessert --</option>
                                <c:forEach var="di" items="${items}">
                                    <c:if test="${di.category == 'Dessert'}">
                                        <option value="${di.id}">${di.name} - $${di.price}</option>
                                    </c:if>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-12 pt-2">
                            <button type="submit" class="btn btn-success">Add Full Course to Cart</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <c:forEach var="item" items="${items}">
            <div class="col-md-4 mb-4">
                <div class="card h-100">
                    <c:if test="${not empty item.imageUrl}">
                        <img src="${item.imageUrl}" class="card-img-top" alt="${item.name}" style="object-fit:cover;height:200px;" />
                    </c:if>
                    <div class="card-body">
                        <h5 class="card-title">${item.name}</h5>
                        <h6 class="card-subtitle mb-2 text-muted">${item.category}</h6>
                        <p class="card-text">${item.description}</p>
                        <p class="fw-bold">$${item.price}</p>
                        <form method="post" action="CartServlet">
                            <input type="hidden" name="action" value="add" />
                            <input type="hidden" name="itemId" value="${item.id}" />
                            <button type="submit" class="btn btn-primary w-100">Add to Cart</button>
                        </form>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
</div>
</body>
</html>

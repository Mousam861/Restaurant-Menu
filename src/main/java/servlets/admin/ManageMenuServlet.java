package servlets.admin;

import dao.MenuDAO;
import model.MenuItem;
import util.FileUploadUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;

@MultipartConfig
public class ManageMenuServlet extends HttpServlet {
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"admin".equalsIgnoreCase((String) session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        request.setAttribute("items", menuDAO.getAllItems());
        request.getRequestDispatcher("/admin/manageMenu.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"admin".equalsIgnoreCase((String) session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");
        if ("add".equalsIgnoreCase(action)) {
            MenuItem item = new MenuItem();
            item.setName(request.getParameter("name"));
            item.setCategory(request.getParameter("category"));
            item.setDescription(request.getParameter("description"));
            item.setPrice(Double.parseDouble(request.getParameter("price")));
            item.setAvailable("on".equalsIgnoreCase(request.getParameter("isAvailable")));

            // handle uploaded image (optional)
            Part imagePart = null;
            try {
                imagePart = request.getPart("imageFile");
            } catch (Exception ignored) {}
            String imageUrl = request.getParameter("imageUrl");
            if (imagePart != null && imagePart.getSize() > 0) {
                String uploadsDir = request.getServletContext().getRealPath("/uploads");
                String rel = FileUploadUtil.savePartToUploads(imagePart, uploadsDir);
                if (rel != null) {
                    imageUrl = request.getContextPath() + "/" + rel;
                }
            }
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                item.setImageUrl(imageUrl);
            }

            menuDAO.addItem(item);
            session.setAttribute("message", "Item added successfully.");
            session.setAttribute("messageType", "success");
        } else if ("update".equalsIgnoreCase(action)) {
            MenuItem item = new MenuItem();
            item.setId(request.getParameter("itemId"));
            item.setName(request.getParameter("name"));
            item.setCategory(request.getParameter("category"));
            item.setDescription(request.getParameter("description"));
            item.setPrice(Double.parseDouble(request.getParameter("price")));
            item.setAvailable("on".equalsIgnoreCase(request.getParameter("isAvailable")));

            // handle uploaded image for update
            Part imagePart = null;
            try {
                imagePart = request.getPart("imageFile");
            } catch (Exception ignored) {}
            String imageUrl = request.getParameter("imageUrl");
            if (imagePart != null && imagePart.getSize() > 0) {
                String uploadsDir = request.getServletContext().getRealPath("/uploads");
                String rel = FileUploadUtil.savePartToUploads(imagePart, uploadsDir);
                if (rel != null) {
                    imageUrl = request.getContextPath() + "/" + rel;
                }
            }
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                item.setImageUrl(imageUrl);
            } else {
                // preserve existing image if none provided
                MenuItem existing = menuDAO.getItemById(item.getId());
                if (existing != null) item.setImageUrl(existing.getImageUrl());
            }

            menuDAO.updateItem(item);
            session.setAttribute("message", "Item updated successfully.");
            session.setAttribute("messageType", "success");
        } else if ("delete".equalsIgnoreCase(action)) {
            menuDAO.deleteItem(request.getParameter("itemId"));
            session.setAttribute("message", "Item deleted successfully.");
            session.setAttribute("messageType", "success");
        }

        response.sendRedirect(request.getContextPath() + "/admin/ManageMenuServlet");
    }
}

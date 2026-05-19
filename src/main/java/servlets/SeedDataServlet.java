package servlets;

import dao.MenuDAO;
import model.MenuItem;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class SeedDataServlet extends HttpServlet {
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<MenuItem> existing = menuDAO.getAllItems();
        if (existing != null && !existing.isEmpty()) {
            resp.getWriter().println("Seed skipped: menu already contains items (" + existing.size() + ").");
            return;
        }

        // Starter items
        menuDAO.addItem(new MenuItem("Bruschetta", "Starter", "Grilled bread with tomatoes", 6.50, true, "https://via.placeholder.com/600x400?text=Bruschetta"));
        menuDAO.addItem(new MenuItem("Caesar Salad", "Starter", "Crisp romaine with Caesar dressing", 7.00, true, "https://via.placeholder.com/600x400?text=Caesar+Salad"));
        menuDAO.addItem(new MenuItem("Garlic Prawns", "Starter", "Prawns sautéed in garlic butter", 8.50, true, "https://via.placeholder.com/600x400?text=Garlic+Prawns"));

        // Main course items
        menuDAO.addItem(new MenuItem("Grilled Salmon", "Main", "Salmon fillet with lemon butter", 18.00, true, "https://via.placeholder.com/600x400?text=Grilled+Salmon"));
        menuDAO.addItem(new MenuItem("Ribeye Steak", "Main", "12oz ribeye with herbs", 24.50, true, "https://via.placeholder.com/600x400?text=Ribeye+Steak"));
        menuDAO.addItem(new MenuItem("Pasta Primavera", "Main", "Seasonal vegetables with pasta", 14.00, true, "https://via.placeholder.com/600x400?text=Pasta+Primavera"));

        // Dessert items
        menuDAO.addItem(new MenuItem("Tiramisu", "Dessert", "Coffee-flavoured Italian dessert", 6.00, true, "https://via.placeholder.com/600x400?text=Tiramisu"));
        menuDAO.addItem(new MenuItem("Crème Brûlée", "Dessert", "Rich custard with caramelized top", 6.50, true, "https://via.placeholder.com/600x400?text=Creme+Brulee"));
        menuDAO.addItem(new MenuItem("Chocolate Lava Cake", "Dessert", "Warm chocolate cake with molten center", 7.00, true, "https://via.placeholder.com/600x400?text=Lava+Cake"));

        resp.getWriter().println("Seeded menu items successfully.");
    }
}

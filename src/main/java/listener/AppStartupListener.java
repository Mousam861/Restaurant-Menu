package listener;

import dao.MenuDAO;
import dao.UserDAO;
import model.MenuItem;
import model.User;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            MenuDAO menuDAO = new MenuDAO();
            if (menuDAO.getAllItems().isEmpty()) {
                // Starters
                menuDAO.addItem(new MenuItem("Bruschetta", "Starter", "Grilled bread with tomatoes", 6.50, true, "https://via.placeholder.com/600x400?text=Bruschetta"));
                menuDAO.addItem(new MenuItem("Caesar Salad", "Starter", "Crisp romaine with Caesar dressing", 7.00, true, "https://via.placeholder.com/600x400?text=Caesar+Salad"));
                menuDAO.addItem(new MenuItem("Garlic Prawns", "Starter", "Prawns sautéed in garlic butter", 8.50, true, "https://via.placeholder.com/600x400?text=Garlic+Prawns"));

                // Mains
                menuDAO.addItem(new MenuItem("Grilled Salmon", "Main", "Salmon fillet with lemon butter", 18.00, true, "https://via.placeholder.com/600x400?text=Grilled+Salmon"));
                menuDAO.addItem(new MenuItem("Ribeye Steak", "Main", "12oz ribeye with herbs", 24.50, true, "https://via.placeholder.com/600x400?text=Ribeye+Steak"));
                menuDAO.addItem(new MenuItem("Pasta Primavera", "Main", "Seasonal vegetables with pasta", 14.00, true, "https://via.placeholder.com/600x400?text=Pasta+Primavera"));

                // Desserts
                menuDAO.addItem(new MenuItem("Tiramisu", "Dessert", "Coffee-flavoured Italian dessert", 6.00, true, "https://via.placeholder.com/600x400?text=Tiramisu"));
                menuDAO.addItem(new MenuItem("Crème Brûlée", "Dessert", "Rich custard with caramelized top", 6.50, true, "https://via.placeholder.com/600x400?text=Creme+Brulee"));
                menuDAO.addItem(new MenuItem("Chocolate Lava Cake", "Dessert", "Warm chocolate cake with molten center", 7.00, true, "https://via.placeholder.com/600x400?text=Lava+Cake"));
            }

            // Ensure an admin user exists
            UserDAO userDAO = new UserDAO();
            String adminEmail = "admin@restaurant.com";
            if (userDAO.findByEmail(adminEmail) == null) {
                User admin = new User();
                admin.setName("Administrator");
                admin.setEmail(adminEmail);
                admin.setPassword("admin123");
                admin.setRole("admin");
                boolean created = userDAO.registerUser(admin);
                if (created) {
                    System.out.println("Created default admin user: " + adminEmail + " / admin123");
                }
            }
        } catch (Exception e) {
            // Log to stderr; Tomcat will capture this
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // no-op
    }
}

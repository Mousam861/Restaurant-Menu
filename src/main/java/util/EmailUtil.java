package util;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class EmailUtil {
    private static final Properties emailProperties = new Properties();
    private static final String username;
    private static final String password;
    private static final Session session;

    static {
        try (InputStream input = EmailUtil.class.getClassLoader().getResourceAsStream("email.properties")) {
            if (input != null) {
                emailProperties.load(input);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        username = emailProperties.getProperty("mail.username", "your-email@gmail.com");
        password = emailProperties.getProperty("mail.password", "your-email-password");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", emailProperties.getProperty("mail.smtp.host", "smtp.gmail.com"));
        props.put("mail.smtp.port", emailProperties.getProperty("mail.smtp.port", "587"));

        session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private static void sendEmail(String toEmail, String subject, String body) {
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    public static void sendOrderConfirmation(String toEmail, String orderId, double total) {
        String subject = "Order Confirmation - " + orderId;
        String body = "Thank you for your order!\n\n" +
                "Order ID: " + orderId + "\n" +
                "Total Amount: $" + String.format("%.2f", total) + "\n\n" +
                "Your order is being processed and will be delivered shortly.\n" +
                "Thank you for ordering with us!";
        sendEmail(toEmail, subject, body);
    }

    public static void sendStatusUpdate(String toEmail, String orderId, String newStatus) {
        String subject = "Order Status Updated - " + orderId;
        String body = "Your order status has changed.\n\n" +
                "Order ID: " + orderId + "\n" +
                "New Status: " + newStatus + "\n\n" +
                "If you have any questions, please contact our support team.";
        sendEmail(toEmail, subject, body);
    }
}

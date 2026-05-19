package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import model.User;
import org.bson.Document;
import org.bson.types.ObjectId;
import util.DBConnection;

import static com.mongodb.client.model.Filters.eq;

public class UserDAO {
    private final MongoCollection<Document> users;

    public UserDAO() {
        MongoDatabase db = DBConnection.getDB();
        users = db.getCollection("users");
    }

    public boolean registerUser(User user) {
        if (findByEmail(user.getEmail()) != null) {
            return false;
        }

        Document document = new Document("name", user.getName())
                .append("email", user.getEmail())
                .append("password", user.getPassword())
                .append("role", user.getRole());
        users.insertOne(document);
        user.setId(document.getObjectId("_id").toHexString());
        return true;
    }

    public User findByEmail(String email) {
        Document document = users.find(eq("email", email)).first();
        return documentToUser(document);
    }

    public User findById(String id) {
        Document document = users.find(eq("_id", new ObjectId(id))).first();
        return documentToUser(document);
    }

    private User documentToUser(Document document) {
        if (document == null) {
            return null;
        }

        User user = new User();
        user.setId(document.getObjectId("_id").toHexString());
        user.setName(document.getString("name"));
        user.setEmail(document.getString("email"));
        user.setPassword(document.getString("password"));
        user.setRole(document.getString("role"));
        return user;
    }
}

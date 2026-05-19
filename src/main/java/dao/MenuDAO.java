package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import model.MenuItem;
import org.bson.Document;
import org.bson.types.ObjectId;
import util.DBConnection;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

public class MenuDAO {
    private final MongoCollection<Document> menuItems;

    public MenuDAO() {
        MongoDatabase db = DBConnection.getDB();
        menuItems = db.getCollection("menu_items");
    }

    public List<MenuItem> getAllItems() {
        List<MenuItem> list = new ArrayList<>();
        try (MongoCursor<Document> cursor = menuItems.find().iterator()) {
            while (cursor.hasNext()) {
                list.add(documentToMenuItem(cursor.next()));
            }
        }
        return list;
    }

    public List<MenuItem> getAvailableItems() {
        List<MenuItem> list = new ArrayList<>();
        try (MongoCursor<Document> cursor = menuItems.find(eq("isAvailable", true)).iterator()) {
            while (cursor.hasNext()) {
                list.add(documentToMenuItem(cursor.next()));
            }
        }
        return list;
    }

    public MenuItem getItemById(String id) {
        Document document = menuItems.find(eq("_id", new ObjectId(id))).first();
        return documentToMenuItem(document);
    }

    public void addItem(MenuItem item) {
        Document document = new Document("name", item.getName())
                .append("category", item.getCategory())
                .append("description", item.getDescription())
                .append("price", item.getPrice())
                .append("isAvailable", item.isAvailable())
                .append("imageUrl", item.getImageUrl());
        menuItems.insertOne(document);
        item.setId(document.getObjectId("_id").toHexString());
    }

    public void updateItem(MenuItem item) {
        Document update = new Document("name", item.getName())
                .append("category", item.getCategory())
                .append("description", item.getDescription())
                .append("price", item.getPrice())
                .append("isAvailable", item.isAvailable())
                .append("imageUrl", item.getImageUrl());
        menuItems.updateOne(eq("_id", new ObjectId(item.getId())), new Document("$set", update));
    }

    public void deleteItem(String id) {
        menuItems.deleteOne(eq("_id", new ObjectId(id)));
    }

    private MenuItem documentToMenuItem(Document document) {
        if (document == null) {
            return null;
        }

        MenuItem item = new MenuItem();
        item.setId(document.getObjectId("_id").toHexString());
        item.setName(document.getString("name"));
        item.setCategory(document.getString("category"));
        item.setDescription(document.getString("description"));
        Object priceObj = document.get("price");
        if (priceObj instanceof Double) {
            item.setPrice((Double) priceObj);
        } else if (priceObj instanceof Integer) {
            item.setPrice(((Integer) priceObj).doubleValue());
        }
        item.setAvailable(document.getBoolean("isAvailable", false));
        item.setImageUrl(document.getString("imageUrl"));
        return item;
    }
}

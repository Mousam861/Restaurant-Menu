package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import model.Order;
import org.bson.Document;
import org.bson.types.ObjectId;
import util.DBConnection;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

public class OrderDAO {
    private final MongoCollection<Document> orders;

    public OrderDAO() {
        MongoDatabase db = DBConnection.getDB();
        orders = db.getCollection("orders");
    }

    public void placeOrder(Order order) {
        Document document = new Document("customerId", order.getCustomerId())
                .append("customerName", order.getCustomerName())
                .append("customerEmail", order.getCustomerEmail())
                .append("items", orderItemsToDocument(order.getItems()))
                .append("totalAmount", order.getTotalAmount())
                .append("status", order.getStatus())
                .append("orderDate", order.getOrderDate());
        orders.insertOne(document);
        order.setId(document.getObjectId("_id").toHexString());
    }

    public List<Order> getOrdersByCustomerId(String customerId) {
        List<Order> list = new ArrayList<>();
        try (MongoCursor<Document> cursor = orders.find(eq("customerId", customerId)).sort(new Document("orderDate", -1)).iterator()) {
            while (cursor.hasNext()) {
                list.add(documentToOrder(cursor.next()));
            }
        }
        return list;
    }

    public long getTotalOrders() {
        return orders.countDocuments();
    }

    public Order getOrderById(String orderId) {
        Document document = orders.find(eq("_id", new ObjectId(orderId))).first();
        return documentToOrder(document);
    }

    public List<Order> getAllOrders(int page, int limit, String sortBy, String sortOrder) {
        List<Order> list = new ArrayList<>();
        Document sortDocument = new Document();
        int orderValue = "asc".equalsIgnoreCase(sortOrder) ? 1 : -1;

        switch (sortBy) {
            case "customerName":
                sortDocument.append("customerName", orderValue);
                break;
            case "totalAmount":
                sortDocument.append("totalAmount", orderValue);
                break;
            default:
                sortDocument.append("orderDate", orderValue);
                break;
        }

        try (MongoCursor<Document> cursor = orders.find().sort(sortDocument).skip((page - 1) * limit).limit(limit).iterator()) {
            while (cursor.hasNext()) {
                list.add(documentToOrder(cursor.next()));
            }
        }
        return list;
    }

    public void updateStatus(String orderId, String status) {
        orders.updateOne(eq("_id", new ObjectId(orderId)), new Document("$set", new Document("status", status)));
    }

    private List<Document> orderItemsToDocument(List<Order.Item> items) {
        List<Document> list = new ArrayList<>();
        for (Order.Item item : items) {
            list.add(new Document("itemId", item.getItemId())
                    .append("name", item.getName())
                    .append("quantity", item.getQuantity())
                    .append("price", item.getPrice())
                    .append("subTotal", item.getSubTotal()));
        }
        return list;
    }

    private Order documentToOrder(Document document) {
        if (document == null) {
            return null;
        }

        Order order = new Order();
        order.setId(document.getObjectId("_id").toHexString());
        order.setCustomerId(document.getString("customerId"));
        order.setCustomerName(document.getString("customerName"));
        order.setCustomerEmail(document.getString("customerEmail"));
        order.setTotalAmount(document.getDouble("totalAmount"));
        order.setStatus(document.getString("status"));
        order.setOrderDate(document.getDate("orderDate"));

        List<Order.Item> items = new ArrayList<>();
        List<Document> itemDocuments = document.getList("items", Document.class);
        if (itemDocuments != null) {
            for (Document itemDocument : itemDocuments) {
                Order.Item item = new Order.Item();
                item.setItemId(itemDocument.getString("itemId"));
                item.setName(itemDocument.getString("name"));
                item.setQuantity(itemDocument.getInteger("quantity", 0));
                item.setPrice(itemDocument.getDouble("price"));
                items.add(item);
            }
        }
        order.setItems(items);
        return order;
    }
}

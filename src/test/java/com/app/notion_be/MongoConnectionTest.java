package com.app.notion_be;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.junit.jupiter.api.Test;

public class MongoConnectionTest {

    @Test
    public void testMongoConnection() {
        String connectionString = "mongodb+srv://madhusudhanrao391_db_user:VWkrS2sqSjvZnhKn@notion.36bziup.mongodb.net/notion_app?retryWrites=true&w=majority&appName=notion";
        
        try {
            System.out.println("Testing MongoDB connection...");
            MongoClient mongoClient = MongoClients.create(connectionString);
            MongoDatabase database = mongoClient.getDatabase("notion_app");
            
            // Test basic operation
            database.runCommand(new Document("ping", 1));
            System.out.println("✓ MongoDB connection successful!");
            
            // Check if users collection exists
            MongoCollection<Document> collection = database.getCollection("users");
            long count = collection.countDocuments();
            System.out.println("✓ Users collection accessible. Current document count: " + count);
            
            mongoClient.close();
        } catch (Exception e) {
            System.err.println("✗ MongoDB connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

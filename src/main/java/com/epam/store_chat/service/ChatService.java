package com.epam.store_chat.service;

import com.epam.store_chat.repository.ProductRepository;
import com.google.genai.Chat;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

//    @Value("${gemini.api.key}")
    String API_KEY = "AIzaSyDJ7X2yVlwECsN0w1rj-6In4ErQkAlBKzY";

    String dbSchema = "1. Tables already created and their confirmed columns:\n" +
            "- product table columns: "+ getProductTableColumns()+ "\n" +
            "- customer table columns: "+ getCustomerTableColumns()+ "\n" +
            "- sale table columns:" + getSaleTableColumns()+ "\n" +
            "- order_items table columns:" + getOrderItemsColumns()+ "\n" +
            "- sale_orders (auto-generated join table) columns: sale_sale_id, orders_order_item_id \n" +
            "2. Constraints:\n" +
            "- Use only the specified columns and do not add any columns nor the foreign key columns which are not mentioned"+
            "- Consider only these department : Electronics,Audio,Furniture,Health,Kitchen,Computers,Travel,Appliances";

    Client chatClient = Client.builder().apiKey(API_KEY).build();

    Chat chat = chatClient.chats.create(
            "gemini-2.5-flash",
            GenerateContentConfig.builder()
                    .systemInstruction(Content.fromParts(Part.fromText(dbSchema)))
                    .build()
    );

    @Autowired
    ProductRepository productRepo;

    public String getResponse(String query) {

        String prompt = "Provide the exact SQL query only nothing else for " + query;
        GenerateContentResponse response = chat.sendMessage(prompt);

        return response.text();
    }

    private String getObjectType(String response) {
        String[] words = response.split("\\s+");
        String type = "";

        for (int i = 0; i < words.length; i++) {
            if (words[i].equalsIgnoreCase("FROM")) {
                type = words[i+1];
                break;
            }
        }

        return type;
    }

    public Map<String, List<Object[]>> extractQueryResponse(String query) {
        String dynamicQuery = getResponse(query);
        Map<String, List<Object[]>> result = new HashMap<>();

        int selectIndex = dynamicQuery.toUpperCase().indexOf("SELECT");
        int semicolonIndex = dynamicQuery.indexOf(";");

        dynamicQuery = dynamicQuery.substring(selectIndex, semicolonIndex);
        List<Object[]> rows = productRepo.generateResultsForQuery(dynamicQuery);
        result.put(getObjectType(dynamicQuery), rows);

        return result;
    }

    private String getProductTableColumns() {
        return  "prod_id, name, prod_desc, double price, department, brand, stock_quantity";
    }

    private String getCustomerTableColumns() {
        return  "customer_id, customer_name, String gender, @OneToMany(mappedBy = \"customer\", cascade = CascadeType.ALL) List<Sale> sales";
    }

    private String getSaleTableColumns() {
        return "sale_id, LocalDate sale_date, Double total_price, @ManyToOne(cascade = CascadeType.PERSIST) @JoinColumn(name = customer_id) Long customer_id, @OneToMany(cascade = CascadeType.PERSIST) List<order_items> orders";
    }

    private String getOrderItemsColumns() {
        return "order_item_id, quantity, sub_total,unit_price, @JoinColumn(name = \"product_id\") Product product";
    }
}

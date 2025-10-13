package com.epam.store_chat.service;

import com.epam.store_chat.model.Product;
import com.epam.store_chat.repository.ProductRepo;
import com.epam.store_chat.repository.ProductRepository;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatService {

//    @Value("${gemini.api.key}")
    String API_KEY = "AIzaSyDJ7X2yVlwECsN0w1rj-6In4ErQkAlBKzY";

    Client chatClient = Client.builder().apiKey(API_KEY).build();

    @Autowired
    ProductRepository productRepo;


    public String getResponse(String query) {

        String prompt = "Provide the exact SQL query only nothing else for " + query + " with the following these instructions:\n\n" +
                "1. Tables already created and their confirmed columns:\n" +
                "- product table columns: "+ getProductTableColumns()+ "\n" +
                "- customer table columns: "+ getCustomerTableColumns()+ "\n" +
                "- sale table columns:" + getSaleTableColumns()+ "\n" +
                "- order_items table columns:" + getOrderItemsColumns()+ "\n" +
                "- sale_orders (auto-generated join table) columns: sale_sale_id, orders_order_item_id \n" +
                "2. Constraints:\n" +
                "- Use only the specified columns and do not add any columns nor the foreign key columns which are not mentioned";


        GenerateContentResponse response =
                chatClient.models.generateContent("gemini-2.5-flash", prompt, null);

        System.out.println(response.text());

        return response.text();
    }

    public List<Product> extractProductQueryResponse(String query) {
        String dynamicQuery = getResponse(query);

        int selectIndex = dynamicQuery.toUpperCase().indexOf("SELECT");
        int semicolonIndex = dynamicQuery.indexOf(";");

        dynamicQuery = dynamicQuery.substring(selectIndex, semicolonIndex);

        return productRepo.generateProductsResultsForQuery(dynamicQuery);
    }

    public List<Object> extractQueryResponse(String query) {
        String dynamicQuery = getResponse(query);

        int selectIndex = dynamicQuery.toUpperCase().indexOf("SELECT");
        int semicolonIndex = dynamicQuery.indexOf(";");

        dynamicQuery = dynamicQuery.substring(selectIndex, semicolonIndex);

        return productRepo.generateResultsForQuery(dynamicQuery);
    }

    private String getProductTableColumns() {
        return  "prod_id, name, prod_desc, double price, department, brand, stock_quantity";
    }

    private String getCustomerTableColumns() {
        return  "customer_id, customer_name, String gender, @OneToMany(mappedBy = \"customer\", cascade = CascadeType.ALL) List<Sale> sales";
    }

    private String getSaleTableColumns() {
//        return  "Long prod_id, name, prod_desc, double price, department, brand, stock_quantity";
        return "sale_id, LocalDate sale_date, Double total_price, @ManyToOne(cascade = CascadeType.PERSIST) @JoinColumn(name = customer_id) Customer customer, @OneToMany(cascade = CascadeType.PERSIST) List<order_items> orders";
    }

    private String getOrderItemsColumns() {
        return "order_item_id, quantity, sub_total,unit_price, @JoinColumn(name = \"product_id\") Product product";
    }
}

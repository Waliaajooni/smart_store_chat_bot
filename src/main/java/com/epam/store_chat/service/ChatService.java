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

//    @Value("gemini.api-key")
    String API_KEY = "AIzaSyDJ7X2yVlwECsN0w1rj-6In4ErQkAlBKzY";

    Client chatClient = Client.builder().apiKey(API_KEY).build();

    @Autowired
    ProductRepository productRepo;

//    public ChatService(Client.Builder builder) {
//        this.chatClient = builder.build();
//    }

    public String getResponse(String query) {
        String productTableColumns = getProductTableColumns();

        String prompt = "just give sql query only nothing else for : " + query + "with product columns " + productTableColumns + "assuming product table is created";

        GenerateContentResponse response =
                chatClient.models.generateContent("gemini-2.5-flash", prompt, null);

        return response.text();
    }

    public List<Product> extractQueryResponse(String query) {
        String dynamicQuery = getResponse(query);

        int selectIndex = dynamicQuery.toUpperCase().indexOf("SELECT");
        int semicolonIndex = dynamicQuery.indexOf(";");

        dynamicQuery = dynamicQuery.substring(selectIndex, semicolonIndex);

        return productRepo.generateResultsForQuery(dynamicQuery);
    }

    private String getProductTableColumns() {
        return  "Long prod_id, name, prod_desc, double price, department, brand, stock_quantity";
    }

}

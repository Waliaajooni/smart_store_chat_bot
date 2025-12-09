package com.epam.store_chat.service;

import com.epam.store_chat.model.Customer;
import com.epam.store_chat.model.Product;
import com.epam.store_chat.model.Sale;
import com.epam.store_chat.repository.CustomerRepo;
import com.epam.store_chat.repository.ProductRepository;
import com.epam.store_chat.repository.SaleRepository;
import com.google.genai.Chat;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import jakarta.persistence.Tuple;
import jakarta.persistence.TupleElement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class ChatService {

//    @Value("${gemini.api.key}")
    String API_KEY = "XXXXXX";

    String dbSchema = "1. Tables already created and their confirmed columns:\n" +
            "- product table columns: "+ getProductTableColumns()+ "\n" +
            "- customer table columns: "+ getCustomerTableColumns()+ "\n" +
            "- sale table columns:" + getSaleTableColumns()+ "\n" +
            "- order_items table columns:" + getOrderItemsColumns()+ "\n" +
            "- sale_orders (auto-generated join table) columns: sale_sale_id, orders_order_item_id \n" +
            "2. Constraints:\n" +
            "- Use only the specified columns and do not add any columns nor the foreign key columns which are not mentioned"+
            "- give all the columns of required table strictly in order " +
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

    @Autowired
    CustomerRepo customerRepo;

    @Autowired
    SaleRepository saleRepo;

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

    public Map<String, List<Tuple>> extractQueryResponse1(String query) {
        String dynamicQuery = getResponse(query);
        Map<String, List<Tuple>> result = new HashMap<>();

        int selectIndex = dynamicQuery.toUpperCase().indexOf("SELECT");
        int semicolonIndex = dynamicQuery.indexOf(";");

        dynamicQuery = dynamicQuery.substring(selectIndex, semicolonIndex);
        List<Tuple> rows = productRepo.generateResultsForQuery1(dynamicQuery);
        result.put(getObjectType(dynamicQuery), rows);

        return result;
    }


    public Map<String, List<Object>> extractResponse1(String query) {

        Map<String, List<Object>> result = new HashMap<>();
        Map<String, List<Tuple>> queryResponse = extractQueryResponse1(query);

        String type = "";
        List<Tuple> rows = new ArrayList<>();

        for (Map.Entry<String, List<Tuple>> entry : queryResponse.entrySet()) {
            type = entry.getKey().toLowerCase();
            rows = entry.getValue();
        }

        List<Object> finalResults = new ArrayList<>();

        for (Tuple tuple : rows) {

            Map<String, Object> dynamicRow = new LinkedHashMap<>();
            for (TupleElement<?> element : tuple.getElements()) {

                String colName = element.getAlias();   // column/alias name
                Object value = tuple.get(colName);     // value

                dynamicRow.put(colName, value);
            }

            finalResults.add(dynamicRow);
        }

        result.put(type, finalResults);
        return result;
    }


    public Map<String, List<Object>> extractResponse(String query) {
        Map<String, List<Object>> result = new HashMap<>();
        Map<String, List<Object[]>> queryResponse = extractQueryResponse(query);
        List<Object[]> rows = new ArrayList<>();
        String type = "";

        for (Map.Entry<String, List<Object[]>> entry : queryResponse.entrySet()) {
            type = entry.getKey();
            rows = entry.getValue();
        }

        type = type.toLowerCase();

        List<Object> results = new ArrayList<>();

        for (Object[] row : rows) {
            switch (type) {
                case "product":
                    Product product = new Product();
                    product.setProductId(((Number) row[0]).longValue());
                    product.setName((String) row[1]);
                    product.setProductDesc((String) row[2]);
                    product.setPrice(((Number) row[3]).doubleValue());
                    product.setDepartment((String) row[4]);
                    product.setBrand((String) row[5]);
                    product.setStockQuantity(((Number) row[6]).longValue());
                    results.add(product);
                    break;
                case "sale":
                    Sale sale = new Sale();
                    sale.setSaleId(((Number) row[0]).longValue());
                    sale.setSaleDate(((Date) row[1]).toLocalDate());
                    sale.setTotalAmount(((Number) row[2]).doubleValue());
                    Customer customer = new Customer();
                    customer.setCustomerId(((Number) row[3]).longValue());
                    sale.setCustomer(customer);
                    results.add(sale);
                    break;

                case "customer" :
                    Long customerId = ((Number) row[0]).longValue();

                    Customer existingCustomer = null;
                    for (Object obj : results) {
                        Customer c = (Customer) obj;
                        if (c.getCustomerId().equals(customerId)) {
                            existingCustomer = c;
                            break;
                        }
                    }

                    if (existingCustomer == null) {
                        existingCustomer = new Customer(
                                customerId,
                                (String) row[1],
                                (String) row[2]
                        );
                        existingCustomer.setSales(new ArrayList<>());
                        results.add(existingCustomer);
                    }

                    if (row.length > 3 && row[3] != null) {
                        // Sale data included in this same row → attach directly
                        Sale saleObj = new Sale();
                        saleObj.setSaleId(((Number) row[3]).longValue());
                        saleObj.setSaleDate(((Date) row[4]).toLocalDate());
                        saleObj.setTotalAmount(((Number) row[5]).doubleValue());
                        existingCustomer.getSales().add(saleObj);

                    } else {
                        if (existingCustomer.getSales().isEmpty()) {
                            List<Object[]> customerSalesObjects =
                                    customerRepo.findSalesByCustomerId(customerId);

                            for (Object[] saleObject : customerSalesObjects) {
                                Sale saleObj = new Sale();
                                saleObj.setSaleId(((Number) saleObject[0]).longValue());
                                saleObj.setSaleDate(((Date) saleObject[1]).toLocalDate());
                                saleObj.setTotalAmount(((Number) saleObject[2]).doubleValue());
                                existingCustomer.getSales().add(saleObj);
                            }
                        }
                    }
                    break;

                default:
                    type = "text";
                    results.add(row[0]);
                    break;
            }
        }

        result.put(type, results);

        return result;
    }

    private String getProductTableColumns() {
        return  "prod_id, name, prod_desc, double price, department, brand, int store, stock_quantity";
    }

    private String getCustomerTableColumns() {
        return  "customer_id, customer_name, String gender, @OneToMany(mappedBy = \"customer\", cascade = CascadeType.ALL) List<Sale> sales";
    }

    private String getSaleTableColumns() {
        return "sale_id, LocalDate sale_date, Double total_price, @ManyToOne(cascade = CascadeType.PERSIST) @JoinColumn(name = customer_id) Long customer_id, @OneToMany(cascade = CascadeType.PERSIST) List<order_items> orders";
    }

    private String getOrderItemsColumns() {
        return "order_item_id, quantity, sub_total,unit_price, @JoinColumn(name = \"product_id\") Long product_id";
    }
}

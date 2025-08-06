package com.example.app1.customer_orders_app;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.Paths;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.app1.customer_orders_app.entity.Customer;
import com.example.app1.customer_orders_app.entity.Order;
import com.example.app1.customer_orders_app.repository.CustomerRepository;
import com.example.app1.customer_orders_app.repository.OrderRepository;

@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public DataLoader(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        String userCsv = Paths.get("src/main/resources/users.csv").toAbsolutePath().toString();
        String orderCsv = Paths.get("src/main/resources/orders.csv").toAbsolutePath().toString();

        // Load Customers
        try (BufferedReader br = new BufferedReader(new FileReader(userCsv))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",");
                try {
                    Customer customer = new Customer();
                    customer.setId(Long.parseLong(fields[0]));
                    customer.setName(fields[1]);
                    customer.setEmail(fields[2]);
                    customerRepository.save(customer);
                } catch (Exception e) {
                    System.out.println("Skipping invalid customer row: " + line);
                }
            }
        }

        // Load Orders
        try (BufferedReader br = new BufferedReader(new FileReader(orderCsv))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",");
                try {
                    Order order = new Order();
                    order.setId(Long.parseLong(fields[0]));
                    order.setProduct(fields[1]);

                    long customerId = Long.parseLong(fields[2]);
                    double amount = Double.parseDouble(fields[3]);

                    Customer customer = customerRepository.findById(customerId).orElse(null);
                    if (customer == null) {
                        System.out.println("Skipping order due to missing customer: " + customerId);
                        continue;
                    }

                    order.setAmount(amount);
                    order.setCustomer(customer);
                    orderRepository.save(order);

                } catch (NumberFormatException e) {
                    System.out.println("Skipping row due to number format issue: " + line);
                } catch (Exception e) {
                    System.out.println("Skipping invalid order row: " + line);
                }
            }
        }
    }
}

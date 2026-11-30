package org.example.menu;

import org.example.config.AppConfig;
import org.example.model.*;
import org.example.payment.PaymentMethod;
import org.example.payment.PaymentMethodFactory;
import org.example.payment.PaymentProcessor;
import org.example.repository.OrderRepository;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final PaymentProcessor paymentProcessor = new PaymentProcessor();
    private final String currency = AppConfig.getInstance().getCurrency();
    private final OrderRepository orderRepository = new OrderRepository();

    private Order currentOrder;

    public void start() {
        AppConfig config = AppConfig.getInstance();
        System.out.println("Welcome to " + config.getApplicationName());

        boolean running = true;
        while (running) {
            printMenu();

            int option = readInt("Choose an option: ");

            switch (option) {
                case 1 -> {
                    try {
                        createOrder();
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 2 -> addItem();
                case 3 -> viewOrder();
                case 4 -> {
                    try {
                        payOrder();
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 5 -> listOrders();
                case 6 -> selectOrder();
                case 0 -> running = false;
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void createOrder() {
        System.out.println("Customer name:");
        String customerName = scanner.nextLine();

        int id = orderRepository.nextId();
        currentOrder = Order.builder()
                .id(id)
                .customerName(customerName)
                .build();

        orderRepository.save(currentOrder);
        System.out.println("Order #" + id + " created for " + customerName);
    }

    private void addItem() {
        if (hasNoOrder()) return;

        System.out.println("Item name:");
        String itemName = scanner.nextLine();

        double price = readDouble("Price:");
        int quantity = readInt("Quantity:");

        try {
            currentOrder.addItem(new OrderItem(itemName, price, quantity));
            System.out.println("Item added to order");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewOrder() {
        if (hasNoOrder()) return;

        System.out.println("Order #" + currentOrder.getId());
        System.out.println("Customer: " + currentOrder.getCustomerName());
        System.out.println("Status: " + currentOrder.getStatus());
        System.out.println("Items:");

        for (OrderItem item : currentOrder.getItems()) {
            System.out.println("- " + item);
        }

        System.out.println("Basic price: " + currentOrder.calculateOriginalPrice() + " " + currency);
        System.out.println("Tax rate: " + AppConfig.getInstance().getTaxRate() * 100 + "%");
        System.out.println("Price with taxes: " + currentOrder.calculateWithTaxes() + " " + currency);
    }

    private void payOrder() {
        if (hasNoOrder()) return;

        if (currentOrder.isPaid()) {
            System.out.println("Order is already paid");
            return;
        }

        currentOrder.applyDiscount(chooseDiscount());

        System.out.println("""
                Select payment method:
                1. Credit Card
                2. PayPal
                3. Gift Card
                4. Crypto
                """);
        int option = readInt("Choose payment method:");

        PaymentMethod paymentMethod = switch (option) {
            case 1 -> createCreditCardPayment();
            case 2 -> createPaypalPayment();
            case 3 -> createGiftCardPayment();
            case 4 -> createCryptoPayment();
            default -> throw new IllegalArgumentException("Invalid payment method");
        };

        PaymentResult result = paymentProcessor.process(currentOrder, paymentMethod);
        System.out.println(result.getMessage());
    }

    private void listOrders() {
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }

        for (Order order : orders) {
            String activeMark = (order == currentOrder) ? " [ACTIVE]" : "";
            System.out.println("#" + order.getId()
                    + " | Customer: " + order.getCustomerName()
                    + " | Status: " + order.getStatus()
                    + " | Total: " + order.calculateWithTaxes() + " " + currency
                    + activeMark);
        }
    }

    private void selectOrder() {
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            System.out.println("No orders available to select.");
            return;
        }

        listOrders();
        int id = readInt("Enter order ID to select: ");
        Order selected = orderRepository.findById(id);

        if (selected == null) {
            System.out.println("Order with ID " + id + " not found.");
            return;
        }

        currentOrder = selected;
        System.out.println("Selected order #" + currentOrder.getId());
    }

    private PaymentMethod createCryptoPayment() {
        System.out.println("Crypto wallet private key: ");
        String privateKey = scanner.nextLine();

        double balance = readDouble("Wallet balance: ");
        return PaymentMethodFactory.createCryptoPayment(privateKey, balance);
    }

    private PaymentMethod createCreditCardPayment() {
        System.out.println("Card number (at least 12 numbers): ");
        String cardNumber = scanner.nextLine();

        System.out.println("Card holder name: ");
        String cardHolderName = scanner.nextLine();

        return PaymentMethodFactory.createCreditCardPayment(cardNumber, cardHolderName);
    }

    private PaymentMethod createPaypalPayment() {
        System.out.println("PayPal email (format: example@mail.com) ");
        String email = scanner.nextLine().trim();
        return PaymentMethodFactory.createPaypalPayment(email);
    }

    private PaymentMethod createGiftCardPayment() {
        System.out.println("Card code: ");
        String code = scanner.nextLine().trim();
        double balance = readDouble("Card balance: ");
        return PaymentMethodFactory.createGiftCardPayment(code, balance);
    }

    private void printMenu() {
        System.out.println("""
                1. Create order
                2. Add item to order
                3. View order
                4. Pay order
                5. List orders
                6. Select order
                0. Exit
                """);
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid number.");
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid number.");
            }
        }
    }

    private boolean hasNoOrder() {
        if (currentOrder == null) {
            System.out.println("No active order. Please create an order first.");
            return true;
        }
        return false;
    }

    private Discount chooseDiscount() {
        System.out.println("""
                Select payment discount type:
                1. Fixed amount discount
                2. Percentage discount
                0. No discount
                """);

        int option = readInt("Choose discount type:");

        return switch (option) {
            case 1 -> createFixedAmountDiscount();
            case 2 -> createPercentageDiscount();
            default -> new NoDiscount();
        };
    }

    private Discount createFixedAmountDiscount() {
        System.out.println("Enter discount code: ");
        String code = scanner.nextLine();
        double amount = readDouble("Choose discount amount: ");
        return new FixedAmountDiscount(code, amount);
    }

    private Discount createPercentageDiscount() {
        System.out.println("Enter discount code: ");
        String code = scanner.nextLine();
        double percentage = readDouble("Choose discount percentage (between 0 and 100): ");
        return new PercentageDiscount(code, percentage);
    }
}
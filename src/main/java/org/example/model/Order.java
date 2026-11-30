package org.example.model;

import org.example.config.AppConfig;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private final int id;
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private Discount discount = new NoDiscount();

    public Order(Builder builder) {
        this.id = builder.id;
        this.customerName = builder.customerName;
        this.items = builder.items;
        this.status = OrderStatus.NEW;
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (status == OrderStatus.PAID) {
            throw new IllegalStateException("Can't add items for already paid order.");
        }
        items.add(item);
    }

    public double calculateOriginalPrice() {
        double regularPrice = 0;
        for (OrderItem item : items) {
            regularPrice += item.calculateTotal();
        }
        return regularPrice;
    }

    public double calculateWithDiscount() {
        return discount.apply(calculateOriginalPrice());
    }

    public double calculateWithTaxes() {
        return calculateWithDiscount() + calculateWithDiscount() * AppConfig.getInstance().getTaxRate();
    }

    public void markAsPaid() {
        if (!(items.isEmpty())) {
            this.status = OrderStatus.PAID;
        } else {
            throw new IllegalStateException("Cannot mark empty order as paid.");
        }
    }

    public void applyDiscount(Discount discount) {
        this.discount = (discount != null) ? discount : new NoDiscount();
    }

    public boolean isPaid() {
        return this.status == OrderStatus.PAID;
    }

    public int getId() {
        return id;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int id;
        private String customerName;
        private final List<OrderItem> items = new ArrayList<>();

        public Builder id(int id) {
            if (id <= 0) {
                throw new IllegalArgumentException("Id must be greater than 0.");
            }
            this.id = id;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder addItem(OrderItem item) {
            this.items.add(item);
            return this;
        }

        public Order build() {
            if (id <= 0) {
                throw new IllegalArgumentException("Order id must be greater than 0.");
            }
            if (customerName == null || customerName.isBlank()) {
                throw new IllegalArgumentException("Customer name must not be blank.");
            }
            return new Order(this);
        }
    }
}
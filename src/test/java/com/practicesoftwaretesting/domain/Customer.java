package com.practicesoftwaretesting.domain;

import java.util.UUID;

public record Customer(String firstName, String lastName, String email, String password, Address address) {

    /** A customer that does not exist yet: unique email, so it never collides with shared demo accounts. */
    public static Customer random() {
        return new Customer("Test", "User", "test." + UUID.randomUUID() + "@example.com",
                "Pw-Test-8472!xQ", Address.sample());
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}

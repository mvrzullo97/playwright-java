package com.practicesoftwaretesting.domain;

public record Address(String street, String city, String state, String country, String postalCode) {

    public static Address sample() {
        return new Address("Main St 1", "Rome", "Lazio", "IT", "00100");
    }
}

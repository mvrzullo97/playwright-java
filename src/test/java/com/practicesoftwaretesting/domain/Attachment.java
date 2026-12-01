package com.practicesoftwaretesting.domain;

public record Attachment(String fileName, String content) {

    public static Attachment empty(String fileName) {
        return new Attachment(fileName, "");
    }
}

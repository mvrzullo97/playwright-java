package com.practicesoftwaretesting.domain;

import java.util.Optional;

public record ContactMessage(String firstName, String lastName, String email, String subject, String message,
                             Optional<Attachment> attachment) {

    public static ContactMessage valid() {
        return new ContactMessage("John", "Doe", "john.doe@example.com", "Customer service",
                "Hello, I would like more information about the availability of your tools.", Optional.empty());
    }

    public ContactMessage withEmail(String email) {
        return new ContactMessage(firstName, lastName, email, subject, message, attachment);
    }

    public ContactMessage withMessage(String message) {
        return new ContactMessage(firstName, lastName, email, subject, message, attachment);
    }

    public ContactMessage withAttachment(Attachment attachment) {
        return new ContactMessage(firstName, lastName, email, subject, message, Optional.of(attachment));
    }
}

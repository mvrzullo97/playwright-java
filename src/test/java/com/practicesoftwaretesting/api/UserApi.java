package com.practicesoftwaretesting.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.options.RequestOptions;
import com.practicesoftwaretesting.domain.Customer;
import io.qameta.allure.Step;

import java.util.Map;

import static org.assertj.core.api.BDDAssertions.then;

/** Test data setup through the REST API. The request context's baseURL is PlaywrightConfig.API_URL. */
public class UserApi {

    private final APIRequestContext api;

    public UserApi(APIRequestContext api) {
        this.api = api;
    }

    @Step("Register a new random customer via the API")
    public Customer registerRandomCustomer() {
        var customer = Customer.random();
        var address = customer.address();
        var response = api.post("/users/register", RequestOptions.create().setData(Map.of(
                "first_name", customer.firstName(),
                "last_name", customer.lastName(),
                "address", Map.of(
                        "street", address.street(),
                        "city", address.city(),
                        "state", address.state(),
                        "country", address.country(),
                        "postal_code", address.postalCode()),
                "phone", "0612345678",
                "dob", "1990-01-01",
                "email", customer.email(),
                "password", customer.password())));
        then(response.ok()).as("User registration failed: %s %s", response.status(), response.text()).isTrue();
        return customer;
    }
}

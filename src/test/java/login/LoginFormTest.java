package login;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import org.junit.jupiter.api.*;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * UI tests for the Login form on https://practicesoftwaretesting.com/auth/login
 */
class LoginFormTest {

    private static final String LOGIN_URL = "https://practicesoftwaretesting.com/auth/login";

    private static final String REGISTER_API = "https://api.practicesoftwaretesting.com/users/register";

    // A fresh user is registered for every run: the shared demo accounts
    // (e.g. customer@practicesoftwaretesting.com) can be locked by other people's failed attempts.
    private static final String USER_EMAIL = "login.test." + UUID.randomUUID() + "@example.com";
    private static final String USER_PASSWORD = "Pw-Test-8472!xQ";
    private static final String USER_FULL_NAME = "Test User";

    private static Playwright playwright;
    private static Browser browser;

    private BrowserContext context;
    private Page page;

    @BeforeAll
    static void launchBrowserAndRegisterUser() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch();
        registerUser();
    }

    private static void registerUser() {
        APIRequestContext api = playwright.request().newContext();
        try {
            APIResponse response = api.post(REGISTER_API, RequestOptions.create().setData(Map.of(
                    "first_name", "Test",
                    "last_name", "User",
                    "address", Map.of(
                            "street", "Main St 1",
                            "city", "Rome",
                            "state", "Lazio",
                            "country", "IT",
                            "postal_code", "00100"),
                    "phone", "0612345678",
                    "dob", "1990-01-01",
                    "email", USER_EMAIL,
                    "password", USER_PASSWORD)));
            Assertions.assertTrue(response.ok(),
                    "User registration failed: " + response.status() + " " + response.text());
        } finally {
            api.dispose();
        }
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    @BeforeEach
    void openLoginPage() {
        context = browser.newContext();
        page = context.newPage();
        page.navigate(LOGIN_URL);
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    // ---------- validation ----------

    @Test
    @DisplayName("Submitting an empty form shows 'required' errors for email and password")
    void emptyFormShowsRequiredErrors() {
        submit();

        assertThat(page.getByTestId("email-error")).hasText("Email is required");
        assertThat(page.getByTestId("password-error")).hasText("Password is required");
    }

    @Test
    @DisplayName("An invalid email format is rejected")
    void invalidEmailFormatIsRejected() {
        login("not-an-email", USER_PASSWORD);

        assertThat(page.getByTestId("email-error")).hasText("Email format is invalid");
    }

    @Test
    @DisplayName("A too-short password is rejected")
    void shortPasswordIsRejected() {
        login(USER_EMAIL, "ab");

        assertThat(page.getByTestId("password-error")).hasText("Password length is invalid");
        assertThat(page).hasURL(LOGIN_URL);
    }

    @Test
    @DisplayName("Unknown credentials show an 'Invalid email or password' error")
    void unknownCredentialsAreRejected() {
        // Uses a non-existent account on purpose, so no real demo account gets locked out
        login("nobody.loginformtest@example.com", "WrongPassword1!");

        assertThat(page.getByTestId("login-error")).hasText("Invalid email or password");
        assertThat(page).hasURL(LOGIN_URL);
    }

    // ---------- behaviour ----------

    @Test
    @DisplayName("The eye button toggles password visibility")
    void passwordVisibilityToggle() {
        Locator password = page.getByTestId("password");
        Locator toggle = page.locator("app-password-input button");

        password.fill("secret123");
        assertThat(password).hasAttribute("type", "password");

        toggle.click();
        assertThat(password).hasAttribute("type", "text");

        toggle.click();
        assertThat(password).hasAttribute("type", "password");
    }

    @Test
    @DisplayName("A valid customer logs in and lands on 'My account'")
    void validCustomerCanLogIn() {
        login(USER_EMAIL, USER_PASSWORD);

        assertThat(page).hasURL(Pattern.compile(".*/account$"));
        assertThat(page.getByTestId("page-title")).hasText("My account");
        assertThat(page.getByTestId("nav-menu")).containsText(USER_FULL_NAME);
    }

    // ---------- helpers ----------

    private void login(String email, String password) {
        page.getByTestId("email").fill(email);
        page.getByTestId("password").fill(password);
        submit();
    }

    private void submit() {
        page.getByTestId("login-submit").click();
    }
}

package contact;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.FilePayload;
import org.junit.jupiter.api.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * UI tests for the Contact form on https://practicesoftwaretesting.com/contact
 */
class ContactFormTest {

    private static final String CONTACT_URL = "https://practicesoftwaretesting.com/contact";
    private static final String VALID_MESSAGE =
            "Hello, I would like more information about the availability of your tools.";

    private static Playwright playwright;
    private static Browser browser;

    private BrowserContext context;
    private Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    @BeforeEach
    void openContactPage() {
        context = browser.newContext();
        page = context.newPage();
        page.navigate(CONTACT_URL);
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    // ---------- validation ----------

    @Test
    @DisplayName("Submitting an empty form shows a 'required' error for every mandatory field")
    void emptyFormShowsRequiredErrors() {
        submit();

        assertThat(page.getByTestId("first-name-error")).hasText("First name is required");
        assertThat(page.getByTestId("last-name-error")).hasText("Last name is required");
        assertThat(page.getByTestId("email-error")).hasText("Email is required");
        assertThat(page.getByTestId("subject-error")).hasText("Subject is required");
        assertThat(page.getByTestId("message-error")).hasText("Message is required");
    }

    @Test
    @DisplayName("An invalid email address is rejected")
    void invalidEmailIsRejected() {
        fillValidForm();
        page.getByTestId("email").fill("not-an-email");
        submit();

        assertThat(page.getByTestId("email-error")).hasText("Email format is invalid");
    }

    @Test
    @DisplayName("A message shorter than 50 characters is rejected")
    void shortMessageIsRejected() {
        fillValidForm();
        page.getByTestId("message").fill("a".repeat(49));
        submit();

        assertThat(page.getByTestId("message-error")).hasText("Message must be minimal 50 characters");
    }

    @Test
    @DisplayName("A non-empty .txt attachment is rejected")
    void nonEmptyAttachmentIsRejected() {
        fillValidForm();
        page.getByTestId("attachment").setInputFiles(
                new FilePayload("notes.txt", "text/plain", "some content".getBytes()));
        submit();

        assertThat(page.getByTestId("attachment-error")).hasText("File should be empty.");
    }

    @Test
    @DisplayName("Subject dropdown offers all expected options")
    void subjectDropdownHasExpectedOptions() {
        assertThat(page.locator("[data-test=subject] option:not([disabled])")).hasText(new String[]{
                "Customer service", "Webmaster", "Return", "Payments", "Warranty", "Status of my order"
        });
    }

    // ---------- happy paths (each sends a real message to the demo site) ----------

    @Test
    @DisplayName("A valid form is submitted successfully")
    void validFormIsSubmitted() {
        fillValidForm();

        Response response = page.waitForResponse(
                r -> r.url().endsWith("/messages") && r.request().method().equals("POST"),
                this::submit);

        Assertions.assertEquals(200, response.status());
        assertThat(page.getByText("Thanks for your message! We will contact you shortly.")).isVisible();
    }

    @Test
    @DisplayName("A message of exactly 50 characters is accepted (boundary)")
    void messageOfExactly50CharsIsAccepted() {
        fillValidForm();
        page.getByTestId("message").fill("a".repeat(50));
        submit();

        assertThat(page.getByTestId("message-error")).isHidden();
        assertThat(page.getByText("Thanks for your message! We will contact you shortly.")).isVisible();
    }

    @Test
    @DisplayName("An empty .txt attachment is accepted")
    void emptyTxtAttachmentIsAccepted() {
        fillValidForm();
        page.getByTestId("attachment").setInputFiles(
                new FilePayload("empty.txt", "text/plain", new byte[0]));
        submit();

        assertThat(page.getByTestId("attachment-error")).isHidden();
        assertThat(page.getByText("Thanks for your message! We will contact you shortly.")).isVisible();
    }

    // ---------- helpers ----------

    private void fillValidForm() {
        page.getByTestId("first-name").fill("John");
        page.getByTestId("last-name").fill("Doe");
        page.getByTestId("email").fill("john.doe@example.com");
        page.getByTestId("subject").selectOption("customer-service");
        page.getByTestId("message").fill(VALID_MESSAGE);
    }

    private void submit() {
        page.getByTestId("contact-submit").click();
    }
}

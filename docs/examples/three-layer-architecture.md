# Three-layer architecture: step → workflow → page/component

One vertical slice from the real code: "an invalid email is rejected by the contact form". Dependencies only point downward.

## Domain model: immutable records with factories and withers

```java
public record ContactMessage(String firstName, String lastName, String email, String subject, String message,
                             Optional<Attachment> attachment) {

    public static ContactMessage valid() {
        return new ContactMessage("John", "Doe", "john.doe@example.com", "Customer service",
                "Hello, I would like more information about the availability of your tools.", Optional.empty());
    }

    public ContactMessage withEmail(String email) {
        return new ContactMessage(firstName, lastName, email, subject, message, attachment);
    }
}
```

## Component object: a reusable UI piece, scoped to its root

```java
/** Password field with the "eye" button. Reused by login and registration. */
public class PasswordInput {
    private final Locator root;

    public PasswordInput(Page page) {
        // why: the eye button has no accessible name, so it can only be scoped through its Angular host element
        this.root = page.locator("app-password-input");
    }

    public Locator field()          { return root.getByLabel("Password"); }
    public void fill(String pw)     { field().fill(pw); }
    public void toggleVisibility()  { root.getByRole(AriaRole.BUTTON).click(); }
}
```

`FieldErrors` (validation messages: `data-test="<field>-error"`) and `NavBar` follow the same pattern.

## Page object: one page, its locators and actions, no assertions

```java
public class ContactPage {
    private final Page page;

    public ContactPage open() { page.navigate("/contact"); return this; }

    public ContactPage fill(ContactMessage message) {
        page.getByLabel("First name").fill(message.firstName());
        page.getByLabel("Last name").fill(message.lastName());
        page.getByLabel("Email address").fill(message.email());
        subject().selectOption(new SelectOption().setLabel(message.subject()));
        page.getByLabel("Message").fill(message.message());
        message.attachment().ifPresent(this::attach);
        return this;
    }

    public ContactPage submit() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Send")).click();
        return this;
    }

    public Locator confirmation() { return page.getByText("Thanks for your message! We will contact you shortly."); }
    public FieldErrors errors()   { return new FieldErrors(page); }
}
```

## Workflow: a business action, no locators, no assertions

```java
public class ContactWorkflow {
    private final Page page;

    @Step("Send a contact message")
    public ContactPage send(ContactMessage message) {
        return new ContactPage(page).fill(message).submit();
    }
}
```

## Step definition: build data, call one workflow, or assert

```java
@When("I send a contact message with the email {string}")
public void sendWithEmail(String email) {
    new ContactWorkflow(ctx.page()).send(ContactMessage.valid().withEmail(email));
}

@Then("I should see the {string} error {string}")          // CommonSteps, shared by all forms
public void shouldSeeError(String field, String message) {
    assertThat(new FieldErrors(ctx.page()).of(field)).hasText(message);
}
```

## Checklist when adding code

- Is there a locator in a step? Move it into a page or component.
- Is the same UI piece used on two pages? Extract a component.
- Does a step chain more than ~2 page calls? Extract a workflow method.
- Is there an assertion in a page or workflow? Return a `Locator` or record instead, and assert in the `Then` step.

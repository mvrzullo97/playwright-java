package com.practicesoftwaretesting.support;

import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AllureAttachments {

    private AllureAttachments() {
    }

    public static void screenshot(Page page, String name) {
        var png = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
        Allure.attachment(name, "image/png", new ByteArrayInputStream(png), AttachmentOptions.withFileExtension(".png"));
    }

    public static void trace(Path zip) {
        try (var in = Files.newInputStream(zip)) {
            Allure.attachment("Playwright trace", "application/zip", in, AttachmentOptions.withFileExtension(".zip"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

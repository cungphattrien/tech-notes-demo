package vn.moc.orderapi;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Gather the settings starting with "moc." in application.yml into one typed object.
// "discount" in the yml file matches the discount field here automatically (relaxed binding).
@ConfigurationProperties(prefix = "moc")
public record MocProperties(Discount discount) {

    public record Discount(long threshold, int percent) {
    }
}

package edu.utsa.cs3443.budgetbuddydeals.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * A subscription or discount the student is tracking.
 * My Subscriptions can show the service, cost, expiration, and status.
 * Savings History can total {@link #getAmountSaved()}.
 */
public class TrackedEntry {
    public static final String SUBSCRIPTION = "Subscription";
    public static final String DISCOUNT = "Discount";

    public static final String MONTHLY = "Monthly";
    public static final String YEARLY = "Yearly";
    public static final String ONE_TIME = "One-time";

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final String id;
    private final String entryType;
    private final String category;
    private final String brand;
    private final String details;
    private final double cost;
    private final String billingCycle;
    private final double amountSaved;
    private final LocalDate startDate;
    private final LocalDate expirationDate;
    private final String link;

    public TrackedEntry(String id, String entryType, String category, String brand,
                        String details, double cost, String billingCycle, double amountSaved,
                        LocalDate startDate, LocalDate expirationDate, String link) {
        this.id = id;
        this.entryType = entryType;
        this.category = category;
        this.brand = brand;
        this.details = details;
        this.cost = cost;
        this.billingCycle = billingCycle;
        this.amountSaved = amountSaved;
        this.startDate = startDate;
        this.expirationDate = expirationDate;
        this.link = link == null ? "" : link;
    }

    public String getId() {
        return id;
    }

    public String getEntryType() {
        return entryType;
    }

    public String getCategory() {
        return category;
    }

    public String getBrand() {
        return brand;
    }

    public String getDetails() {
        return details;
    }

    public double getCost() {
        return cost;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public double getAmountSaved() {
        return amountSaved;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public String getLink() {
        return link;
    }

    /** Cost the way My Subscriptions shows it, such as "$7.99/month". */
    public String getCostLabel() {
        String money = String.format("$%.2f", cost);
        if (MONTHLY.equals(billingCycle)) {
            return money + "/month";
        }
        if (YEARLY.equals(billingCycle)) {
            return money + "/year";
        }
        return money;
    }

    /** Expiration the way My Subscriptions shows it, such as "Oct 3, 2026". */
    public String getExpirationLabel() {
        return DISPLAY_DATE.format(expirationDate);
    }

    /**
     * Active, Expiring Soon (within 30 days), or Expired.
     * This is a visual reminder only. The app does not send notifications.
     */
    public String getStatus() {
        return getStatus(LocalDate.now());
    }

    public String getStatus(LocalDate today) {
        long daysLeft = ChronoUnit.DAYS.between(today, expirationDate);
        if (daysLeft < 0) {
            return "Expired";
        }
        if (daysLeft <= 30) {
            return "Expiring Soon";
        }
        return "Active";
    }
}


package edu.utsa.cs3443.budgetbuddydeals.model;

import java.time.LocalDate;

/**
 * Represents a user's subscription or discount.
 * Stores information used by the BudgetBuddy Dashboard.
 *
 * Kylie Wilson
 */
public class Subscription {

    // Information about the subscription or discount.
    private String name;
    private String type;
    private String details;

    // Savings information.
    private double monthlySavings;
    private double totalSaved;

    // Expiration and activity information.
    private LocalDate expirationDate;
    private boolean active;

    /**
     * Creates a new subscription or discount.
     */
    public Subscription(String name, String type, String details,
                        double monthlySavings, double totalSaved,
                        LocalDate expirationDate, boolean active) {

        this.name = name;
        this.type = type;
        this.details = details;
        this.monthlySavings = monthlySavings;
        this.totalSaved = totalSaved;
        this.expirationDate = expirationDate;
        this.active = active;
    }

    // Returns the name of the subscription or discount.
    public String getName() {
        return name;
    }

    // Returns the entry type.
    public String getType() {
        return type;
    }

    // Returns additional details.
    public String getDetails() {
        return details;
    }

    // Returns the monthly savings.
    public double getMonthlySavings() {
        return monthlySavings;
    }

    // Returns the total savings.
    public double getTotalSaved() {
        return totalSaved;
    }

    // Returns the expiration date.
    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    // Checks whether the entry is active.
    public boolean isActive() {
        return active;
    }

    // Updates whether the entry is active.
    public void setActive(boolean active) {
        this.active = active;
    }
}


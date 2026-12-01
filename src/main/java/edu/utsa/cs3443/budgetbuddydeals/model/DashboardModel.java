
package edu.utsa.cs3443.budgetbuddydeals.model;

import edu.utsa.cs3443.budgetbuddydeals.data.SubscriptionManager;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Handles Dashboard calculations and subscription information.
 *
 * Kylie Wilson
 */
public class DashboardModel {

    // Manages saved subscription and discount information.
    private final SubscriptionManager subscriptionManager;

    // Stores the user's subscriptions and discounts.
    private ArrayList<Subscription> subscriptions;

    /**
     * Creates the Dashboard model and loads saved entries.
     */
    public DashboardModel() {

        subscriptionManager = new SubscriptionManager();

        // Load the user's saved information.
        subscriptions = subscriptionManager.loadSubscriptions();
    }

    /**
     * Returns all saved subscriptions and discounts.
     */
    public ArrayList<Subscription> getSubscriptions() {
        return new ArrayList<>(subscriptions);
    }

    /**
     * Calculates the user's total savings.
     */
    public double getTotalSaved() {

        double total = 0;

        for (Subscription subscription : subscriptions) {

            if (subscription.isActive()) {
                total += subscription.getTotalSaved();
            }
        }

        return total;
    }

    /**
     * Counts the user's active discounts.
     */
    public int getActiveDiscountCount() {

        int count = 0;

        for (Subscription subscription : subscriptions) {

            if (subscription.isActive()
                    && subscription.getType().equalsIgnoreCase("Discount")) {
                count++;
            }
        }

        return count;
    }

    /**
     * Counts entries expiring within the next 30 days.
     */
    public int getUpcomingExpirationCount() {

        int count = 0;

        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysFromNow = today.plusDays(30);

        for (Subscription subscription : subscriptions) {

            LocalDate expiration = subscription.getExpirationDate();

            if (subscription.isActive()
                    && expiration != null
                    && !expiration.isBefore(today)
                    && !expiration.isAfter(thirtyDaysFromNow)) {
                count++;
            }
        }

        return count;
    }

    /**
     * Returns active entries expiring within the next 30 days.
     */
    public ArrayList<Subscription> getExpiringSoon() {

        ArrayList<Subscription> expiring = new ArrayList<>();

        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysFromNow = today.plusDays(30);

        for (Subscription subscription : subscriptions) {

            LocalDate expiration = subscription.getExpirationDate();

            if (subscription.isActive()
                    && expiration != null
                    && !expiration.isBefore(today)
                    && !expiration.isAfter(thirtyDaysFromNow)) {

                expiring.add(subscription);
            }
        }

        // Show the closest expiration date first.
        expiring.sort((first, second) ->
                first.getExpirationDate().compareTo(
                        second.getExpirationDate()
                )
        );

        return expiring;
    }

    /**
     * Adds a new subscription or discount.
     */
    public void addSubscription(Subscription subscription) {

        subscriptions.add(subscription);

        subscriptionManager.saveSubscriptions(subscriptions);
    }
}


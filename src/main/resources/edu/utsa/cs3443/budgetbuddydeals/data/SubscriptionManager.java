
package edu.utsa.cs3443.budgetbuddydeals.data;

import edu.utsa.cs3443.budgetbuddydeals.model.Subscription;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Loads and saves user subscriptions and discounts using a CSV file.
 *
 * Kylie Wilson
 */
public class SubscriptionManager {

    // Store the user's entries in a CSV file.
    private final File dataFile = new File(
            System.getProperty("user.home"),
            "BudgetBuddy/subscriptions.csv"
    );

    /**
     * Loads subscriptions and discounts from the CSV file.
     *
     * @return list of saved entries
     */
    public ArrayList<Subscription> loadSubscriptions() {

        ArrayList<Subscription> subscriptions = new ArrayList<>();

        // Return an empty list if the file does not exist yet.
        if (!dataFile.exists()) {
            return subscriptions;
        }

        // Read each row from the CSV file.
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(dataFile))) {

            String line;

            // Skip the CSV header.
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] values = line.split(",", -1);

                if (values.length != 7) {
                    continue;
                }

                Subscription subscription = new Subscription(
                        values[0],
                        values[1],
                        values[2],
                        Double.parseDouble(values[3]),
                        Double.parseDouble(values[4]),
                        LocalDate.parse(values[5]),
                        Boolean.parseBoolean(values[6])
                );

                subscriptions.add(subscription);
            }

        } catch (IOException | NumberFormatException |
                 java.time.format.DateTimeParseException e) {

            System.out.println("Error loading subscriptions: " +
                    e.getMessage());
        }

        return subscriptions;
    }

    /**
     * Saves all subscriptions and discounts to the CSV file.
     *
     * @param subscriptions entries to save
     */
    public void saveSubscriptions(
            ArrayList<Subscription> subscriptions) {

        // Create the BudgetBuddy folder if it does not exist.
        File parentFolder = dataFile.getParentFile();

        if (!parentFolder.exists()) {
            parentFolder.mkdirs();
        }

        // Write the entries to the CSV file.
        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(dataFile))) {

            // Write the CSV header.
            writer.println(
                    "name,type,details,monthlySavings,totalSaved,expirationDate,active"
            );

            for (Subscription subscription : subscriptions) {

                writer.println(
                        subscription.getName() + "," +
                                subscription.getType() + "," +
                                subscription.getDetails() + "," +
                                subscription.getMonthlySavings() + "," +
                                subscription.getTotalSaved() + "," +
                                subscription.getExpirationDate() + "," +
                                subscription.isActive()
                );
            }

        } catch (IOException e) {

            System.out.println("Error saving subscriptions: " +
                    e.getMessage());
        }
    }

    /**
     * Adds a new subscription or discount and saves the updated list.
     *
     * @param subscription entry to add
     */
    public void addSubscription(Subscription subscription) {

        ArrayList<Subscription> subscriptions = loadSubscriptions();

        subscriptions.add(subscription);

        saveSubscriptions(subscriptions);
    }
}


package edu.utsa.cs3443.budgetbuddydeals.model;

import java.io.*;
import java.util.ArrayList;

public class DealManager {
    private ArrayList<Deal> deals;

    public DealManager() {
        deals = new ArrayList<>();
    }

    // Load deals from the CSV file
    public void loadDeals() throws IOException {
        InputStream input = getClass().getResourceAsStream("/deals.csv");

        if (input == null) {
            throw new FileNotFoundException("deals.csv not found");
        }

        deals.clear();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input))) {

            String line;
            reader.readLine(); // Skip the header

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length == 6) {
                    Deal deal = new Deal(
                            data[0], data[1], data[2],
                            data[3], data[4], data[5]
                    );

                    deals.add(deal);
                }
            }
        }
    }

    // Return all available deals
    public ArrayList<Deal> getDeals() {
        return new ArrayList<>(deals);
    }

    // Search and filter deals
    public ArrayList<Deal> filterDeals(String keyword, String category) {

        ArrayList<Deal> results = new ArrayList<>();
        keyword = keyword.toLowerCase().trim();

        for (Deal deal : deals) {

            boolean matchesKeyword =
                    deal.getBrandName().toLowerCase().contains(keyword)
                            || deal.getTitle().toLowerCase().contains(keyword)
                            || deal.getDescription().toLowerCase().contains(keyword)
                            || deal.getCategory().toLowerCase().contains(keyword);

            boolean matchesCategory =
                    category.equalsIgnoreCase("All")
                            || deal.getCategory().equalsIgnoreCase(category);

            if (matchesKeyword && matchesCategory) {
                results.add(deal);
            }
        }

        return results;
    }
}

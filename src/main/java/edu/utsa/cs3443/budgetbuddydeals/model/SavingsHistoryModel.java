package edu.utsa.cs3443.budgetbuddydeals.model;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Savings History calculations. Reads the entries from data/entries.csv
 * (through EntryManager) and adds up the amountSaved of each one.
 *
 * Octavio Centeno
 */
public class SavingsHistoryModel
{

    private final EntryManager entryManager;
    private List<TrackedEntry> entries;

    public SavingsHistoryModel() {
        this(new EntryManager());
    }

    // Second constructor is so we can test with a different file.
    public SavingsHistoryModel(EntryManager entryManager)
    {
        this.entryManager = entryManager;
        reload();
    }

    // Read the file again so entries added since the last time show up.
    public void reload()
    {
        try {
            entries = entryManager.getEntries();
        } catch (IOException e) {
            System.out.println("Error loading entries: " + e.getMessage());
            entries = new ArrayList<>();
        }
    }

    public double getTotalSaved() {
        double total = 0;

        for (TrackedEntry entry : entries)
        {
            total += entry.getAmountSaved();
        }

        return total;
    }

    // An entry that saved $0 does not count as a redeemed deal.
    public int getDealsRedeemed()
    {
        int count = 0;
        for (TrackedEntry entry : entries)
        {
            if (entry.getAmountSaved() > 0)
            {
                count++;
            }
        }
        return count;
    }


    /**
     * Savings from entries that started this month.
     * The start date is treated as the day the discount was redeemed.
     */
    public double getSavedThisMonth()
    {
        double total = 0;
        LocalDate today = LocalDate.now();

        for (TrackedEntry entry : entries)
        {
            LocalDate start = entry.getStartDate();

            if (start.getYear() == today.getYear()
                    && start.getMonth() == today.getMonth())
            {
                total = total + entry.getAmountSaved();
            }
        }

        return total;
    }

    public ArrayList<String> getMonthLabels(int months) {
        return getMonthLabels(months, LocalDate.now());
    }

    // Month names for the chart, oldest first (like "Oct 2026").
    // minusMonths handles the year change, so Jan 2026 gives Dec 2025, Nov 2025.
    public ArrayList<String> getMonthLabels(int months, LocalDate today)
    {
        ArrayList<String> labels = new ArrayList<>();
        LocalDate thisMonth = today.withDayOfMonth(1);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM yyyy");

        for (int i = months - 1; i >= 0; i--)
        {
            labels.add(format.format(thisMonth.minusMonths(i)));
        }

        return labels;
    }

    public ArrayList<Double> getMonthTotals(int months) {
        return getMonthTotals(months, LocalDate.now());
    }

    /**
     * Running total saved as of the end of each month, oldest first.
     * This is the line on the chart, so it only goes up.
     */
    public ArrayList<Double> getMonthTotals(int months, LocalDate today)
    {
        ArrayList<Double> totals = new ArrayList<>();
        LocalDate thisMonth = today.withDayOfMonth(1);

        for (int i = months - 1; i >= 0; i--)
        {
            LocalDate monthStart = thisMonth.minusMonths(i);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            double total = 0;
            for (TrackedEntry entry : entries)
            {
                if (!entry.getStartDate().isAfter(monthEnd))
                {
                    total += entry.getAmountSaved();
                }
            }
            totals.add(total);
        }

        return totals;
    }

    // Newest entries that saved money, newest first.
    public ArrayList<TrackedEntry> getRecentEntries(int count)
    {
        ArrayList<TrackedEntry> recent = new ArrayList<>();

        for (TrackedEntry entry : entries)
        {
            if (entry.getAmountSaved() > 0)
            {
                recent.add(entry);
            }
        }

        recent.sort((first, second) ->
                second.getStartDate().compareTo(first.getStartDate())
        );

        while (recent.size() > count)
        {
            recent.remove(recent.size() - 1);
        }
        return recent;
    }

    // Everything that saved money (used by the See All page).
    public ArrayList<TrackedEntry> getAllEntries() {
        return getRecentEntries(entries.size());
    }
}

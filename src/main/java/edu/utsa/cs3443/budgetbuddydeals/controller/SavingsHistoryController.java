package edu.utsa.cs3443.budgetbuddydeals.controller;

import edu.utsa.cs3443.budgetbuddydeals.model.SavingsHistoryModel;
import edu.utsa.cs3443.budgetbuddydeals.view.SavingsHistoryView;

/**
 * Connects the Savings History model and view.
 * Octavio Centeno
 */
public class SavingsHistoryController
{

    private final SavingsHistoryModel model;
    private final SavingsHistoryView view;

    public SavingsHistoryController(SavingsHistoryView view) {
        this(view, new SavingsHistoryModel());
    }

    public SavingsHistoryController(SavingsHistoryView view,
                                    SavingsHistoryModel model)
    {
        this.view = view;
        this.model = model;

        view.getPeriodBox().setOnAction(event -> updateChart());
        view.getSeeAllButton().setOnAction(
                event -> view.showAllActivity(model.getAllEntries())
        );
        view.getBackButton().setOnAction(event -> view.showSummaryPage());
        refresh();
    }

    // Called every time the page is opened so new entries are included.
    public void refresh()
    {
        model.reload();

        view.showSummaryPage();
        view.updateSummary(
                model.getTotalSaved(),
                model.getDealsRedeemed(),
                model.getSavedThisMonth()
        );
        updateChart();
        view.showRecentActivity(model.getRecentEntries(4));
    }

    private void updateChart()
    {
        int months = getMonthsPicked();
        view.showChart(model.getMonthLabels(months), model.getMonthTotals(months));
    }

    // The choices look like "Last 6 Months", so the number is the second word.
    private int getMonthsPicked()
    {
        String choice = view.getPeriodBox().getValue();
        return Integer.parseInt(choice.split(" ")[1]);
    }

    public SavingsHistoryView getView() {
        return view;
    }
}

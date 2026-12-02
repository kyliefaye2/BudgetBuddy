package edu.utsa.cs3443.budgetbuddydeals.view;

import edu.utsa.cs3443.budgetbuddydeals.model.TrackedEntry;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Savings History page: three summary cards, a savings chart,
 * and a list of the newest savings (with a See All page).
 *
 * Octavio Centeno
 */
public class SavingsHistoryView extends BorderPane
{

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    // Icon outlines, drawn on a 24 x 24 grid.
    private static final String COIN_ICON =
            "M4 5 A8 3 0 0 1 20 5 A8 3 0 0 1 4 5 Z "
            + "M4 5 V11 A8 3 0 0 0 20 11 V5 "
            + "M4 11 V17 A8 3 0 0 0 20 17 V11";
    private static final String TAG_ICON =
            "M3 3 H11 L21 13 L13 21 L3 11 Z "
            + "M6 7 A1.5 1.5 0 1 1 9 7 A1.5 1.5 0 1 1 6 7 Z";

    private final Sidebar sidebar;

    private final Label totalSavedValue = new Label("$0.00");
    private final Label dealsRedeemedValue = new Label("0");
    private final Label thisMonthValue = new Label("$0.00");

    private final ComboBox<String> periodBox = new ComboBox<>();
    private final LineChart<String, Number> chart;

    private final VBox recentList = new VBox(10);
    private final VBox allList = new VBox(10);
    private final Button seeAllButton = new Button("See All");
    private final Button backButton = new Button("Back");

    // The normal page and the See All page take turns being shown.
    private VBox summarySection;
    private VBox allSection;

    public SavingsHistoryView()
    {
        getStyleClass().add("deals-page");

        CategoryAxis monthAxis = new CategoryAxis();
        monthAxis.setGapStartAndEnd(false);   // first month sits right on the left axis line
        NumberAxis dollarAxis = new NumberAxis();
        dollarAxis.setTickLabelFormatter(
                new NumberAxis.DefaultFormatter(dollarAxis, "$", null)
        );
        chart = new LineChart<>(monthAxis, dollarAxis);

        sidebar = new Sidebar("Savings History");
        setLeft(sidebar);
        setCenter(createMainContent());
    }

    public void setOnNavigate(Consumer<String> navigationHandler)
    {
        sidebar.setOnNavigate(navigationHandler);
    }

    private ScrollPane createMainContent()
    {
        Label heading = new Label("Savings History");
        heading.getStyleClass().add("page-heading");

        Label subtitle = new Label("Track how much you've saved over time");
        subtitle.getStyleClass().add("subtitle");

        // Same avatar as the Add Subscription page (styles are in add-subscription.css)
        Label initial = new Label("O");
        initial.getStyleClass().add("avatar-letter");
        StackPane avatar = new StackPane(initial);
        avatar.getStyleClass().add("avatar");

        Label greeting = new Label("Hi, Octavio");
        greeting.getStyleClass().add("greeting");

        HBox greetingBox = new HBox(10, avatar, greeting);
        greetingBox.setAlignment(Pos.CENTER_RIGHT);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(new VBox(5, heading, subtitle), headerSpacer, greetingBox);
        header.setAlignment(Pos.CENTER_LEFT);

        HBox cards = new HBox(16,
                createCard("Total Saved", totalSavedValue, COIN_ICON),
                createCard("Deals Redeemed", dealsRedeemedValue, TAG_ICON),
                createCard("This Month", thisMonthValue, COIN_ICON)
        );

        Label chartHeading = new Label("Your Savings Over Time");
        chartHeading.getStyleClass().add("savings-section-heading");

        periodBox.getItems().addAll(
                "Last 3 Months", "Last 6 Months", "Last 9 Months", "Last 12 Months"
        );
        periodBox.setValue("Last 6 Months");
        periodBox.getStyleClass().add("entry-field");   // dropdown look from the Add page
        periodBox.setPrefWidth(175);

        Region chartSpacer = new Region();
        HBox.setHgrow(chartSpacer, Priority.ALWAYS);

        HBox chartHeader = new HBox(chartHeading, chartSpacer, periodBox);
        chartHeader.setAlignment(Pos.CENTER_LEFT);

        chart.getStyleClass().add("savings-chart");
        chart.setLegendVisible(false);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);   // animation made the line jump when switching periods
        chart.setPrefHeight(280);


        Label recentHeading = new Label("Recent Activity");
        recentHeading.getStyleClass().add("savings-section-heading");
        seeAllButton.getStyleClass().add("see-all-link");
        seeAllButton.setGraphic(createArrow("M2 8 H14 M9 3 L14 8 L9 13"));
        seeAllButton.setContentDisplay(ContentDisplay.RIGHT);

        Region recentSpacer = new Region();
        HBox.setHgrow(recentSpacer, Priority.ALWAYS);

        HBox recentHeader = new HBox(recentHeading, recentSpacer, seeAllButton);
        recentHeader.setAlignment(Pos.CENTER_LEFT);

        summarySection = new VBox(22,
                cards, chartHeader, chart, recentHeader, recentList
        );

        // See All page: same spot for the link, but it goes back.
        Label allHeading = new Label("All Activity");
        allHeading.getStyleClass().add("savings-section-heading");
        backButton.getStyleClass().add("see-all-link");
        backButton.setGraphic(createArrow("M14 8 H2 M7 3 L2 8 L7 13"));
        backButton.setContentDisplay(ContentDisplay.LEFT);

        Region allSpacer = new Region();
        HBox.setHgrow(allSpacer, Priority.ALWAYS);

        HBox allHeader = new HBox(allHeading, allSpacer, backButton);
        allHeader.setAlignment(Pos.CENTER_LEFT);

        allSection = new VBox(22, allHeader, allList);
        allSection.setVisible(false);
        allSection.setManaged(false);

        VBox page = new VBox(22, header, summarySection, allSection);
        page.setPadding(new Insets(25, 32, 28, 32));
        page.getStyleClass().add("main-content");

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("deals-scroll");
        return scroll;
    }

    private HBox createCard(String titleText, Label valueLabel, String iconPath)
    {
        Label title = new Label(titleText);
        title.getStyleClass().add("savings-card-title");
        valueLabel.getStyleClass().add("savings-card-value");

        HBox card = new HBox(16, createIcon(iconPath), new VBox(2, title, valueLabel));
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("savings-card");
        card.setPrefWidth(200);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // Arrow drawn as a shape so the line is thick like the bold text.
    private SVGPath createArrow(String pathData)
    {
        SVGPath arrow = new SVGPath();
        arrow.setContent(pathData);
        arrow.getStyleClass().add("see-all-arrow");
        return arrow;
    }

    private StackPane createIcon(String pathData)
    {
        SVGPath shape = new SVGPath();
        shape.setContent(pathData);
        shape.setFill(Color.TRANSPARENT);
        shape.setStroke(Color.WHITE);
        shape.setStrokeWidth(1.2);
        shape.setScaleX(1.7);
        shape.setScaleY(1.7);

        StackPane box = new StackPane(shape);
        box.setMinSize(48, 48);
        box.setMaxSize(48, 48);
        return box;
    }

    public void updateSummary(double totalSaved, int dealsRedeemed,
                              double savedThisMonth) {
        totalSavedValue.setText(String.format("$%.2f", totalSaved));
        dealsRedeemedValue.setText(String.valueOf(dealsRedeemed));
        thisMonthValue.setText(String.format("$%.2f", savedThisMonth));
    }

    // months and totals line up by position (months.get(0) goes with totals.get(0)).
    public void showChart(ArrayList<String> months, ArrayList<Double> totals)
    {
        chart.getData().clear();

        XYChart.Series<String, Number> line = new XYChart.Series<>();
        for (int i = 0; i < months.size(); i++)
        {
            line.getData().add(new XYChart.Data<>(months.get(i), totals.get(i)));
        }

        chart.getData().add(line);
    }

    public void showRecentActivity(ArrayList<TrackedEntry> entries)
    {
        fillList(recentList, entries);
    }

    public void showAllActivity(ArrayList<TrackedEntry> entries)
    {
        fillList(allList, entries);
        summarySection.setVisible(false);
        summarySection.setManaged(false);
        allSection.setVisible(true);
        allSection.setManaged(true);
    }

    public void showSummaryPage()
    {
        allSection.setVisible(false);
        allSection.setManaged(false);
        summarySection.setVisible(true);
        summarySection.setManaged(true);
    }

    // Used for both the Recent Activity list and the See All list.
    private void fillList(VBox list, ArrayList<TrackedEntry> entries)
    {
        list.getChildren().clear();

        if (entries.isEmpty())
        {
            Label message = new Label(
                    "No savings yet. Add a discount or subscription to get started."
            );
            message.getStyleClass().add("empty-message");
            list.getChildren().add(message);
            return;
        }

        for (TrackedEntry entry : entries)
        {
            // "Apple" + "Education Pricing" shows as "Apple Education Pricing"
            String title = entry.getBrand();
            if (entry.getDetails() != null && !entry.getDetails().isBlank())
            {
                title = title + " " + entry.getDetails();
            }

            Label name = new Label(title);
            name.getStyleClass().add("recent-name");

            Label saved = new Label(
                    String.format("Saved $%.2f", entry.getAmountSaved())
            );
            saved.getStyleClass().add("recent-saved");
            saved.setMinWidth(130);

            Label date = new Label(DATE_FORMAT.format(entry.getStartDate()));
            date.getStyleClass().add("recent-date");
            date.setMinWidth(110);
            date.setAlignment(Pos.CENTER_RIGHT);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(20, name, spacer, saved, date);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("recent-row");
            list.getChildren().add(row);
        }
    }

    public ComboBox<String> getPeriodBox() { return periodBox; }

    public Button getSeeAllButton() {
        return seeAllButton;
    }

    public Button getBackButton() {
        return backButton;
    }
}

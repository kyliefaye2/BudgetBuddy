package edu.utsa.cs3443.budgetbuddydeals.view;

import edu.utsa.cs3443.budgetbuddydeals.model.EntryManager;
import edu.utsa.cs3443.budgetbuddydeals.model.TrackedEntry;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

public class TrackedEntriesView extends BorderPane {
    private final EntryManager manager;
    private final boolean savingsHistory;
    private final Sidebar sidebar;
    private final Label summary = new Label();
    private final TableView<TrackedEntry> table = new TableView<>();

    public TrackedEntriesView(EntryManager manager, boolean savingsHistory) {
        this.manager = manager;
        this.savingsHistory = savingsHistory;
        String title = savingsHistory ? "Savings History" : "My Subscriptions";
        sidebar = new Sidebar(title);
        setLeft(sidebar);
        getStyleClass().add("deals-page");

        Label heading = new Label(title);
        heading.getStyleClass().add("page-heading");
        summary.getStyleClass().add("greeting");
        summary.setVisible(savingsHistory);
        summary.managedProperty().bind(summary.visibleProperty());

        addColumn("Service", TrackedEntry::getBrand);
        addColumn("Type", TrackedEntry::getEntryType);
        if (savingsHistory) {
            addColumn("Start date", entry -> entry.getStartDate().toString());
            addColumn("Amount saved", entry -> money(entry.getAmountSaved()));
        } else {
            addColumn("Cost", TrackedEntry::getCostLabel);
            addColumn("Expiration", TrackedEntry::getExpirationLabel);
            addColumn("Status", TrackedEntry::getStatus);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox content = new VBox(16, heading, summary, table);
        content.setPadding(new Insets(30));
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(content);
    }

    public void setOnNavigate(Consumer<String> navigate) {
        sidebar.setOnNavigate(navigate);
    }

    public void refresh() {
        table.getItems().clear();
        summary.setText("");
        try {
            List<TrackedEntry> entries = manager.getEntries();
            if (savingsHistory) {
                entries = entries.stream()
                        .filter(entry -> entry.getAmountSaved() > 0)
                        .sorted(Comparator.comparing(TrackedEntry::getStartDate).reversed())
                        .toList();
                double total = entries.stream().mapToDouble(TrackedEntry::getAmountSaved).sum();
                summary.setText("Total recorded savings " + money(total));
            }
            table.getItems().setAll(entries);
            table.setPlaceholder(new Label(savingsHistory
                    ? "No savings recorded yet."
                    : "No subscriptions or discounts saved yet."));
        } catch (IOException ex) {
            table.setPlaceholder(new Label("Could not load saved entries. Reopen this page to try again."));
        }
    }

    private void addColumn(String title, Function<TrackedEntry, String> value) {
        TableColumn<TrackedEntry, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private static String money(double amount) {
        return String.format(Locale.US, "$%.2f", amount);
    }
}

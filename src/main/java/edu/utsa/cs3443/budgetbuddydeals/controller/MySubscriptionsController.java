package edu.utsa.cs3443.budgetbuddydeals.controller;

import edu.utsa.cs3443.budgetbuddydeals.model.EntryManager;
import edu.utsa.cs3443.budgetbuddydeals.model.TrackedEntry;
import edu.utsa.cs3443.budgetbuddydeals.view.MySubscriptionsView;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Coordinates loading, editing, and deleting subscriptions between
 * {@link MySubscriptionsView} and {@link EntryManager}.
 */
public class MySubscriptionsController {
    private final MySubscriptionsView view;
    private final EntryManager manager;

    private Runnable onAddSubscription;
    private Consumer<TrackedEntry> onEditEntry;

    public MySubscriptionsController(MySubscriptionsView view, EntryManager manager) {
        this.view = view;
        this.manager = manager;

        // Forward view actions to navigation/edit handlers.
        view.setOnAddSubscription(() -> {
            if (onAddSubscription != null) {
                onAddSubscription.run();
            }
        });

        view.setOnEditEntry(entry -> {
            if (onEditEntry != null) {
                onEditEntry.accept(entry);
            }
        });

        view.setOnDeleteEntry(this::deleteEntry);

        // Load initial data when created.
        refresh();
    }

    public void setOnAddSubscription(Runnable onAddSubscription) {
        this.onAddSubscription = onAddSubscription;
    }

    public void setOnEditEntry(Consumer<TrackedEntry> onEditEntry) {
        this.onEditEntry = onEditEntry;
    }

    /** Reloads entries from CSV and updates the view. */
    public void refresh() {
        try {
            List<TrackedEntry> subscriptions = manager.getEntries().stream()
                    .filter(e -> TrackedEntry.SUBSCRIPTION.equalsIgnoreCase(e.getEntryType()))
                    .collect(Collectors.toList());
            view.setEntries(subscriptions);
        } catch (IOException e) {
            showError("Unable to load subscriptions", e.getMessage());
        }
    }

    /** Deletes the selected entry and refreshes the list. */
    private void deleteEntry(TrackedEntry entry) {
        if (entry == null) {
            return;
        }
        try {
            manager.deleteEntry(entry.getId());
            refresh();
        } catch (IOException e) {
            showError("Unable to delete subscription", e.getMessage());
        }
    }

    /** Displays an error dialog if file operations fail. */
    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
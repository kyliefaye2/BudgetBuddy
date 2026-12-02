package edu.utsa.cs3443.budgetbuddydeals.controller;

import edu.utsa.cs3443.budgetbuddydeals.model.EntryManager;
import edu.utsa.cs3443.budgetbuddydeals.model.TrackedEntry;
import edu.utsa.cs3443.budgetbuddydeals.view.AddSubscriptionView;

import javafx.scene.control.DatePicker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.function.Consumer;

/**
 * Validates the add/edit entry form and stores the subscription or discount
 * in data/entries.csv through {@link EntryManager}.
 *
 * For the My Subscriptions page:
 *  - call {@link #editEntry(TrackedEntry)} (then show this view) to edit a row
 *  - call {@link #setOnSaved(Consumer)} to react after an entry is saved,
 *    e.g. go back to My Subscriptions and refresh the table
 */
public class AddSubscriptionController {
    private final AddSubscriptionView view;
    private final EntryManager manager;
    private TrackedEntry editing;
    private Consumer<TrackedEntry> onSaved;
    private boolean lastSaveWasEdit;

    public AddSubscriptionController(AddSubscriptionView view) {
        this(view, new EntryManager());
    }

    public AddSubscriptionController(AddSubscriptionView view, EntryManager manager) {
        this.view = view;
        this.manager = manager;
        view.getSaveButton().setOnAction(event -> save());
        view.getCancelEditButton().setOnAction(event -> startNewEntry());
    }

    /** Runs after every successful save with the stored entry. */
    public void setOnSaved(Consumer<TrackedEntry> onSaved) {
        this.onSaved = onSaved;
    }

    /** True if the most recent save changed an existing entry instead of adding one. */
    public boolean wasLastSaveAnEdit() {
        return lastSaveWasEdit;
    }

    /** Empties the form so a new entry can be added. */
    public void startNewEntry() {
        editing = null;
        view.clearForm();
        view.hideBanner();
        view.setEditMode(false);
    }

    /** Fills the form with an existing entry so the user can change it. */
    public void editEntry(TrackedEntry entry) {
        editing = entry;
        view.clearForm();
        view.hideBanner();
        view.setEditMode(true);
        view.getEntryTypeBox().setValue(entry.getEntryType());
        view.getCategoryBox().setValue(entry.getCategory());
        view.getBrandField().setText(entry.getBrand());
        view.getDetailsField().setText(entry.getDetails());
        view.getCostField().setText(String.format("%.2f", entry.getCost()));
        view.getBillingBox().setValue(entry.getBillingCycle());
        view.getSavingsField().setText(String.format("%.2f", entry.getAmountSaved()));
        view.getStartDatePicker().setValue(entry.getStartDate());
        view.getExpirationDatePicker().setValue(entry.getExpirationDate());
        view.getLinkField().setText(entry.getLink());
    }

    private void save() {
        view.hideBanner();
        view.clearErrors();

        String entryType = view.getEntryTypeBox().getValue();
        String category = view.getCategoryBox().getValue();
        String brand = text(view.getBrandField().getText());
        String details = text(view.getDetailsField().getText());
        String billing = view.getBillingBox().getValue();
        Double cost = parseMoney(view.getCostField().getText());
        Double amountSaved = parseMoney(view.getSavingsField().getText());
        LocalDate startDate = view.getStartDatePicker().getValue();
        LocalDate expirationDate = view.getExpirationDatePicker().getValue();
        String link = text(view.getLinkField().getText());

        boolean valid = true;

        if (entryType == null) {
            view.setFieldError(view.getEntryTypeBox(), "Select Subscription or Discount.");
            valid = false;
        }
        if (category == null) {
            view.setFieldError(view.getCategoryBox(), "Select a category.");
            valid = false;
        }
        if (brand.isEmpty()) {
            view.setFieldError(view.getBrandField(), "Enter the brand or service name.");
            valid = false;
        }
        if (details.isEmpty()) {
            view.setFieldError(view.getDetailsField(), "Describe the discount or student plan.");
            valid = false;
        }
        if (cost == null) {
            view.setFieldError(view.getCostField(), "Enter a cost like 7.99. Use 0 if it is free.");
            valid = false;
        } else if (billing == null) {
            view.setFieldError(view.getBillingBox(), "Select monthly, yearly, or one-time.");
            valid = false;
        }
        if (amountSaved == null) {
            view.setFieldError(view.getSavingsField(),
                    "Enter how many dollars this saves. Use 0 if it does not save money yet.");
            valid = false;
        }
        if (startDate == null) {
            view.setFieldError(view.getStartDatePicker(),
                    dateMessage(view.getStartDatePicker(), "Choose a start date."));
            valid = false;
        }
        if (expirationDate == null) {
            view.setFieldError(view.getExpirationDatePicker(),
                    dateMessage(view.getExpirationDatePicker(),
                            "Choose when student pricing ends or the plan renews."));
            valid = false;
        } else if (startDate != null && expirationDate.isBefore(startDate)) {
            view.setFieldError(view.getExpirationDatePicker(),
                    "Expiration must be on or after the start date.");
            valid = false;
        }
        if (link.isEmpty() || link.equals("https://") || link.equals("http://")) {
            link = "";
        } else if (!link.startsWith("http://") && !link.startsWith("https://")) {
            view.setFieldError(view.getLinkField(), "Link must start with http:// or https://.");
            valid = false;
        }

        if (!valid) {
            return;
        }

        TrackedEntry entry = new TrackedEntry(
                editing == null ? "" : editing.getId(),
                entryType,
                category,
                brand,
                details,
                cost,
                billing,
                amountSaved,
                startDate,
                expirationDate,
                link
        );

        try {
            boolean wasEditing = editing != null;
            lastSaveWasEdit = wasEditing;
            TrackedEntry saved = wasEditing
                    ? manager.updateEntry(entry)
                    : manager.addEntry(entry);
            startNewEntry();
            view.showSuccess((wasEditing ? "Updated " : "Saved ") + saved.getBrand()
                    + " · " + saved.getCostLabel()
                    + " · Expires " + saved.getExpirationLabel()
                    + " · " + saved.getStatus() + ".");
            if (onSaved != null) {
                onSaved.accept(saved);
            }
        } catch (IOException ex) {
            view.showFailure("Could not save this entry. " + ex.getMessage());
        }
    }

    private String text(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    private String dateMessage(DatePicker picker, String emptyMessage) {
        String typed = picker.getEditor().getText();
        if (typed != null && !typed.isBlank()) {
            return "Enter a date as mm/dd/yyyy.";
        }
        return emptyMessage;
    }

    private Double parseMoney(String text) {
        if (text == null) {
            return null;
        }
        String cleaned = text.trim().replace("$", "").replace(",", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        try {
            double value = Double.parseDouble(cleaned);
            if (value < 0 || Double.isInfinite(value)) {
                return null;
            }
            return Math.round(value * 100.0) / 100.0;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}

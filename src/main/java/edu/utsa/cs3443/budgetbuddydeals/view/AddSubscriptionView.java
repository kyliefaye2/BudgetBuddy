package edu.utsa.cs3443.budgetbuddydeals.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Form for saving a subscription or a student discount.
 */
public class AddSubscriptionView extends BorderPane {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final Sidebar sidebar;
    private final Map<Node, Label> errorLabels = new LinkedHashMap<>();

    private final ComboBox<String> entryTypeBox = new ComboBox<>();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final ComboBox<String> billingBox = new ComboBox<>();
    private final TextField brandField = new TextField();
    private final TextField detailsField = new TextField();
    private final TextField costField = new TextField();
    private final TextField savingsField = new TextField();
    private final DatePicker startDatePicker = new DatePicker();
    private final DatePicker expirationDatePicker = new DatePicker();
    private final TextField linkField = new TextField();
    private final Button saveButton = new Button("Save Entry");
    private final Button cancelEditButton = new Button("Cancel");
    private final Label banner = new Label();
    private final Label heading = new Label("Add New Entry");
    private final Label subtitle =
            new Label("Add a discount or subscription to keep track of it");

    public AddSubscriptionView() {
        getStyleClass().add("deals-page");

        sidebar = new Sidebar("Add Subscription");
        setLeft(sidebar);
        setCenter(createMainContent());
    }

    public void setOnNavigate(java.util.function.Consumer<String> navigationHandler) {
        sidebar.setOnNavigate(navigationHandler);
    }

    private ScrollPane createMainContent() {
        heading.getStyleClass().add("page-heading");
        subtitle.getStyleClass().add("subtitle");

        VBox headingBox = new VBox(5, heading, subtitle);

        Label initial = new Label("C");
        initial.getStyleClass().add("avatar-letter");
        StackPane avatar = new StackPane(initial);
        avatar.getStyleClass().add("avatar");

        Label greeting = new Label("Hi, Clarisse");
        greeting.getStyleClass().add("greeting");

        HBox greetingBox = new HBox(10, avatar, greeting);
        greetingBox.setAlignment(Pos.CENTER_RIGHT);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(headingBox, headerSpacer, greetingBox);
        header.setAlignment(Pos.CENTER_LEFT);

        banner.getStyleClass().add("form-banner");
        banner.setWrapText(true);
        banner.setMaxWidth(Double.MAX_VALUE);
        banner.setVisible(false);
        banner.setManaged(false);

        saveButton.getStyleClass().add("save-entry-button");
        saveButton.setDefaultButton(true);

        cancelEditButton.getStyleClass().add("cancel-edit-button");
        cancelEditButton.setVisible(false);
        cancelEditButton.setManaged(false);

        HBox actions = new HBox(12, cancelEditButton, saveButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox page = new VBox(22, header, banner, createForm(), spacer, actions);
        page.setPadding(new Insets(25, 32, 28, 32));
        page.getStyleClass().add("main-content");

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("deals-scroll");
        return scroll;
    }

    private GridPane createForm() {
        entryTypeBox.getItems().addAll("Subscription", "Discount");
        entryTypeBox.setPromptText("Select entry type");

        categoryBox.getItems().addAll(
                "Software", "Streaming", "Retail", "Food", "Travel", "Other"
        );
        categoryBox.setPromptText("Select category");

        billingBox.getItems().addAll("Monthly", "Yearly", "One-time");
        billingBox.setPromptText("Billing");

        brandField.setPromptText("e.g. Apple, Spotify");
        detailsField.setPromptText("e.g. 10% off with student ID");
        costField.setPromptText("e.g. 7.99");
        savingsField.setPromptText("e.g. 4.00 saved vs full price");
        linkField.setPromptText("https://");

        prepareCombo(entryTypeBox);
        prepareCombo(categoryBox);
        prepareCombo(billingBox);
        prepareText(brandField);
        prepareText(detailsField);
        prepareText(costField);
        prepareText(savingsField);
        prepareText(linkField);
        prepareDate(startDatePicker);
        prepareDate(expirationDatePicker);

        HBox.setHgrow(costField, Priority.ALWAYS);
        billingBox.setPrefWidth(150);
        billingBox.setMinWidth(140);
        HBox costRow = new HBox(10, costField, billingBox);
        costRow.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(28);
        grid.setVgap(16);

        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(left, right);

        grid.add(fieldGroup("Entry Type", true, entryTypeBox), 0, 0);
        grid.add(fieldGroup("Category", true, categoryBox), 1, 0);
        grid.add(fieldGroup("Brand / Service", true, brandField), 0, 1);
        grid.add(fieldGroup("Discount / Subscription Details", true, detailsField), 1, 1);
        grid.add(fieldGroup("Cost ($)", true, costRow), 0, 2);
        grid.add(fieldGroup("Amount Saved ($)", true, savingsField), 1, 2);
        grid.add(fieldGroup("Start Date", true, startDatePicker), 0, 3);
        grid.add(fieldGroup("Expiration / Renewal Date", true, expirationDatePicker), 1, 3);
        grid.add(fieldGroup("Link (optional)", false, linkField), 0, 4, 2, 1);

        return grid;
    }

    private void prepareCombo(ComboBox<String> box) {
        box.setMaxWidth(Double.MAX_VALUE);
        box.getStyleClass().add("entry-field");
    }

    private void prepareText(TextField field) {
        field.setMaxWidth(Double.MAX_VALUE);
        field.getStyleClass().add("entry-field");
    }

    private void prepareDate(DatePicker picker) {
        picker.setMaxWidth(Double.MAX_VALUE);
        picker.setPromptText("mm/dd/yyyy");
        picker.getStyleClass().add("entry-field");
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                if (date == null) {
                    return "";
                }
                return DATE_FORMAT.format(date);
            }

            @Override
            public LocalDate fromString(String value) {
                if (value == null || value.isBlank()) {
                    return null;
                }
                return LocalDate.parse(value.trim(), DATE_FORMAT);
            }
        });
    }

    private VBox fieldGroup(String name, boolean required, Node field) {
        Label label = new Label(name);
        label.getStyleClass().add("field-label");

        HBox labelRow = new HBox(label);
        if (required) {
            Label star = new Label(" *");
            star.getStyleClass().add("required-star");
            labelRow.getChildren().add(star);
        }

        Label error = new Label();
        error.getStyleClass().add("field-error");
        error.setWrapText(true);
        error.setVisible(false);
        error.setManaged(false);
        errorLabels.put(field, error);

        return new VBox(6, labelRow, field, error);
    }

    public ComboBox<String> getEntryTypeBox() {
        return entryTypeBox;
    }

    public ComboBox<String> getCategoryBox() {
        return categoryBox;
    }

    public ComboBox<String> getBillingBox() {
        return billingBox;
    }

    public TextField getBrandField() {
        return brandField;
    }

    public TextField getDetailsField() {
        return detailsField;
    }

    public TextField getCostField() {
        return costField;
    }

    public TextField getSavingsField() {
        return savingsField;
    }

    public DatePicker getStartDatePicker() {
        return startDatePicker;
    }

    public DatePicker getExpirationDatePicker() {
        return expirationDatePicker;
    }

    public TextField getLinkField() {
        return linkField;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getCancelEditButton() {
        return cancelEditButton;
    }

    /** Switches the heading and buttons between "add" and "edit" wording. */
    public void setEditMode(boolean editing) {
        heading.setText(editing ? "Edit Entry" : "Add New Entry");
        subtitle.setText(editing
                ? "Update the details of this discount or subscription"
                : "Add a discount or subscription to keep track of it");
        saveButton.setText(editing ? "Save Changes" : "Save Entry");
        cancelEditButton.setVisible(editing);
        cancelEditButton.setManaged(editing);
    }

    public void setFieldError(Node field, String message) {
        if (!field.getStyleClass().contains("invalid")) {
            field.getStyleClass().add("invalid");
        }

        Label error = errorLabels.get(field);
        if (error == null && field.getParent() != null) {
            error = errorLabels.get(field.getParent());
        }
        if (error == null) {
            return;
        }
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
    }

    public void clearErrors() {
        for (Node field : errorLabels.keySet()) {
            field.getStyleClass().remove("invalid");
            if (field instanceof Parent parent) {
                for (Node child : parent.getChildrenUnmodifiable()) {
                    child.getStyleClass().remove("invalid");
                }
            }
        }
        for (Label error : errorLabels.values()) {
            error.setText("");
            error.setVisible(false);
            error.setManaged(false);
        }
    }

    public void clearForm() {
        clearErrors();
        entryTypeBox.setValue(null);
        categoryBox.setValue(null);
        billingBox.setValue(null);
        brandField.clear();
        detailsField.clear();
        costField.clear();
        savingsField.clear();
        startDatePicker.setValue(null);
        expirationDatePicker.setValue(null);
        linkField.clear();
    }

    public void showSuccess(String message) {
        banner.getStyleClass().remove("error");
        if (!banner.getStyleClass().contains("success")) {
            banner.getStyleClass().add("success");
        }
        banner.setText(message);
        banner.setVisible(true);
        banner.setManaged(true);
    }

    public void showFailure(String message) {
        banner.getStyleClass().remove("success");
        if (!banner.getStyleClass().contains("error")) {
            banner.getStyleClass().add("error");
        }
        banner.setText(message);
        banner.setVisible(true);
        banner.setManaged(true);
    }

    public void hideBanner() {
        banner.setVisible(false);
        banner.setManaged(false);
    }
}

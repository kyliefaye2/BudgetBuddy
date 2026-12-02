package edu.utsa.cs3443.budgetbuddydeals.view;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * A small success message that appears in the top-right corner of the
 * window for a few seconds, then fades away (a "toast" notification).
 * Clicking it closes it early. Works on top of any page.
 */
public final class Toast {
    private static final Duration SHOW_TIME = Duration.seconds(4);
    private static final double MARGIN = 24;
    private static final double TOP_OFFSET = 70;

    private static Popup current;

    private Toast() {
    }

    public static void showSuccess(Window owner, String title, String message) {
        if (owner == null || !owner.isShowing()) {
            return;
        }
        if (current != null) {
            current.hide();
        }

        Label icon = new Label("✓");
        icon.getStyleClass().add("toast-icon");
        StackPane iconCircle = new StackPane(icon);
        iconCircle.getStyleClass().add("toast-icon-circle");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("toast-title");
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("toast-message");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(320);

        HBox box = new HBox(12, iconCircle, new VBox(3, titleLabel, messageLabel));
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("toast");
        box.setOpacity(0);

        Popup popup = new Popup();
        popup.getContent().add(box);
        popup.getScene().getStylesheets().add(
                Toast.class.getResource("/add-subscription.css").toExternalForm()
        );
        current = popup;

        // Show first so the toast knows its size, then move it to the top-right.
        popup.show(owner, owner.getX(), owner.getY());
        popup.setX(owner.getX() + owner.getWidth() - popup.getWidth() - MARGIN);
        popup.setY(owner.getY() + TOP_OFFSET);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), box);
        fadeIn.setToValue(1);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), box);
        fadeOut.setToValue(0);
        SequentialTransition animation =
                new SequentialTransition(fadeIn, new PauseTransition(SHOW_TIME), fadeOut);
        animation.setOnFinished(event -> close(popup));
        animation.play();

        box.setOnMouseClicked(event -> {
            animation.stop();
            close(popup);
        });
    }

    private static void close(Popup popup) {
        popup.hide();
        if (current == popup) {
            current = null;
        }
    }
}

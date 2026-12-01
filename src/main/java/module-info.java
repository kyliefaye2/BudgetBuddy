module edu.utsa.cs3443.budgetbuddydeals {
    requires javafx.controls;
    requires javafx.fxml;


    opens edu.utsa.cs3443.budgetbuddydeals to javafx.fxml;
    exports edu.utsa.cs3443.budgetbuddydeals;
}
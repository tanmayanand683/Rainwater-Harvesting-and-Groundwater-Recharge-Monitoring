package rwh.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import rwh.exception.DataAccessException;
import rwh.exception.InsufficientWaterException;
import rwh.exception.InvalidInputException;

import java.util.function.Function;

/** Small helpers shared by the tabs. */
final class UiUtil {
    private UiUtil() { }

    @FunctionalInterface
    interface Action { void run() throws Exception; }

    /** Runs a UI action and shows a friendly dialog for the application's exceptions. */
    static void run(Action action) {
        try {
            action.run();
        } catch (InvalidInputException | InsufficientWaterException | DataAccessException e) {
            error(e.getMessage());
        } catch (Exception e) {
            error("Unexpected error: " + e);
        }
    }

    static void error(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    static void info(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }

    /** Parses a number from a text field or throws InvalidInputException with a clear message. */
    static double number(TextField field, String label) {
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a number");
        }
    }

    /** Creates a text TableColumn from a value-extracting function. */
    static <T> TableColumn<T, String> col(String title, Function<T, String> getter) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        c.setPrefWidth(150);
        return c;
    }
}

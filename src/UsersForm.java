import javafx.application.Application;
import javafx.geometry.Insets; // Space around the edge of the form
import javafx.geometry.Pos; // Alignment
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox; // Drop-down list
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup; // Lets only one radio button be selected
import javafx.scene.layout.GridPane; // Arranges nodes in rows and columns
import javafx.scene.layout.HBox; // Arranges nodes side by side
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UsersForm extends Application {

    @Override
    public void start(Stage stage) {
        // Input Controls
        TextField usernameField = new TextField();

        ToggleGroup genderGroup = new ToggleGroup();
        RadioButton maleButton = new RadioButton("Male");
        RadioButton femaleButton = new RadioButton("Female");
        maleButton.setToggleGroup(genderGroup);
        femaleButton.setToggleGroup(genderGroup);
        HBox genderBox = new HBox(15, maleButton, femaleButton); // 15 px between them

        TextField mobileField = new TextField();
        mobileField.setPromptText("Eg: +254712345678"); // A grey hint shown while empty

        TextField emailField = new TextField();
        PasswordField passwordField = new PasswordField();
        PasswordField confirmField = new PasswordField();

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Viewer", "Administrator", "Manager");
        roleBox.setPromptText("Choose a role");

        // Buttons
        Button saveButton = new Button("Save");
        Button clearButton = new Button("Clear");
        HBox buttons = new HBox(10, saveButton, clearButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        // Shows whether the last save worked, and why not if it failed
        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(330);

        // What happens when Clear is clicked: empty every control
        clearButton.setOnAction(event -> {
            usernameField.clear();
            genderGroup.selectToggle(null);
            mobileField.clear();
            emailField.clear();
            passwordField.clear();
            confirmField.clear();
            roleBox.getSelectionModel().clearSelection();
            statusLabel.setText("");
        });

        // What happens when Save is clicked: insert the user and report the result
        saveButton.setOnAction(event -> {
            RadioButton chosen = (RadioButton) genderGroup.getSelectedToggle();
            String gender = (chosen == null) ? null : chosen.getText(); // null = none chosen

            try {
                saveUser(usernameField.getText(), gender, mobileField.getText(),
                         emailField.getText(), passwordField.getText(), roleBox.getValue());
                statusLabel.setStyle("-fx-text-fill: #1b5e20;"); // Dark green
                statusLabel.setText("Saved " + usernameField.getText() + " as " + roleBox.getValue() + ".");
                passwordField.clear(); // Don't leave the password sitting in the form
                confirmField.clear();
            } catch (SQLException e) {
                statusLabel.setStyle("-fx-text-fill: #b00020;"); // Dark red
                if ("23505".equals(e.getSQLState())) {
                    // 23505 is PostgreSQL's code for breaking a UNIQUE constraint
                    statusLabel.setText("Not saved: that username or email is already in use.");
                } else {
                    // Shows only the first line - the Detail line would reveal the whole row, including the hash
                    statusLabel.setText("Not saved: " + e.getMessage().lines().findFirst().orElse(""));
                }
            } catch (Exception e) {
                statusLabel.setStyle("-fx-text-fill: #b00020;");
                statusLabel.setText("Not saved: " + e.getMessage());
            }
        });

        // Layout: labels in column 0, controls in column 1
        GridPane grid = new GridPane();
        grid.setHgap(10); // Space between columns
        grid.setVgap(12); // Space between rows
        grid.setPadding(new Insets(20)); // Space around the whole form

        grid.addRow(0, new Label("Username:"), usernameField);
        grid.addRow(1, new Label("Gender:"), genderBox);
        grid.addRow(2, new Label("Mobile:"), mobileField);
        grid.addRow(3, new Label("Email:"), emailField);
        grid.addRow(4, new Label("Password:"), passwordField);
        grid.addRow(5, new Label("Confirm password:"), confirmField);
        grid.addRow(6, new Label("Role:"), roleBox);
        grid.add(buttons, 1, 7); // Column 1, row 7
        grid.add(statusLabel, 0, 8, 2, 1); // Column 0, row 8, spanning 2 columns

        stage.setTitle("NRTS - Add User");
        stage.setScene(new Scene(grid));
        stage.show();
    }

    static char[] dbPassword; // PostgreSQL password, typed once in the terminal

    public static void main(String[] args) {
        // Password is asked before the window opens
        dbPassword = System.console().readPassword("Password for nrts_app: ");
        launch(args);
    }
    
    // Insert one user.
    static void saveUser(String username, String gender, String mobile, String email, String password, String role) throws Exception{
        String url = "jdbc:postgresql://localhost:5432/nrts";
        String sql = "INSERT INTO users (username, gender, mobile, email, password_hash, role)" + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, "nrts_app", new String(dbPassword));
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, gender);
            ps.setString(3, mobile);
            ps.setString(4, email);
            ps.setString(5, PasswordHasher.hash(password)); // Only the hash is stored
            ps.setString(6, role);
            ps.executeUpdate(); 
        }
    }
}

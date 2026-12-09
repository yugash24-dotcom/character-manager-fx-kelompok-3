package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class CharacterController {

    @FXML
    private Label countLabel;

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<CharacterType> typeCombo;

    @FXML
    private Spinner<Integer> levelSpinner;

    @FXML
    private Label messageLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button resetButton;

    @FXML
    private VBox cardsBox;

    @FXML
    private Label averageLabel;

    @FXML
    private Label statusLabel;

    private final CharacterManager manager = new CharacterManager();

    @FXML
    public void initialize() {
        typeCombo.getItems().setAll(CharacterType.values());
        typeCombo.setValue(CharacterType.WARRIOR);

        SpinnerValueFactory<Integer> levelFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1);
        levelSpinner.setValueFactory(levelFactory);
        levelSpinner.setEditable(true);

        messageLabel.setText("");
        cardsBox.setSpacing(8.0);
        cardsBox.setPadding(new Insets(10.0));

        saveButton.setOnAction(event -> handleSave());
        resetButton.setOnAction(event -> handleReset());

        updateSummary();
    }

    private void handleSave() {
        String name = nameField.getText();
        CharacterType type = typeCombo.getValue();

        Integer level;
        try {
            // Memastikan angka yang diketik manual di Spinner ikut terbaca tanpa menekan Enter
            String editorText = levelSpinner.getEditor().getText();
            if (editorText != null && !editorText.trim().isEmpty()) {
                int parsedLevel = Integer.parseInt(editorText.trim());
                levelSpinner.getValueFactory().setValue(parsedLevel);
            }
            level = levelSpinner.getValue();
        } catch (NumberFormatException e) {
            showMessage("Level harus berupa angka!", true);
            statusLabel.setText("Input tidak valid");
            return;
        }

        if (level == null) {
            showMessage("Level tidak valid!", true);
            statusLabel.setText("Input tidak valid");
            return;
        }

        try {
            Character newCharacter = new Character(name, type, level);

            boolean added = manager.addCharacter(newCharacter);
            if (!added) {
                showMessage("Nama '" + newCharacter.getName() + "' sudah terdaftar!", true);
                statusLabel.setText("Gagal menyimpan (duplikat)");
                return;
            }

            showMessage("Karakter '" + newCharacter.getName() + "' berhasil disimpan.", false);
            statusLabel.setText("Menambahkan: " + newCharacter.getName());
            clearForm();
            refreshCards();
            updateSummary();

        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), true);
            statusLabel.setText("Input tidak valid");
        }
    }

    private void handleReset() {
        clearForm();
        messageLabel.setText("");
        statusLabel.setText("Form direset");
    }

    private void clearForm() {
        nameField.clear();
        typeCombo.setValue(CharacterType.WARRIOR);
        if (levelSpinner.getValueFactory() != null) {
            levelSpinner.getValueFactory().setValue(1);
        }
        nameField.requestFocus();
    }

    private void refreshCards() {
        cardsBox.getChildren().clear();
        Character strongest = manager.findStrongest();

        for (Character c : manager.getAllCharacters()) {
            boolean isStrongest = strongest != null && c.equals(strongest);
            HBox card = createCharacterCard(c, isStrongest);
            cardsBox.getChildren().add(card);
        }
    }

    private HBox createCharacterCard(Character c, boolean isStrongest) {
        HBox card = new HBox(10.0);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10.0));
        card.setStyle(
                "-fx-background-color: #f4f6f8; " +
                "-fx-border-color: " + (isStrongest ? "#f59e0b" : "#d0d7de") + "; " +
                "-fx-border-width: " + (isStrongest ? "2" : "1") + "; " +
                "-fx-border-radius: 6; " +
                "-fx-background-radius: 6;"
        );

        String titleText = c.getName() + " [" + c.getType() + "]" + (isStrongest ? " ★ Terkuat" : "");
        Label titleLabel = new Label(titleText);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        Label statsLabel = new Label(
                "Lv. " + c.getLevel() + " | HP: " + c.getHitPoints() + " | ATK: " + c.getAttackPower()
        );
        statsLabel.setStyle("-fx-text-fill: #57606a; -fx-font-size: 12px;");

        VBox infoBox = new VBox(4.0, titleLabel, statsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button deleteButton = new Button("Hapus");
        deleteButton.setStyle("-fx-background-color: #cf222e; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> {
            if (manager.removeCharacter(c.getName())) {
                showMessage("Karakter '" + c.getName() + "' dihapus.", false);
                statusLabel.setText("Menghapus: " + c.getName());
                refreshCards();
                updateSummary();
            }
        });

        card.getChildren().addAll(infoBox, spacer, deleteButton);
        return card;
    }

    private void updateSummary() {
        int total = manager.getTotalCharacters();
        double avg = manager.getAverageLevel();

        countLabel.setText("Total Karakter: " + total + " / " + CharacterManager.MAX_CHARACTERS);
        averageLabel.setText(String.format("Rata-rata Level: %.1f", avg));
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.setStyle(isError ? "-fx-text-fill: #cf222e;" : "-fx-text-fill: #1a7f37;");
    }
}

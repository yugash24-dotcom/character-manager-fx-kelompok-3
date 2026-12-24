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
    private Label avgLevelLabel;

    @FXML
    private Label statusLabel;

    private CharacterManager manager;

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
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    private String validateName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            return "Nama wajib diisi!";
        }
        String cleaned = rawName.trim();
        if (manager != null && manager.isNameTaken(cleaned)) {
            return "Nama '" + cleaned + "' sudah terdaftar!";
        }
        return null;
    }

    @FXML
    public void handleSave() {
        if (manager == null) {
            showMessage("Model belum diinisialisasi!", true);
            return;
        }

        String rawName = nameField.getText();
        String nameError = validateName(rawName);
        if (nameError != null) {
            showMessage(nameError, true);
            statusLabel.setText("Input nama tidak valid");
            return;
        }

        String cleanedName = rawName.trim();
        CharacterType type = typeCombo.getValue();

        int level;
        try {
            String levelText = levelSpinner.getEditor().getText().trim();
            level = Integer.parseInt(levelText);
            levelSpinner.getValueFactory().setValue(level);
        } catch (NumberFormatException e) {
            showMessage("Level harus berupa angka bulat!", true);
            statusLabel.setText("Input level tidak valid");
            return;
        }

        try {
            Character newCharacter = new Character(cleanedName, type, level);
            boolean added = manager.addCharacter(newCharacter);

            if (!added) {
                showMessage("Nama '" + cleanedName + "' sudah terdaftar!", true);
                statusLabel.setText("Gagal menyimpan (duplikat)");
                return;
            }

            showMessage("Karakter '" + newCharacter.getName() + "' berhasil disimpan.", false);
            statusLabel.setText("Menambahkan: " + newCharacter.getName());
            clearForm();
            refreshList();

        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), true);
            statusLabel.setText("Aturan model dilanggar");
        }
    }

    @FXML
    public void handleReset() {
        clearForm();
        messageLabel.setText("");
        statusLabel.setText("Form direset");
    }

    public void refreshList() {
        if (manager == null) return;

        cardsBox.getChildren().clear();

        if (manager.getTotalCharacters() == 0) {
            Label emptyLabel = new Label("Belum ada karakter. Silakan tambahkan karakter baru di panel kiri.");
            emptyLabel.setStyle("-fx-text-fill: #57606a; -fx-font-style: italic;");
            cardsBox.getChildren().add(emptyLabel);
        } else {
            Character strongest = manager.findStrongest();
            for (Character c : manager.getAllCharacters()) {
                HBox card = createCharacterCard(c, c == strongest);
                cardsBox.getChildren().add(card);
            }
        }

        int total = manager.getTotalCharacters();
        double avg = manager.getAverageLevel();

        countLabel.setText("Total Karakter: " + total + " / " + CharacterManager.MAX_CHARACTERS);
        avgLevelLabel.setText(String.format("Rata-rata Level: %.1f", avg));
    }

    private void clearForm() {
        nameField.clear();
        typeCombo.setValue(CharacterType.WARRIOR);
        if (levelSpinner.getValueFactory() != null) {
            levelSpinner.getValueFactory().setValue(1);
        }
        nameField.requestFocus();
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
                refreshList();
            }
        });

        card.getChildren().addAll(infoBox, spacer, deleteButton);
        return card;
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.setText(text);
        messageLabel.setStyle(isError ? "-fx-text-fill: #cf222e;" : "-fx-text-fill: #1a7f37;");
    }
}

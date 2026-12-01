public class CharacterController {
    
    @FXML private Label countLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;

    private CharacterManager manager;                        

    @FXML
    private void initialize() {
        typeCombo.getItems().setAll(CharacterType.values()); 
        typeCombo.getSelectionModel().selectFirst();       
        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1)); 
        clearMessage();
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    @FXML
    private void handleSave() {
        clearMessage();                                       // hapus sisa error sebelumnya

        String name = nameField.getText().trim();             // 1-2. baca + bersihkan
        String problem = validateName(name);                  // 3. validasi bentuk nama
        if (problem != null) {
            showError(problem, nameField);                    // gagal: pesan + tandai field
            nameField.requestFocus();                         // kursor kembali ke field bermasalah
            return;                                           // HENTIKAN: jangan sentuh Model
        }

        int level;
        try {
            level = Integer.parseInt(levelSpinner.getEditor().getText().trim()); 
            showError("Level harus berupa angka", levelSpinner);
            return;
        }

        CharacterType role = typeCombo.getValue();          
        try {
            manager.addCharacter(new Character(name, role, level)); 
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), levelSpinner);       
            return;
        }

        nameField.clear();                                  
        typeCombo.getSelectionModel().selectFirst();
        levelSpinner.getValueFactory().setValue(1);
        showSuccess("Tersimpan: " + name);
        nameField.requestFocus();
        refreshList();                                      
    }

    private String validateName(String name) {
        if (name.isEmpty())                 return "Nama wajib diisi";         
        if (name.length() < 3 || name.length() > 20)
                                            return "Nama harus 3-20 karakter";  
        if (!name.matches("[A-Za-z ]+"))    return "Nama hanya huruf dan spasi"; 
        if (manager.isNameTaken(name))      return "Nama sudah dipakai";         
        return null;
    }

    private void refreshList() {
        cardsBox.getChildren().clear();                       
        for (Character c : manager.getAllCharacters()) {
            cardsBox.getChildren().add(createCard(c));      
        }
        int total = manager.getTotalCharacters();
        countLabel.setText(total + " karakter");
        statusLabel.setText("Total: " + total + " karakter  |  Siap");
    }

    private Label createCard(Character c) {
        String info = c.getName() + " | " + c.getType()
                    + " | Lv." + c.getLevel()
                    + " | HP:" + c.getHitPoints()
                    + " | ATK:" + c.getAttackPower();
        Label card = new Label(info);
        card.setMaxWidth(Double.MAX_VALUE);                  
        card.setStyle("-fx-background-color: #dfe6e9; -fx-background-radius: 6; -fx-padding: 8 12;");
        return card;
    }

    private void showError(String text, Control source) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #d63031;");
        source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");  
    }

    private void showSuccess(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
    }

    private void clearMessage() {
        messageLabel.setText(" ");
        messageLabel.setStyle("");
        nameField.setStyle("");                           
        levelSpinner.setStyle("");
    }
}
package com.example.ddvb;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class TransportController {

    @FXML
    private VBox fieldsVBox;
    @FXML
    private TextField priceField;
    @FXML
    private TextField fuelConsumptionField;
    @FXML
    private Label warningLabel;
    @FXML
    private CheckBox discountCheckBox;
    @FXML
    private CheckBox eTicketCheckBox;


    @FXML
    private void handleDurationsButtonAction() {
        fieldsVBox.setDisable(true);
        Transport.getInstance().mode = "durations";
    }

    @FXML
    private void handlePricesButtonAction() {
        fieldsVBox.setDisable(false);
        Transport.getInstance().mode = "prices";
    }

    @FXML
    private void handleConfirmButtonAction() {

        String priceString = priceField.getText();
        String consumptionString = fuelConsumptionField.getText();

        warningLabel.setTextFill(Color.GREEN);
        warningLabel.setText("Údaje boli úspešne nahrané.");

        boolean error = false;
        double price = 0;
        double consumption = 0;

        for (int i = 0; i < 1; i++) {
            if (priceString.isEmpty() || consumptionString.isEmpty()) {
                warningLabel.setTextFill(Color.RED);
                warningLabel.setText("Vyplňte polia pre cenu a spotrebu.");
                error = true;
                break;
            }

            if (isInteger(priceString)) {
                price = Integer.parseInt(priceString);
            } else if (isDouble(priceString)) {
                price = Double.parseDouble(priceString);
            } else {
                warningLabel.setTextFill(Color.RED);
                warningLabel.setText("Nesprávny formát pre cenu.");
                error = true;
                break;
            }

            if (isInteger(consumptionString)) {
                consumption = Integer.parseInt(consumptionString);
            } else if (isDouble(consumptionString)) {
                consumption = Double.parseDouble(consumptionString);
            } else {
                warningLabel.setTextFill(Color.RED);
                warningLabel.setText("Nesprávny formát pre spotrebu.");
                error = true;
                break;
            }
        }

        if (error){
            warningLabel.setOpacity(1.0);
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(3), warningLabel);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setCycleCount(1);
            fadeOut.setAutoReverse(false);
            fadeOut.play();
            return;
        }

        if (discountCheckBox.isSelected()){
            Transport.getInstance().discount = true;
        } else {
            Transport.getInstance().discount = false;
        }

        if (eTicketCheckBox.isSelected()){
            Transport.getInstance().eTicket = true;
        } else {
            Transport.getInstance().eTicket = false;
        }

        Transport.getInstance().fuelPrice = price;
        Transport.getInstance().fuelConsumption = consumption;
        Transport.getInstance().data_inserted = true;

        warningLabel.setOpacity(1.0);
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(3), warningLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setCycleCount(1);
        fadeOut.setAutoReverse(false);
        fadeOut.play();
    }
    @FXML
    public void warnAboutData(){
        warningLabel.setTextFill(Color.RED);
        warningLabel.setText("Nie sú vložené údaje.");
        warningLabel.setOpacity(1.0);
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(3), warningLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setCycleCount(1);
        fadeOut.setAutoReverse(false);
        fadeOut.play();
    }

    private boolean isInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isDouble(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
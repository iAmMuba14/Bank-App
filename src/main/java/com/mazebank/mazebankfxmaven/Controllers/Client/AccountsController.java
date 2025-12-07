package com.mazebank.mazebankfxmaven.Controllers.Client;

import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class AccountsController implements Initializable {
    public Label checking_aac_num;
    public Label transaction_limit;
    public Label checking_acc_date;
    public Label checking_acc_bal;
    public Label savings_acc_num;
    public Label withdrawal_limit;
    public Label savings_acc_date;
    public Label savings_acc_bal;
    public TextField amount_to_sv;
    public Button transfer_to_sv_btn;
    public TextField amount_to_ch;
    public Button transfer_to_ch_btn;

    @Override
    public void initialize(URL url, ResourceBundle resource) {}
}

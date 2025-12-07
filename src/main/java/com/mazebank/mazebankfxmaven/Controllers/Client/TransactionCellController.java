package com.mazebank.mazebankfxmaven.Controllers.Client;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

public class TransactionCellController implements Initializable {
    public FontAwesomeIconView incoming_transfer_icon;
    public FontAwesomeIconView outgoing_transfer_icon;
    public Label transfer_date_lbl;
    public Label sender_lbl;
    public Label receiver_lbl;
    public Label amount_lbl;

    @Override
    public void initialize(URL url, ResourceBundle resource) {}
}

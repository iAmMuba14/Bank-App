package com.mazebank.mazebankfxmaven.Models;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class CheckingAccount extends Account {
    private final IntegerProperty transactionLimit; // number of transactions a client is allowed to

    public CheckingAccount(String owner, String accountNumber, double balance, int tLimit) {
        super(owner, accountNumber, balance);
        this.transactionLimit = new SimpleIntegerProperty(this, "Limit", tLimit);
    }

    public IntegerProperty getTransactionLimitProperty() {
        return this.transactionLimit;
    }
}

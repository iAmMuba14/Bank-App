package com.mazebank.mazebankfxmaven.Models;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Client {
    private final StringProperty firstName;
    private final StringProperty lastName;
    private final StringProperty payeeAddress;
    private final ObjectProperty<Account> savingsAccount;
    private final ObjectProperty<Account> checkingAccount;
    private final ObjectProperty<LocalDate> dateCreated;

    public Client(String firstName, String lastName, String payeeAddress, Account checkingAccount, Account savingsAccount, LocalDate date) {
        this.firstName = new SimpleStringProperty(this, "FirstName", firstName);
        this.lastName = new SimpleStringProperty(this, "LastName", lastName);
        this.payeeAddress = new SimpleStringProperty(this, "PayeeAddress", payeeAddress);
        this.savingsAccount = new SimpleObjectProperty<>(this, "Savings Account", savingsAccount);
        this.checkingAccount = new SimpleObjectProperty<>(this, "Checking Account", checkingAccount);
        this.dateCreated = new SimpleObjectProperty<>(this, "Date Created", date);
    }

    public StringProperty getFirstNameProperty() {
        return this.firstName;
    }

    public StringProperty getLastNameProperty() {
        return this.lastName;
    }

    public StringProperty getPayeeAddressProperty() {
        return this.payeeAddress;
    }

    public ObjectProperty<Account> getSavingsAccountProperty() {
        return this.savingsAccount;
    }

    public ObjectProperty<Account> getCheckingAccountProperty() {
        return this.checkingAccount;
    }

    public ObjectProperty<LocalDate> getDateCreatedProperty() {
        return this.dateCreated;
    }
}

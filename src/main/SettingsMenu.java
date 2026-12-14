package main;

import java.util.Scanner;

public class SettingsMenu {

    private PasswordManager passwordManager;
    private Scanner keyboardInput;

    public SettingsMenu(PasswordManager passwordManager, Scanner keyboardInput) {
        this.passwordManager = passwordManager;
        this.keyboardInput = keyboardInput;
    }
    public void changePassword(String id) {
    System.out.print("Enter current password: ");
    if (!passwordManager.checkLogin(id, keyboardInput.next())) {
        System.out.println("Incorrect password. No changes made.");
        return;
    }
    String newPw = "";
    while (newPw.length() < 4) {
        System.out.print("New password (at least 4 characters): ");
        newPw = keyboardInput.next();
    }
    passwordManager.changePassword(id, newPw);
    System.out.println("Password changed.");
}
}
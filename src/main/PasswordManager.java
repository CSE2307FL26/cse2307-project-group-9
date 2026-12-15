package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;

// Saves customer usernames and passwords to a file so that accounts
// created in the app can still log in the next time it runs.
public class PasswordManager {

    public static final String DEFAULT_FILE_NAME = "passwords.txt";

    private String fileName;                     // null = keep in memory only
    private HashMap<String, String> passwords;   // username -> password

    // Uses passwords.txt in the folder the app is run from
    public PasswordManager() {
        this(DEFAULT_FILE_NAME);
    }

    // Uses the given file, or no file at all if fileName is null (for tests)
    public PasswordManager(String fileName) {
        this.fileName = fileName;
        this.passwords = new HashMap<>();
        loadPasswords();
    }

    // Reads the file into the map
    private void loadPasswords() {
        if (fileName == null) {
            return;
        }
        try (Scanner fileReader = new Scanner(new File(fileName))) {
            while (fileReader.hasNextLine()) {
                String line = fileReader.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank()) {
                    passwords.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (FileNotFoundException e) {
            // No saved accounts yet: the file is created when the first account is saved
        }
    }

    // True if the username exists and the password matches
    public boolean checkLogin(String id, String attempt) {
        String saved = passwords.get(id);
        return saved != null && saved.equals(attempt);
    }

    public boolean accountExists(String id) {
        return passwords.containsKey(id);
    }

    // Returns the saved password for a username, or null if there is none
    public String getPassword(String id) {
        return passwords.get(id);
    }

    // Adds a new customer and saves it to the file
    public void addPassword(String id, String password) {
        passwords.put(id, password);
        if (fileName == null) {
            return;
        }
        try (FileWriter writer = new FileWriter(fileName, true)) {   // true = append
            writer.write(id + "," + password + "\n");
        } catch (IOException e) {
            System.out.println("Error saving password: " + e.getMessage());
        }
    }

    public Set<String> getAllIds() {
        return passwords.keySet();
    }

    public void removeAccount(String id) {
        passwords.remove(id);
        rewriteFile();
    }

    public void changePassword(String id, String newPassword) {
        passwords.put(id, newPassword);
        rewriteFile();
    }

    // Moves a saved login to a new username. Returns false (and changes
    // nothing) if the old username is not saved or the new one is taken.
    public boolean changeId(String oldId, String newId) {
        if (!accountExists(oldId) || accountExists(newId)) {
            return false;
        }
        passwords.put(newId, passwords.remove(oldId));
        rewriteFile();
        return true;
    }

    private void rewriteFile() {
        if (fileName == null) {
            return;
        }
        try (FileWriter writer = new FileWriter(fileName)) {
            for (String key : passwords.keySet()) {
                writer.write(key + "," + passwords.get(key) + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }
}

package main;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;

public class PasswordManager {

    private String fileName;
    private HashMap<String, String> passwords;   // customer ID -> password

    public PasswordManager() {
        this("passwords.txt");
    }

    public PasswordManager(String fileName) {
        this.fileName = fileName;
        this.passwords = new HashMap<>();
        loadPasswords();
    }

    
    private void loadPasswords() {
        try (Scanner fileReader = new Scanner(new File(fileName))) {
            while (fileReader.hasNextLine()) {
                String line = fileReader.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    passwords.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No passwords file found. Starting fresh.");
        }
    }

    public boolean checkLogin(String id, String attempt) {
        String saved = passwords.get(id);
        return saved != null && saved.equals(attempt);
    }

    public boolean accountExists(String id) {
        return passwords.containsKey(id);
    }

    
    public void addPassword(String id, String password) {
        passwords.put(id, password);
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

    public boolean changeId(String oldId, String newId) {
        if (!accountExists(oldId) || accountExists(newId)) {
            return false;
        }
        passwords.put(newId, passwords.remove(oldId));
        rewriteFile();
        return true;
    }
    
    private void rewriteFile() {
        try (FileWriter writer = new FileWriter(fileName)) {
            for (String key : passwords.keySet()) {
                writer.write(key + "," + passwords.get(key) + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
       

        
    }
    
   
}

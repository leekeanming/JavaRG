package RegistryGuild;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        UserStore userStore = new UserStore();
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Registry Guard!");

        boolean running = true;
        while (running) {
            System.out.println("\nPlease choose an option:");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("> ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    // Register a new user
                    System.out.print("Enter a username: ");
                    String newUser = scanner.nextLine().trim();
                    System.out.print("Enter a password: ");
                    String newPass = scanner.nextLine().trim();
                    boolean registerOk = userStore.registerUser(newUser, newPass);
                    if (!registerOk) {
                        System.out.println("Register failed.");
                    }
                    break;
                case "2":
                    // Login an existing user
                    System.out.print("Username: ");
                    String user = scanner.nextLine().trim();
                    System.out.print("Password: ");
                    String pass = scanner.nextLine().trim();
                    boolean loginOk = userStore.loginUser(user, pass);
                    if (!loginOk) {
                        System.out.println("Login failed.");
                    } else {
                        System.out.println("Session user: " + userStore.getCurrentUser().getUsername());
                    }
                    break;
                case "3":
                    // Exit the program
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please enter 1, 2, or 3.");
                    break;
            }
        }
        scanner.close();
    }
}

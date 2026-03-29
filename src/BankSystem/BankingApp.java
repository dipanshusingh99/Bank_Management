package BankSystem;

import java.sql.*;
import java.util.Scanner;

public class BankingApp {
    private static final String url = "jdbc:mysql://127.0.0.1:3306/BankApp";
    private static final String username = "root";
    private static final String password = "root";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            Scanner scanner = new Scanner(System.in);
            Users user = new Users(connection, scanner);
            BankSystem.Accounts accounts = new BankSystem.Accounts(connection, scanner);
            BankSystem.AccountManager accountManager = new BankSystem.AccountManager(connection, scanner);

            while(true){
                System.out.println("\n*** WELCOME TO BANKING SYSTEM ***\n");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");
                int choice1 = safeIntInput(scanner);
                switch (choice1){
                    case 1 -> user.register();
                    case 2 -> {
                        String email = user.login();
                        if(email != null){
                            System.out.println("\nUser Logged In!");
                            if(!accounts.account_exist(email)){
                                System.out.println("\n1. Open a new Bank Account");
                                System.out.println("2. Exit");
                                if(safeIntInput(scanner) == 1) {
                                    long account_number = accounts.open_account(email);
                                    System.out.println("Account Created Successfully");
                                    System.out.println("Your Account Number is: " + account_number);
                                }
                            }
                            long account_number = accounts.getAccount_number(email);
                            int choice2 = 0;
                            while (choice2 != 5){
                                System.out.println("\n1. Debit Money");
                                System.out.println("2. Credit Money");
                                System.out.println("3. Transfer Money");
                                System.out.println("4. Check Balance");
                                System.out.println("5. Log Out");
                                System.out.print("Enter your choice: ");
                                choice2 = safeIntInput(scanner);
                                switch(choice2){
                                    case 1 -> accountManager.debit_money(account_number);
                                    case 2 -> accountManager.credit_money(account_number);
                                    case 3 -> accountManager.transfer_money(account_number);
                                    case 4 -> accountManager.getBalance(account_number);
                                    case 5 -> System.out.println("Logging out...");
                                    default -> System.out.println("Enter Valid Choice!");
                                }
                            }
                        } else {
                            System.out.println("Incorrect Email or Password!");
                        }
                    }
                    case 3 -> {
                        System.out.println("THANK YOU FOR USING BANKING SYSTEM!!!");
                        return;
                    }
                    default -> System.out.println("Enter Valid Choice");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Safe integer input method
    public static int safeIntInput(Scanner scanner){
        while(true){
            try{
                String input = scanner.nextLine();
                int value = Integer.parseInt(input);
                if(value < 0){
                    System.out.print("Value cannot be negative. Enter again: ");
                    continue;
                }
                return value;
            }catch(NumberFormatException e){
                System.out.print("Invalid input. Enter a number: ");
            }
        }
    }

    // Safe double input method
    public static double safeDoubleInput(Scanner scanner){
        while(true){
            try{
                String input = scanner.nextLine();
                double value = Double.parseDouble(input);
                if(value < 0){
                    System.out.print("Value cannot be negative. Enter again: ");
                    continue;
                }
                return value;
            }catch(NumberFormatException e){
                System.out.print("Invalid input. Enter a valid number: ");
            }
        }
    }
}
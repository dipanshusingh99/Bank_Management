package BankSystem;

import java.sql.*;
import java.util.Scanner;

public class Accounts {
    private Connection connection;
    private Scanner scanner;

    public Accounts(Connection connection, Scanner scanner){
        this.connection = connection;
        this.scanner = scanner;
    }

    public long open_account(String email){
        if(account_exist(email)){
            throw new RuntimeException("Account already exists for this user!");
        }

        System.out.println("\n--- Open New Account ---");
        System.out.print("Enter Full Name: ");
        String full_name = scanner.nextLine().trim();
        while(full_name.isEmpty() || !full_name.matches("[a-zA-Z ]+")){
            System.out.print("Invalid name. Enter letters only: ");
            full_name = scanner.nextLine().trim();
        }

        double balance;
        while(true){
            System.out.print("Enter Initial Amount: ");
            String amt = scanner.nextLine();
            try{
                balance = Double.parseDouble(amt);
                if(balance < 0) System.out.println("Amount cannot be negative.");
                else break;
            } catch(NumberFormatException e){
                System.out.println("Invalid number.");
            }
        }

        String security_pin;
        while(true){
            System.out.print("Enter 4-digit Security Pin: ");
            security_pin = scanner.nextLine().trim();
            if(!security_pin.matches("\\d{4}")){
                System.out.println("Pin must be exactly 4 digits.");
            } else break;
        }

        String open_account_query = "INSERT INTO Accounts(account_number, full_name, email, balance, security_pin) VALUES(?, ?, ?, ?, ?)";
        try {
            long account_number = generateAccountNumber();
            PreparedStatement preparedStatement = connection.prepareStatement(open_account_query);
            preparedStatement.setLong(1, account_number);
            preparedStatement.setString(2, full_name);
            preparedStatement.setString(3, email);
            preparedStatement.setDouble(4, balance);
            preparedStatement.setString(5, security_pin);
            int rowsAffected = preparedStatement.executeUpdate();
            if(rowsAffected > 0){
                System.out.println("Account Created Successfully! Your Account Number: " + account_number);
                return account_number;
            } else {
                throw new RuntimeException("Account creation failed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        throw new RuntimeException("Account creation failed!");
    }

    public long getAccount_number(String email){
        String query = "SELECT account_number FROM Accounts WHERE email = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()) return resultSet.getLong("account_number");
        } catch(SQLException e){
            e.printStackTrace();
        }
        throw new RuntimeException("Account number does not exist!");
    }

    private long generateAccountNumber(){
        try{
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT account_number FROM Accounts ORDER BY account_number DESC LIMIT 1");
            if(resultSet.next()) return resultSet.getLong("account_number") + 1;
            else return 10000100;
        } catch(SQLException e){
            e.printStackTrace();
        }
        return 10000100;
    }

    public boolean account_exist(String email){
        String query = "SELECT account_number FROM Accounts WHERE email = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        } catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}
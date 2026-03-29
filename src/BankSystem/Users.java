package BankSystem;

import java.sql.*;
import java.util.Scanner;

public class Users {
    private Connection connection;
    private Scanner scanner;

    public Users(Connection connection, Scanner scanner){
        this.connection = connection;
        this.scanner = scanner;
    }

    public void register(){
        System.out.println("\n--- User Registration ---");
        String full_name, email, password;

        // Full Name Validation
        while(true){
            System.out.print("Full Name: ");
            full_name = scanner.nextLine().trim();
            if(full_name.isEmpty() || !full_name.matches("[a-zA-Z ]+")){
                System.out.println("Invalid name. Use letters and spaces only.");
            } else break;
        }

        // Email Validation
        while(true){
            System.out.print("Email: ");
            email = scanner.nextLine().trim();
            if(!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")){
                System.out.println("Invalid email format.");
            } else if(user_exist(email)){
                System.out.println("User already exists with this email!");
            } else break;
        }

        // Password Validation
        while(true){
            System.out.print("Password: ");
            password = scanner.nextLine();
            if(password.length() < 4){
                System.out.println("Password too short. Minimum 4 characters required.");
            } else break;
        }

        String register_query = "INSERT INTO Users(full_name, email, password) VALUES(?, ?, ?)";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(register_query);
            preparedStatement.setString(1, full_name);
            preparedStatement.setString(2, email);
            preparedStatement.setString(3, password);
            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Registration Successful!");
            } else {
                System.out.println("Registration Failed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String login(){
        System.out.println("\n--- User Login ---");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        String login_query = "SELECT * FROM Users WHERE email = ? AND password = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(login_query);
            preparedStatement.setString(1, email);
            preparedStatement.setString(2, password);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return email;
            }else{
                return null;
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return null;
    }

    public boolean user_exist(String email){
        String query = "SELECT * FROM Users WHERE email = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}
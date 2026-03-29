package BankSystem;

import java.sql.*;
import java.util.Scanner;

public class AccountManager {
    private Connection connection;
    private Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner){
        this.connection = connection;
        this.scanner = scanner;
    }

    public void credit_money(long account_number){
        System.out.println("\n--- Credit Money ---");
        double amount = safeDoubleInput("Enter Amount: ");
        String pin = safePinInput();

        try{
            PreparedStatement ps = connection.prepareStatement("UPDATE Accounts SET balance = balance + ? WHERE account_number = ? AND security_pin = ?");
            ps.setDouble(1, amount);
            ps.setLong(2, account_number);
            ps.setString(3, pin);
            int rows = ps.executeUpdate();
            if(rows > 0) System.out.println("Rs." + amount + " credited successfully!");
            else System.out.println("Invalid Security Pin or Account Number!");
        } catch(SQLException e){
            e.printStackTrace();
        }
    }

    public void debit_money(long account_number){
        System.out.println("\n--- Debit Money ---");
        double amount = safeDoubleInput("Enter Amount: ");
        String pin = safePinInput();

        try{
            PreparedStatement ps = connection.prepareStatement("SELECT balance FROM Accounts WHERE account_number = ? AND security_pin = ?");
            ps.setLong(1, account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                double balance = rs.getDouble("balance");
                if(amount > balance){
                    System.out.println("Insufficient Balance!");
                } else{
                    PreparedStatement ps2 = connection.prepareStatement("UPDATE Accounts SET balance = balance - ? WHERE account_number = ?");
                    ps2.setDouble(1, amount);
                    ps2.setLong(2, account_number);
                    ps2.executeUpdate();
                    System.out.println("Rs." + amount + " debited successfully!");
                }
            } else System.out.println("Invalid Security Pin!");
        } catch(SQLException e){
            e.printStackTrace();
        }
    }

    public void transfer_money(long sender_account_number){
        System.out.println("\n--- Transfer Money ---");
        long receiver_account_number = safeLongInput("Enter Receiver Account Number: ");
        double amount = safeDoubleInput("Enter Amount: ");
        String pin = safePinInput();

        try{
            PreparedStatement ps = connection.prepareStatement("SELECT balance FROM Accounts WHERE account_number = ? AND security_pin = ?");
            ps.setLong(1, sender_account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                double balance = rs.getDouble("balance");
                if(amount > balance){
                    System.out.println("Insufficient Balance!");
                    return;
                }
                PreparedStatement ps2 = connection.prepareStatement("UPDATE Accounts SET balance = balance - ? WHERE account_number = ?");
                ps2.setDouble(1, amount);
                ps2.setLong(2, sender_account_number);
                ps2.executeUpdate();

                PreparedStatement ps3 = connection.prepareStatement("UPDATE Accounts SET balance = balance + ? WHERE account_number = ?");
                ps3.setDouble(1, amount);
                ps3.setLong(2, receiver_account_number);
                int rows = ps3.executeUpdate();

                if(rows > 0) System.out.println("Rs." + amount + " transferred successfully!");
                else System.out.println("Receiver account invalid. Transaction failed!");
            } else System.out.println("Invalid Security Pin!");
        } catch(SQLException e){
            e.printStackTrace();
        }
    }

    public void getBalance(long account_number){
        System.out.println("\n--- Check Balance ---");
        String pin = safePinInput();
        try{
            PreparedStatement ps = connection.prepareStatement("SELECT balance FROM Accounts WHERE account_number = ? AND security_pin = ?");
            ps.setLong(1, account_number);
            ps.setString(2, pin);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                System.out.println("Balance: Rs." + rs.getDouble("balance"));
            } else System.out.println("Invalid Security Pin!");
        } catch(SQLException e){
            e.printStackTrace();
        }
    }

    // Helpers
    private double safeDoubleInput(String msg){
        double val;
        while(true){
            System.out.print(msg);
            String input = scanner.nextLine();
            try{
                val = Double.parseDouble(input);
                if(val < 0) System.out.println("Amount cannot be negative!");
                else break;
            } catch(NumberFormatException e){
                System.out.println("Invalid input!");
            }
        }
        return val;
    }

    private long safeLongInput(String msg){
        long val;
        while(true){
            System.out.print(msg);
            String input = scanner.nextLine();
            try{
                val = Long.parseLong(input);
                if(val < 0) System.out.println("Number cannot be negative!");
                else break;
            } catch(NumberFormatException e){
                System.out.println("Invalid input!");
            }
        }
        return val;
    }

    private String safePinInput(){
        String pin;
        while(true){
            System.out.print("Enter 4-digit Security Pin: ");
            pin = scanner.nextLine().trim();
            if(!pin.matches("\\d{4}")) System.out.println("Pin must be exactly 4 digits!");
            else break;
        }
        return pin;
    }
}
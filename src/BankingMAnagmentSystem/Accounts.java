package BankingMAnagmentSystem;

import java.sql.*;
import java.util.Scanner;

public class Accounts {
    private Connection connection;
    private Scanner scanner;

    Accounts(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public long open_account(String email) {

        if(account_exist(email)){
            System.out.println("Account Already Exists!");
            return 0;
        }

        String open_account_query = "INSERT INTO accounts(account_number, full_name, email, balance, security_pin) VALUES (?,?,?,?,?)";

        String full_name = getFullName(email);

        System.out.print("Enter Initial Amount : ");
        double balance = scanner.nextDouble();
        scanner.nextLine();

        String security_pin;
        while(true){
            System.out.print("Enter Security Pin (4 digits): ");
            security_pin = scanner.nextLine();
            if(security_pin.matches("\\d{4}")){
                break;
            }
            System.out.println("Invalid Pin !! Pin Must be exactly 4 digits.");
        }

        try{
            long account_number = generateAccountNumber();
            PreparedStatement preparedStatement = connection.prepareStatement(open_account_query);
            preparedStatement.setLong(1, account_number);
            preparedStatement.setString(2, full_name);
            preparedStatement.setString(3, email);
            preparedStatement.setDouble(4, balance);
            preparedStatement.setString(5, security_pin);
            int rowAffected = preparedStatement.executeUpdate();
            if(rowAffected > 0){
                return account_number;
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return 0;
    }

    public long getAccount_number(String email){
        String get_account_query = "SELECT account_number FROM accounts WHERE email = ?;";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(get_account_query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return resultSet.getLong("account_number");
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        throw new RuntimeException("Account Number Doesn't Exist !");
   }

    private long generateAccountNumber() {
        String generate_account_query = "SELECT account_number FROM accounts ORDER BY account_number DESC LIMIT 1;";

        try{
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(generate_account_query);
            if(resultSet.next()){
                long last_account_number = resultSet.getLong("account_number");
                return last_account_number + 1 ;
            }else{
                return 10000100;
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return 10000100;
    }

    public boolean account_exist(String email){
        String account_exist_query = "SELECT account_number FROM accounts WHERE email = ?;";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(account_exist_query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();

        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }

    public String getFullName(String email){
        String getFullName_query = "SELECT full_name FROM users WHERE email = ?";

        try{
            PreparedStatement preparedStatement = connection.prepareStatement(getFullName_query);
            preparedStatement.setString(1,email);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return resultSet.getString("full_name");
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return null;
    }


}

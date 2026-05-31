package BankingMAnagmentSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AccountManager {
    private Connection connection;
    private Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void credit_money(long account_number) throws SQLException {
        String verify_account_query = "SELECT * FROM accounts WHERE account_number = ? AND security_pin = ?;";

        scanner.nextLine();
        System.out.print("Enter Amount :");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter Security Pin : ");
        String security_pin = scanner.nextLine();

        try{
            connection.setAutoCommit(false);
            if(account_number != 0){
                PreparedStatement preparedStatement = connection.prepareStatement(verify_account_query);
                preparedStatement.setLong(1,account_number);
                preparedStatement.setString(2,security_pin);
                ResultSet resultSet = preparedStatement.executeQuery();

                if(resultSet.next()){
                    double current_balance = resultSet.getDouble("balance");
                    double update_balance = current_balance + amount;
                    String credit_query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?;";
                    PreparedStatement preparedStatement1 = connection.prepareStatement(credit_query);
                    preparedStatement1.setDouble(1,amount);
                    preparedStatement1.setLong(2,account_number);
                    int rowAffected = preparedStatement1.executeUpdate();
                    if(rowAffected>0){
                        System.out.println(
                                "INR " + amount +
                                " credited to A/C " + account_number +
                                ". Available Balance RS." + update_balance
                        );
                        connection.commit();
                        connection.setAutoCommit(true);
                        return;
                    }else {
                        System.out.println("Transaction Failed !");
                        connection.rollback();
                        connection.setAutoCommit(true);
                    }
                }else {
                    System.out.println("Invalid Security Pin !");
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        connection.setAutoCommit(true);
    }


    public void debit_money(long account_number) throws SQLException {

        String verify_account_query = "SELECT * FROM accounts WHERE account_number = ? AND security_pin = ? ;";

        scanner.nextLine();
        System.out.print("Enter Amount : ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter Security Pin : ");
        String security_pin = scanner.nextLine();
        try{
            connection.setAutoCommit(false);
            if(account_number != 0){
                PreparedStatement preparedStatement = connection.prepareStatement(verify_account_query);
                preparedStatement.setLong(1, account_number);
                preparedStatement.setString(2, security_pin);
                ResultSet resultSet = preparedStatement.executeQuery();

                if(resultSet.next()){
                    double current_balance = resultSet.getDouble("balance");
                    double update_balance = current_balance - amount;
                    if(amount<=current_balance){
                        String debit_query = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?; ";
                        PreparedStatement preparedStatement1 = connection.prepareStatement(debit_query);
                        preparedStatement1.setDouble(1, amount);
                        preparedStatement1.setLong(2, account_number);
                        int rowAffected = preparedStatement1.executeUpdate();
                        if(rowAffected>0){
                            System.out.println(
                                    "INR " + amount +
                                    " debited from A/C " + account_number +
                                    ". Available Balance RS." + update_balance
                            );
                            System.out.println();
                            connection.commit();
                            connection.setAutoCommit(true);
                            return;
                        }else{
                            System.out.println("Transaction Failed !");
                            System.out.println();
                            connection.rollback();
                            connection.setAutoCommit(true);
                        }
                    }else {
                        System.out.println("Insufficient Balance !");
                        System.out.println();
                    }
                }else {
                    System.out.println("Invalid Pin !");
                    System.out.println();
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        connection.setAutoCommit(true);
    }


    public void transfer_money(long sender_account_number) throws SQLException{
        scanner.nextLine();
        System.out.print("Enter Receiver Account Number : ");
        long receiver_account_number = scanner.nextLong();
        //Check sender account and receiver account are same or not !!
        if(sender_account_number == receiver_account_number ){
            System.out.println("You can not transfer money to your own account!!");
            System.out.println();
            return;
        }
        System.out.print("Enter Amount : ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter Security Pin : ");
        String security_pin = scanner.nextLine();
        try{
            connection.setAutoCommit(false);
            String verify_account_query = "SELECT * FROM accounts WHERE account_number = ? AND security_pin = ? ;";

            if(sender_account_number != 0 && receiver_account_number != 0) {
                PreparedStatement preparedStatement = connection.prepareStatement(verify_account_query);
                preparedStatement.setLong(1, sender_account_number);
                preparedStatement.setString(2, security_pin);
                ResultSet resultSet = preparedStatement.executeQuery();

                if (resultSet.next()) {
                    double current_balance = resultSet.getDouble("balance");
                    if (amount <= current_balance) {
                        if (account_exists(receiver_account_number)) {

                            //Write debit and credit query
                            String debit_query = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?;";
                            String credit_query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?;";

                            //debit and credit prepared Statements
                            PreparedStatement creditPreparedStatement = connection.prepareStatement(credit_query);
                            PreparedStatement debitPreparedStatement = connection.prepareStatement(debit_query);

                            //Set Values for debit and credit prepared statements
                            creditPreparedStatement.setDouble(1, amount);
                            creditPreparedStatement.setLong(2, receiver_account_number);
                            debitPreparedStatement.setDouble(1, amount);
                            debitPreparedStatement.setLong(2, sender_account_number);
                            int debitRowAffected = debitPreparedStatement.executeUpdate();
                            int creditRowAffected = creditPreparedStatement.executeUpdate();

                            if (debitRowAffected > 0 && creditRowAffected > 0) {
                                System.out.println("Transfer Successful.");
                                System.out.println(
                                        "INR " + amount +
                                                " has been debited from A/C " + sender_account_number +
                                                " and credited to A/C " + receiver_account_number +
                                                ". Thank you for banking with us."
                                );
                                System.out.println();
                                connection.commit();
                                connection.setAutoCommit(true);
                                return;
                            } else {
                                System.out.println("Transaction Failed !");
                                System.out.println();
                                connection.rollback();
                                connection.setAutoCommit(true);
                            }
                        } else {
                            System.out.println("Invalid Receiver Account Number !!");
                            System.out.println();
                        }
                    } else {
                            System.out.println("Insufficient Balance !");
                            System.out.println();
                        }
                    } else {
                        System.out.println("Invalid Security Pin  !");
                        System.out.println();
                    }
                } else {
                    System.out.println("Invalid Account Number !");
                    System.out.println();
                }
        } catch (SQLException e) {
            e.printStackTrace();
            connection.rollback();
        }
        connection.setAutoCommit(true);
    }


    public void getBalance(long account_number){
        String verify_account_query = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ? ;";
        scanner.nextLine();
        System.out.print("Enter Security Pin : ");
        String security_pin = scanner.nextLine();
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(verify_account_query);
            preparedStatement.setLong(1,account_number);
            preparedStatement.setString(2,security_pin);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                double balance = resultSet.getDouble("balance");
                System.out.println("Available Balance : Rs." + String.format("%.2f", balance));
                System.out.println();
            }else {
                System.out.println("Invalid Pin !");
                System.out.println();
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
    }


    //Check user account is exist or not.
    private boolean account_exists(long account_number){
        String account_exists_query = "SELECT account_number FROM accounts WHERE account_number = ?;";

        try{
            PreparedStatement preparedStatement = connection.prepareStatement(account_exists_query);
            preparedStatement.setLong(1, account_number);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return true;
            }else {
                return false;
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }

}

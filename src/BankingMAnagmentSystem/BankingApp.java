package BankingMAnagmentSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class BankingApp {
    private static final String url = "jdbc:mysql://localhost:3306/banking_system";
    private static final String userName = "root";
    private static final String password = "Dua@2002";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch (ClassNotFoundException e){
            System.out.println(e.getMessage());
        }
        try{
            Connection connection = DriverManager.getConnection(url,userName,password);
            Scanner scanner = new Scanner(System.in);
            User user = new User(connection,scanner);
            Accounts accounts = new Accounts(connection,scanner);
            AccountManager accountManager = new AccountManager(connection,scanner);

            String email;
            long account_number;

            while (true){
                System.out.println("*** WELCOME TO BANKING SYSTEM ***");
                System.out.println();
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter your choice : ");
                int choice1 = scanner.nextInt();
                switch (choice1){
                    case 1:
                        user.register();
                        break;
                    case 2:
                        email = user.login();
                        if(email != null){
                            String full_name = accounts.getFullName(email);
                            System.out.println();
                            System.out.println("Welcome, " + full_name);
                            System.out.println("Login Successful!");
                            System.out.println();
                            if(!accounts.account_exist(email)){
                                System.out.println();
                                System.out.println("1. Open a new Bank Account.");
                                System.out.println("2. Exit");
                                System.out.print("Enter your choice: ");
                                if(scanner.nextInt() == 1 ){
                                    account_number = accounts.open_account(email);
                                    if(account_number == 0){
                                        System.out.println("Account Creation Failed!!");
                                        break;
                                    }
                                    System.out.println();
                                    System.out.println("================================");
                                    System.out.println("ACCOUNT CREATED SUCCESSFULLY");
                                    System.out.println("Account Number : " + account_number);
                                    System.out.println("================================");
                                    System.out.println();
                                }else {
                                    break;
                                }
                            }
                            account_number = accounts.getAccount_number(email);
                            int choice2 = 0;
                            while (choice2 != 5){
                                System.out.println("1. Debit Money");
                                System.out.println("2. Credit Money");
                                System.out.println("3. Transfer Money");
                                System.out.println("4. Check Balance");
                                System.out.println("5. Log Out");
                                System.out.print("Enter your choice : ");
                                choice2 = scanner.nextInt();
                                switch (choice2){
                                    case 1:
                                        accountManager.debit_money(account_number);
                                        break;
                                    case 2:
                                        accountManager.credit_money(account_number);
                                        break;
                                    case 3:
                                        accountManager.transfer_money(account_number);
                                        break;
                                    case 4:
                                        accountManager.getBalance(account_number);
                                        break;
                                    case 5:
                                        System.out.println("Logged Out Successfully!");
                                        System.out.println();
                                        break;
                                    default:
                                        System.out.println("Enter Valid Choice!");
                                        break;
                                }
                            }
                        }else {
                            System.out.println("Incorrect Email or password !");
                        }
                        break;
                    case 3:
                        System.out.println("THANK YOU FOR USING BANKING SYSTEM !!");
                        System.out.println("EXITING SYSTEM...");
                        return;
                    default:
                        System.out.println("Enter Valid Choice :");
                        break;
                }
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}

import java.util.Scanner;
import java.sql.*;

public class BankingApp {
    private static final String url = "jdbc:mysql://localhost:3306/banking_system";
    private static final String username = "root";
    private static final String password = "admin";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found: " + e.getMessage());
        }

        try (Connection connection = DriverManager.getConnection(url, username, password);
             Scanner scanner = new Scanner(System.in)) {

            User user = new User(connection, scanner);
            Accounts accounts = new Accounts(connection, scanner);
            AccountManager accountManager = new AccountManager(connection, scanner);

            while (true) {
                System.out.println("\n*** WELCOME TO BANKING MANAGEMENT SYSTEM ***");
                System.out.println("1. REGISTER");
                System.out.println("2. LOGIN");
                System.out.println("3. EXIT");
                System.out.print("Enter your choice: ");
                int choice1 = scanner.nextInt();
                scanner.nextLine();

                switch (choice1) {
                    case 1:
                        user.register();
                        break;

                    case 2:
                        String email = user.login();
                        if (email != null) {
                            System.out.println("\nUser logged in successfully!");

                            // Check if they need to open an account
                            if (!accounts.account_exist(email)) {
                                System.out.println("1. Open a new bank account");
                                System.out.println("2. Exit");
                                if (scanner.nextInt() == 1) {
                                    scanner.nextLine();
                                    long acc_num = accounts.open_account(email);
                                    System.out.println("Account created! Number: " + acc_num);
                                } else {
                                    break;
                                }
                            }

                            // User now has an account, show the main menu
                            long account_number = accounts.getAccountNumber(email);
                            int choice2 = 0;
                            while (choice2 != 5) {
                                System.out.println("\n--- ACCOUNT OPERATIONS ---");
                                System.out.println("1. Debit Money");
                                System.out.println("2. Credit Money");
                                System.out.println("3. Transfer Money");
                                System.out.println("4. Check Balance");
                                System.out.println("5. Logout");
                                System.out.print("Enter choice: ");
                                choice2 = scanner.nextInt();
                                scanner.nextLine(); // Clear buffer

                                switch (choice2) {
                                    case 1 -> accountManager.debit_money(account_number);
                                    case 2 -> accountManager.credit_money(account_number);
                                    case 3 -> accountManager.transfer_money(account_number);
                                    case 4 -> accountManager.getBalance(account_number);
                                    case 5 -> System.out.println("Logging out...");
                                    default -> System.out.println("Invalid choice!");
                                }
                            }
                        } else {
                            System.out.println("Incorrect email or password.");
                        }
                        break;

                    case 3:
                        System.out.println("THANK YOU FOR USING THE BANKING SYSTEM!!!");
                        return;

                    default:
                        System.out.println("Enter Valid Choice");
                        break;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
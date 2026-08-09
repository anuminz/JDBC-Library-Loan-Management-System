package ui;

import service.BusinessLogic;
import service.PerformanceEvaluator;
import service.TransactionService;
import util.DatabaseInitializer;

import java.util.Scanner;

public class MainApp {

    public static void main(String[] args) {

        DatabaseInitializer.initializeDatabase();

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== Library Loan Management =====");
            System.out.println("1. Register Member");
            System.out.println("2. Add Book");
            System.out.println("3. Process Loan");
            System.out.println("4. View Loans");
            System.out.println("5. Run Benchmark");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter email: ");
                    String email = sc.nextLine();

                    BusinessLogic.registerMember(name, email);
                    break;

                case 2:
                    System.out.print("Enter title: ");
                    String title = sc.nextLine();

                    System.out.print("Enter ISBN: ");
                    String isbn = sc.nextLine();

                    BusinessLogic.addBook(title, isbn);
                    break;

                case 3:
                    System.out.print("Enter Member ID: ");
                    int memberId = sc.nextInt();

                    System.out.print("Enter Book ID: ");
                    int bookId = sc.nextInt();

                    TransactionService.processLoan(memberId, bookId);
                    break;

                case 4:
                    BusinessLogic.viewLoans();
                    break;

                case 5:
                    PerformanceEvaluator.benchmarkInsertStrategies(1000);
                    break;

                case 6:
                    System.out.println("Exiting application.");
                    System.exit(0);

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}

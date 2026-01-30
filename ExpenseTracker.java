package Level3;

import java.io.*;
import java.util.Scanner;

public class ExpenseTracker {

    private static final String FILE_NAME = "expenses.csv";
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("--- Personal Expense Tracker ---");
        
        // Check if file exists, if not create it with a header
        initializeFile();

        boolean running = true;
        while (running) {
        	
            System.out.println("\n1. Add New Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Generate Category Report (Total Spent)");
            System.out.println("4. Exit");
            System.out.print("Select Option: ");

            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        addExpense();
                        break;
                    case 2:
                        viewExpenses();
                        break;
                    case 3:
                        generateReport();
                        break;
                    case 4:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } else {
                System.out.println("Please enter a number.");
                scanner.next();
            }
        }
        scanner.close();
    }

    // --- STEP 1: INITIALIZE FILE ---
    // Creates the file if it doesn't exist so we don't get errors later
    private static void initializeFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("Date,Category,Amount"); // CSV Header
                writer.newLine();
            } catch (IOException e) {
                System.out.println("Error initializing file: " + e.getMessage());
            }
        }
    }

    // --- STEP 2: ADD EXPENSE (WRITE TO FILE) ---
    private static void addExpense() {
        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        System.out.print("Enter Category (Food, Travel, Bills): ");
        String category = scanner.nextLine();

        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();

        // 1. Format the data as a CSV string (Comma Separated Value)
        String record = date + "," + category + "," + amount;

        // 2. Write to file using FileWriter (true = append mode)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(record);
            writer.newLine(); // Move to next line for next entry
            System.out.println("Expense saved successfully!");
        } catch (IOException e) {
            System.out.println("Error saving expense: " + e.getMessage());
        }
    }

    // --- STEP 3: VIEW EXPENSES (READ FROM FILE) ---
    private static void viewExpenses() {
        System.out.println("\n--- Expense History ---");
        System.out.println("Date       | Category   | Amount");
        System.out.println("---------------------------------");

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                // Skip the first line (Header)
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                // Split the line by comma
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    // Simple formatting to make it look like a table
                    System.out.printf("%-10s | %-10s | $%.2f%n", parts[0], parts[1], Double.parseDouble(parts[2]));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // --- STEP 4: GENERATE REPORT (CALCULATE TOTALS) ---
    private static void generateReport() {
        System.out.print("Enter Category to sum up (e.g., Food): ");
        String targetCategory = scanner.nextLine();
        double total = 0;
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            // Skip header again
            reader.readLine(); 

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String category = parts[1];
                    double amount = Double.parseDouble(parts[2]);

                    // Check if this line matches the user's requested category (ignoring case)
                    if (category.equalsIgnoreCase(targetCategory)) {
                        total += amount;
                        found = true;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error processing report: " + e.getMessage());
        }

        if (found) {
            System.out.println("Total spent on " + targetCategory + ": $" + total);
        } else {
        	
            System.out.println("No expenses found for category: " + targetCategory);
        }
    }
}



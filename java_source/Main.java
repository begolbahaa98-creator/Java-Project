import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "library_data.txt";

    public static void main(String[] args) {
        LibraryManager manager = new LibraryManager();
        Scanner input = new Scanner(System.in);

        try {
            manager.loadFromFile(DATA_FILE);
        } catch (Exception e) {
            manager.loadSampleData();
        }

        while (true) {
            System.out.println("\n=== Library Menu ===");
            System.out.println("1. Show All Items");
            System.out.println("2. Add Book");
            System.out.println("3. Add Magazine");
            System.out.println("4. Borrow Item");
            System.out.println("5. Return Item");
            System.out.println("6. Calculate Late Fee");
            System.out.println("7. Search");
            System.out.println("0. Save & Exit");
            System.out.print("Choice: ");

            String choice = input.nextLine();
            try {

                switch (choice) {
                    case "1":
                        for (LibraryItem item : manager.getAllItems()) {
                            System.out.println(item);
                        }
                        break;
                    case "2":
                        System.out.print("ID: ");
                        String bId = input.nextLine();
                        System.out.print("Title: ");
                        String bTitle = input.nextLine();
                        System.out.print("Author: ");
                        String bAuthor = input.nextLine();
                        System.out.print("Genre: ");
                        String genre = input.nextLine();
                        System.out.print("Pages: ");
                        int pages = Integer.parseInt(input.nextLine());
                        System.out.println(
                            manager.addItem(new Book(bId, bTitle, bAuthor, genre, pages))
                                ? "Added!"
                                : "ID already exists!"
                        );
                        break;
                    case "3":
                        System.out.print("ID: ");
                        String mId = input.nextLine();
                        System.out.print("Title: ");
                        String mTitle = input.nextLine();
                        System.out.print("Editor: ");
                        String mAuthor = input.nextLine();
                        System.out.print("Issue #: ");
                        int issue = Integer.parseInt(input.nextLine());
                        System.out.print("Date: ");
                        String date = input.nextLine();
                        System.out.println(
                            manager.addItem(new Magazine(mId, mTitle, mAuthor, issue, date))
                                ? "Added!"
                                : "ID already exists!"
                        );
                        break;
                    case "4":
                        System.out.print("Item ID: ");
                        String idB = input.nextLine();
                        System.out.print("Borrower Name: ");
                        String name = input.nextLine();
                        System.out.println(manager.borrowItem(idB, name) ? "Borrowed!" : "Cannot borrow.");
                        break;
                    case "5":
                        System.out.print("Item ID: ");
                        String idR = input.nextLine();
                        System.out.println(manager.returnItem(idR) ? "Returned!" : "Cannot return.");
                        break;
                    case "6":
                        System.out.print("Item ID: ");
                        LibraryItem found = manager.findItemById(input.nextLine());
                        if (found == null) {
                            System.out.println("Not found.");
                            break;
                        }
                        System.out.print("Days Late: ");
                        int days = Integer.parseInt(input.nextLine());
                        System.out.println("Late Fee = $" + found.calculateLateFee(days));
                        break;
                    case "7":
                        System.out.print("Query: ");
                        for (LibraryItem item : manager.searchItems(input.nextLine())) {
                            System.out.println(item);
                        }
                        break;
                    case "0":
                        manager.saveToFile(DATA_FILE);
                        System.out.println("Saved to " + DATA_FILE);
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}

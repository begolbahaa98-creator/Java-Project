import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LibraryManager {
    private final List<LibraryItem> items = new ArrayList<>();

    public boolean addItem(LibraryItem item) {
        if (item == null || findItemById(item.getItemId()) != null) {
            return false;
        }
        items.add(item);
        return true;
    }

    public boolean removeItem(String itemId) {
        LibraryItem item = findItemById(itemId);
        if (item != null) {
            return items.remove(item);
        }
        return false;
    }

    public LibraryItem findItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        for (LibraryItem item : items) {
            if (item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return item;
            }
        }
        return null;
    }

    public List<LibraryItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> searchItems(String query) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.matchesQuery(query)) {
                results.add(item);
            }
        }
        return results;
    }

    public boolean borrowItem(String itemId, String borrowerName) {
        LibraryItem item = findItemById(itemId);
        if (item == null || item.isBorrowed()) {
            return false;
        }
        item.borrow(borrowerName);
        return true;
    }

    public boolean returnItem(String itemId) {
        LibraryItem item = findItemById(itemId);
        if (item == null || !item.isBorrowed()) {
            return false;
        }
        item.returnItem();
        return true;
    }

    public void loadSampleData() {
        items.clear();
        addItem(new Book("B001", "The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 180));
        addItem(new Book("B002", "1984", "George Orwell", "Dystopian", 328));
        addItem(new Magazine("M001", "National Geographic", "Various", 285, "January 2024"));
    }

    public void saveToFile(String fileName) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (LibraryItem item : items) {
                out.println(item.toFileLine());
            }
        }
    }

    public void loadFromFile(String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            loadSampleData();
            return;
        }
        items.clear();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                LibraryItem item;
                if ("Book".equals(parts[0])) {
                    item = new Book(parts[1], parts[2], parts[3], parts[4], Integer.parseInt(parts[5]));
                } else {
                    item = new Magazine(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), parts[5]);
                }
                item.setBorrowed(Boolean.parseBoolean(parts[6]));
                item.setBorrowedBy(parts[7]);
                items.add(item);
            }
        }
    }
}

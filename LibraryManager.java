import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * LibraryManager - Manages the collection of LibraryItem objects.
 * Demonstrates Encapsulation, Polymorphism, Search/Filtering, and Persistence.
 */
public class LibraryManager {
    private final List<LibraryItem> items;

    public LibraryManager() {
        this.items = new ArrayList<>();
    }

    /**
     * Adds a new item if its ID is unique (case-insensitive).
     */
    public boolean addItem(LibraryItem item) {
        if (item == null || findItemById(item.getItemId()) != null) {
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * Removes an item by its ID.
     */
    public boolean removeItem(String itemId) {
        LibraryItem item = findItemById(itemId);
        if (item != null) {
            return items.remove(item);
        }
        return false;
    }

    /**
     * Finds an item by ID (case-insensitive).
     */
    public LibraryItem findItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        String target = itemId.trim();
        for (LibraryItem item : items) {
            if (item.getItemId().equalsIgnoreCase(target)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Returns an unmodifiable view of all items to preserve encapsulation.
     */
    public List<LibraryItem> getAllItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    /**
     * Filters items by search query, item type ("All", "Book", "Magazine"),
     * and status ("All", "Available", "Borrowed").
     */
    public List<LibraryItem> searchItems(String query, String typeFilter, String statusFilter) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (!item.matchesQuery(query)) {
                continue;
            }
            if (typeFilter != null && !"All".equalsIgnoreCase(typeFilter)) {
                if (!item.getItemType().equalsIgnoreCase(typeFilter)) {
                    continue;
                }
            }
            if ("Available".equalsIgnoreCase(statusFilter) && item.isBorrowed()) {
                continue;
            }
            if ("Borrowed".equalsIgnoreCase(statusFilter) && !item.isBorrowed()) {
                continue;
            }
            results.add(item);
        }
        return results;
    }

    public boolean borrowItem(String itemId, String borrowerName) {
        LibraryItem item = findItemById(itemId);
        if (item == null || item.isBorrowed() || borrowerName == null || borrowerName.trim().isEmpty()) {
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

    public int getTotalCount() {
        return items.size();
    }

    public int getBorrowedCount() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item.isBorrowed()) {
                count++;
            }
        }
        return count;
    }

    public int getAvailableCount() {
        return getTotalCount() - getBorrowedCount();
    }

    public void clear() {
        items.clear();
    }

    /**
     * Saves all library items to a binary file.
     */
    public void saveToFile(File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new ArrayList<>(items));
        }
    }

    /**
     * Loads library items from a binary file.
     */
    @SuppressWarnings("unchecked")
    public void loadFromFile(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<LibraryItem> loaded = (List<LibraryItem>) ois.readObject();
            items.clear();
            items.addAll(loaded);
        }
    }
}
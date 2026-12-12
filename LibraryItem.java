import java.io.Serializable;

/**
 * Abstract base class demonstrating Abstraction and Encapsulation.
 * Defines common state and polymorphic behavior for all library items.
 */
public abstract class LibraryItem implements Serializable {
    private static final long serialVersionUID = 1L;

    // Encapsulation: private fields with validated getters/setters
    private String itemId;
    private String title;
    private String author;
    private boolean isBorrowed;
    private String borrowedBy;
    private int daysBorrowed;

    public LibraryItem(String itemId, String title, String author) {
        setItemId(itemId);
        setTitle(title);
        setAuthor(author);
        this.isBorrowed = false;
        this.borrowedBy = "";
        this.daysBorrowed = 0;
    }

    // Getters
    public String getItemId() {
        return itemId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public boolean isBorrowed() {
        return isBorrowed;
    }

    public String getBorrowedBy() {
        return borrowedBy;
    }

    public int getDaysBorrowed() {
        return daysBorrowed;
    }

    // Setters with validation
    public void setItemId(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        this.itemId = itemId.trim();
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public void setBorrowed(boolean borrowed) {
        this.isBorrowed = borrowed;
    }

    public void setBorrowedBy(String borrowedBy) {
        this.borrowedBy = (borrowedBy == null) ? "" : borrowedBy.trim();
    }

    public void setDaysBorrowed(int daysBorrowed) {
        if (daysBorrowed < 0) {
            throw new IllegalArgumentException("Days borrowed cannot be negative.");
        }
        this.daysBorrowed = daysBorrowed;
    }

    /**
     * Abstraction: Returns the item category name (e.g., "Book", "Magazine").
     */
    public abstract String getItemType();

    /**
     * Abstraction: Returns formatted item-specific details.
     */
    public abstract String getDetails();

    /**
     * Abstraction: Returns the daily overdue fee rate for this item type.
     */
    public abstract double getDailyLateFee();

    /**
     * Abstraction: Returns the standard loan period in days for this item type.
     */
    public abstract int getMaxLoanDays();

    /**
     * Polymorphism: Calculates late fee based on days overdue.
     */
    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * getDailyLateFee();
    }

    /**
     * Borrow the item.
     */
    public void borrow(String borrowerName) {
        if (borrowerName == null || borrowerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        this.isBorrowed = true;
        this.borrowedBy = borrowerName.trim();
        this.daysBorrowed = 0;
    }

    /**
     * Return the item.
     */
    public void returnItem() {
        this.isBorrowed = false;
        this.borrowedBy = "";
        this.daysBorrowed = 0;
    }

    /**
     * Increment days borrowed (called daily).
     */
    public void incrementDaysBorrowed() {
        if (isBorrowed) {
            this.daysBorrowed++;
        }
    }

    /**
     * Checks if this item matches a search query (case-insensitive).
     */
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return itemId.toLowerCase().contains(q)
            || title.toLowerCase().contains(q)
            || author.toLowerCase().contains(q)
            || getItemType().toLowerCase().contains(q)
            || (isBorrowed && borrowedBy.toLowerCase().contains(q));
    }

    @Override
    public String toString() {
        return String.format("[%s] %s by %s - %s",
            itemId, title, author, isBorrowed ? "BORROWED" : "AVAILABLE");
    }
}
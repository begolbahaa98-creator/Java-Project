public abstract class LibraryItem {
    private String itemId;
    private String title;
    private String author;
    private boolean isBorrowed;
    private String borrowedBy;

    public LibraryItem(String itemId, String title, String author) {
        setItemId(itemId);
        setTitle(title);
        setAuthor(author);
        this.isBorrowed = false;
        this.borrowedBy = "";
    }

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

    public abstract String getItemType();

    public abstract double getDailyLateFee();

    public abstract int getMaxLoanDays();

    public abstract String toFileLine();

    public double calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        return daysLate * getDailyLateFee();
    }

    public void borrow(String borrowerName) {
        if (borrowerName == null || borrowerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        this.isBorrowed = true;
        this.borrowedBy = borrowerName.trim();
    }

    public void returnItem() {
        this.isBorrowed = false;
        this.borrowedBy = "";
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return itemId.toLowerCase().contains(q)
            || title.toLowerCase().contains(q)
            || author.toLowerCase().contains(q);
    }

    @Override
    public String toString() {
        return "[" + itemId + "] " + title + " by " + author +
               " (" + getItemType() + ") - " +
               (isBorrowed ? "BORROWED by " + borrowedBy : "AVAILABLE");
    }
}

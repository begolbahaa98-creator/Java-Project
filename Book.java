/**
 * Book class demonstrating Inheritance and Polymorphism.
 * Extends LibraryItem and provides Book-specific fields and behavior.
 */
public class Book extends LibraryItem {
    private static final long serialVersionUID = 1L;
    private static final double DAILY_LATE_FEE = 0.50;
    private static final int MAX_LOAN_DAYS = 14;

    // Encapsulation: private fields specific to Book
    private String isbn;
    private String genre;
    private int pageCount;

    public Book(String itemId, String title, String author, String isbn, String genre, int pageCount) {
        super(itemId, title, author);
        setIsbn(isbn);
        setGenre(genre);
        setPageCount(pageCount);
    }

    // Getters for Book-specific fields
    public String getIsbn() {
        return isbn;
    }

    public String getGenre() {
        return genre;
    }

    public int getPageCount() {
        return pageCount;
    }

    // Setters with validation
    public void setIsbn(String isbn) {
        this.isbn = (isbn == null) ? "" : isbn.trim();
    }

    public void setGenre(String genre) {
        this.genre = (genre == null || genre.trim().isEmpty()) ? "General" : genre.trim();
    }

    public void setPageCount(int pageCount) {
        if (pageCount <= 0) {
            throw new IllegalArgumentException("Page count must be greater than 0.");
        }
        this.pageCount = pageCount;
    }

    @Override
    public String getItemType() {
        return "Book";
    }

    @Override
    public double getDailyLateFee() {
        return DAILY_LATE_FEE;
    }

    @Override
    public int getMaxLoanDays() {
        return MAX_LOAN_DAYS;
    }

    @Override
    public String getDetails() {
        return String.format(
            "Type:       Book\n" +
            "ID:         %s\n" +
            "Title:      %s\n" +
            "Author:     %s\n" +
            "ISBN:       %s\n" +
            "Genre:      %s\n" +
            "Pages:      %d",
            getItemId(), getTitle(), getAuthor(),
            isbn.isEmpty() ? "N/A" : isbn, genre, pageCount
        );
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return isbn.toLowerCase().contains(q) || genre.toLowerCase().contains(q);
    }

    @Override
    public String toString() {
        return String.format("Book[%s] %s by %s (%s) - %s",
            getItemId(), getTitle(), getAuthor(), genre, isBorrowed() ? "BORROWED" : "AVAILABLE");
    }
}
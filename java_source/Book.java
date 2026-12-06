public class Book extends LibraryItem {
    private static final double DAILY_LATE_FEE = 0.50;
    private static final int MAX_LOAN_DAYS = 14;

    private String genre;
    private int pageCount;

    public Book(String itemId, String title, String author, String genre, int pageCount) {
        super(itemId, title, author);
        setGenre(genre);
        setPageCount(pageCount);
    }

    public String getGenre() {
        return genre;
    }

    public int getPageCount() {
        return pageCount;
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
    public String toFileLine() {
        return "Book|" + getItemId() + "|" + getTitle() + "|" + getAuthor() + "|"
             + genre + "|" + pageCount + "|" + isBorrowed() + "|" + getBorrowedBy();
    }
}

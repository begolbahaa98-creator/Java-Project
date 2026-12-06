public class Magazine extends LibraryItem {
    private static final double DAILY_LATE_FEE = 1.00;
    private static final int MAX_LOAN_DAYS = 7;

    private int issueNumber;
    private String publicationDate;

    public Magazine(String itemId, String title, String author, int issueNumber, String publicationDate) {
        super(itemId, title, author);
        setIssueNumber(issueNumber);
        setPublicationDate(publicationDate);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public String getPublicationDate() {
        return publicationDate;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than 0.");
        }
        this.issueNumber = issueNumber;
    }

    public void setPublicationDate(String publicationDate) {
        this.publicationDate = (publicationDate == null || publicationDate.trim().isEmpty())
            ? "N/A" : publicationDate.trim();
    }

    @Override
    public String getItemType() {
        return "Magazine";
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
        return "Magazine|" + getItemId() + "|" + getTitle() + "|" + getAuthor() + "|"
             + issueNumber + "|" + publicationDate + "|" + isBorrowed() + "|" + getBorrowedBy();
    }
}

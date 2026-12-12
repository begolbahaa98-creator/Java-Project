/**
 * Magazine class demonstrating Inheritance and Polymorphism.
 * Extends LibraryItem and provides Magazine-specific fields and behavior.
 */
public class Magazine extends LibraryItem {
    private static final long serialVersionUID = 1L;
    private static final double DAILY_LATE_FEE = 1.00;
    private static final int MAX_LOAN_DAYS = 7;

    // Encapsulation: private fields specific to Magazine
    private String issn;
    private int issueNumber;
    private String publicationDate;

    public Magazine(String itemId, String title, String author, String issn, int issueNumber, String publicationDate) {
        super(itemId, title, author);
        setIssn(issn);
        setIssueNumber(issueNumber);
        setPublicationDate(publicationDate);
    }

    // Getters for Magazine-specific fields
    public String getIssn() {
        return issn;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public String getPublicationDate() {
        return publicationDate;
    }

    // Setters with validation
    public void setIssn(String issn) {
        this.issn = (issn == null) ? "" : issn.trim();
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
    public String getDetails() {
        return String.format(
            "Type:       Magazine\n" +
            "ID:         %s\n" +
            "Title:      %s\n" +
            "Editor:     %s\n" +
            "ISSN:       %s\n" +
            "Issue #:    %d\n" +
            "Published:  %s",
            getItemId(), getTitle(), getAuthor(),
            issn.isEmpty() ? "N/A" : issn, issueNumber, publicationDate
        );
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return issn.toLowerCase().contains(q)
            || publicationDate.toLowerCase().contains(q)
            || String.valueOf(issueNumber).equals(q);
    }

    @Override
    public String toString() {
        return String.format("Magazine[%s] %s (Issue #%d) - %s",
            getItemId(), getTitle(), issueNumber, isBorrowed() ? "BORROWED" : "AVAILABLE");
    }
}
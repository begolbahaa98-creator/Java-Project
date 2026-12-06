import { LibraryItem, type SerializedLibraryItem } from './LibraryItem';

/**
 * Magazine class demonstrating Inheritance and Polymorphism.
 * Extends LibraryItem and provides Magazine-specific fields and behavior.
 */
export class Magazine extends LibraryItem {
  private static readonly DAILY_LATE_FEE = 1.0;
  private static readonly MAX_LOAN_DAYS = 7;

  private issn!: string;
  private issueNumber!: number;
  private publicationDate!: string;

  constructor(
    itemId: string,
    title: string,
    author: string,
    issn: string,
    issueNumber: number,
    publicationDate: string
  ) {
    super(itemId, title, author);
    this.setIssn(issn);
    this.setIssueNumber(issueNumber);
    this.setPublicationDate(publicationDate);
  }

  public getIssn(): string {
    return this.issn;
  }

  public getIssueNumber(): number {
    return this.issueNumber;
  }

  public getPublicationDate(): string {
    return this.publicationDate;
  }

  public setIssn(issn: string): void {
    this.issn = issn ? issn.trim() : '';
  }

  public setIssueNumber(issueNumber: number): void {
    if (!Number.isInteger(issueNumber) || issueNumber <= 0) {
      throw new Error('Issue number must be greater than 0.');
    }
    this.issueNumber = issueNumber;
  }

  public setPublicationDate(publicationDate: string): void {
    this.publicationDate =
      !publicationDate || publicationDate.trim().length === 0
        ? 'N/A'
        : publicationDate.trim();
  }

  public getItemType(): string {
    return 'Magazine';
  }

  public getDailyLateFee(): number {
    return Magazine.DAILY_LATE_FEE;
  }

  public getMaxLoanDays(): number {
    return Magazine.MAX_LOAN_DAYS;
  }

  public getRuntimeClassName(): string {
    return 'Magazine';
  }

  public getDetails(): string {
    return [
      `Type:       Magazine`,
      `ID:         ${this.getItemId()}`,
      `Title:      ${this.getTitle()}`,
      `Editor:     ${this.getAuthor()}`,
      `ISSN:       ${this.issn.length === 0 ? 'N/A' : this.issn}`,
      `Issue #:    ${this.issueNumber}`,
      `Published:  ${this.publicationDate}`,
    ].join('\n');
  }

  public override matchesQuery(query: string): boolean {
    if (super.matchesQuery(query)) {
      return true;
    }
    const q = query.trim().toLowerCase();
    return (
      this.issn.toLowerCase().includes(q) ||
      this.publicationDate.toLowerCase().includes(q) ||
      String(this.issueNumber) === q
    );
  }

  public toJSON(): SerializedLibraryItem {
    return {
      kind: 'Magazine',
      itemId: this.getItemId(),
      title: this.getTitle(),
      author: this.getAuthor(),
      isBorrowed: this.isBorrowed(),
      borrowedBy: this.getBorrowedBy(),
      daysBorrowed: this.getDaysBorrowed(),
      issn: this.issn,
      issueNumber: this.issueNumber,
      publicationDate: this.publicationDate,
    };
  }
}

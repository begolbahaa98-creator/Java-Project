import { LibraryItem, type SerializedLibraryItem } from './LibraryItem';

/**
 * Book class demonstrating Inheritance and Polymorphism.
 * Extends LibraryItem and provides Book-specific fields and behavior.
 */
export class Book extends LibraryItem {
  private static readonly DAILY_LATE_FEE = 0.5;
  private static readonly MAX_LOAN_DAYS = 14;

  private isbn!: string;
  private genre!: string;
  private pageCount!: number;

  constructor(
    itemId: string,
    title: string,
    author: string,
    isbn: string,
    genre: string,
    pageCount: number
  ) {
    super(itemId, title, author);
    this.setIsbn(isbn);
    this.setGenre(genre);
    this.setPageCount(pageCount);
  }

  public getIsbn(): string {
    return this.isbn;
  }

  public getGenre(): string {
    return this.genre;
  }

  public getPageCount(): number {
    return this.pageCount;
  }

  public setIsbn(isbn: string): void {
    this.isbn = isbn ? isbn.trim() : '';
  }

  public setGenre(genre: string): void {
    this.genre = !genre || genre.trim().length === 0 ? 'General' : genre.trim();
  }

  public setPageCount(pageCount: number): void {
    if (!Number.isInteger(pageCount) || pageCount <= 0) {
      throw new Error('Page count must be greater than 0.');
    }
    this.pageCount = pageCount;
  }

  public getItemType(): string {
    return 'Book';
  }

  public getDailyLateFee(): number {
    return Book.DAILY_LATE_FEE;
  }

  public getMaxLoanDays(): number {
    return Book.MAX_LOAN_DAYS;
  }

  public getRuntimeClassName(): string {
    return 'Book';
  }

  public getDetails(): string {
    return [
      `Type:       Book`,
      `ID:         ${this.getItemId()}`,
      `Title:      ${this.getTitle()}`,
      `Author:     ${this.getAuthor()}`,
      `ISBN:       ${this.isbn.length === 0 ? 'N/A' : this.isbn}`,
      `Genre:      ${this.genre}`,
      `Pages:      ${this.pageCount}`,
    ].join('\n');
  }

  public override matchesQuery(query: string): boolean {
    if (super.matchesQuery(query)) {
      return true;
    }
    const q = query.trim().toLowerCase();
    return (
      this.isbn.toLowerCase().includes(q) ||
      this.genre.toLowerCase().includes(q)
    );
  }

  public toJSON(): SerializedLibraryItem {
    return {
      kind: 'Book',
      itemId: this.getItemId(),
      title: this.getTitle(),
      author: this.getAuthor(),
      isBorrowed: this.isBorrowed(),
      borrowedBy: this.getBorrowedBy(),
      daysBorrowed: this.getDaysBorrowed(),
      isbn: this.isbn,
      genre: this.genre,
      pageCount: this.pageCount,
    };
  }
}

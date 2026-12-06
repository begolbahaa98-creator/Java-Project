export interface SerializedLibraryItem {
  kind: 'Book' | 'Magazine';
  itemId: string;
  title: string;
  author: string;
  isBorrowed: boolean;
  borrowedBy: string;
  daysBorrowed: number;
  // Book fields
  isbn?: string;
  genre?: string;
  pageCount?: number;
  // Magazine fields
  issn?: string;
  issueNumber?: number;
  publicationDate?: string;
}

/**
 * Abstract base class demonstrating Abstraction and Encapsulation.
 * Defines common state and polymorphic behavior for all library items.
 */
export abstract class LibraryItem {
  private itemId!: string;
  private title!: string;
  private author!: string;
  private _isBorrowed: boolean;
  private borrowedBy: string;
  private daysBorrowed: number;

  constructor(itemId: string, title: string, author: string) {
    this.setItemId(itemId);
    this.setTitle(title);
    this.setAuthor(author);
    this._isBorrowed = false;
    this.borrowedBy = '';
    this.daysBorrowed = 0;
  }

  public getItemId(): string {
    return this.itemId;
  }

  public getTitle(): string {
    return this.title;
  }

  public getAuthor(): string {
    return this.author;
  }

  public isBorrowed(): boolean {
    return this._isBorrowed;
  }

  public getBorrowedBy(): string {
    return this.borrowedBy;
  }

  public getDaysBorrowed(): number {
    return this.daysBorrowed;
  }

  public setItemId(itemId: string): void {
    if (!itemId || itemId.trim().length === 0) {
      throw new Error('Item ID cannot be empty.');
    }
    this.itemId = itemId.trim();
  }

  public setTitle(title: string): void {
    if (!title || title.trim().length === 0) {
      throw new Error('Title cannot be empty.');
    }
    this.title = title.trim();
  }

  public setAuthor(author: string): void {
    if (!author || author.trim().length === 0) {
      throw new Error('Author cannot be empty.');
    }
    this.author = author.trim();
  }

  public setBorrowed(borrowed: boolean): void {
    this._isBorrowed = borrowed;
  }

  public setBorrowedBy(borrowedBy: string): void {
    this.borrowedBy = borrowedBy ? borrowedBy.trim() : '';
  }

  public setDaysBorrowed(daysBorrowed: number): void {
    if (daysBorrowed < 0) {
      throw new Error('Days borrowed cannot be negative.');
    }
    this.daysBorrowed = daysBorrowed;
  }

  public abstract getItemType(): string;

  public abstract getDetails(): string;

  public abstract getDailyLateFee(): number;

  public abstract getMaxLoanDays(): number;

  public abstract getRuntimeClassName(): string;

  public abstract toJSON(): SerializedLibraryItem;

  public calculateLateFee(daysLate: number): number {
    if (daysLate <= 0) {
      return 0.0;
    }
    return daysLate * this.getDailyLateFee();
  }

  public borrow(borrowerName: string): void {
    if (!borrowerName || borrowerName.trim().length === 0) {
      throw new Error('Borrower name cannot be empty.');
    }
    this._isBorrowed = true;
    this.borrowedBy = borrowerName.trim();
    this.daysBorrowed = 0;
  }

  public returnItem(): void {
    this._isBorrowed = false;
    this.borrowedBy = '';
    this.daysBorrowed = 0;
  }

  public incrementDaysBorrowed(): void {
    if (this._isBorrowed) {
      this.daysBorrowed++;
    }
  }

  public matchesQuery(query: string): boolean {
    if (!query || query.trim().length === 0) {
      return true;
    }
    const q = query.trim().toLowerCase();
    return (
      this.itemId.toLowerCase().includes(q) ||
      this.title.toLowerCase().includes(q) ||
      this.author.toLowerCase().includes(q) ||
      this.getItemType().toLowerCase().includes(q) ||
      (this._isBorrowed && this.borrowedBy.toLowerCase().includes(q))
    );
  }

  public toString(): string {
    return `[${this.itemId}] ${this.title} by ${this.author} - ${this._isBorrowed ? 'BORROWED' : 'AVAILABLE'}`;
  }
}

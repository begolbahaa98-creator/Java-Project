import { LibraryItem, type SerializedLibraryItem } from './LibraryItem';
import { Book } from './Book';
import { Magazine } from './Magazine';

const STORAGE_KEY = 'library_management_system_data_v1';

/**
 * LibraryManager - Manages the collection of LibraryItem objects.
 * Demonstrates Encapsulation, Polymorphism, Search/Filtering, and Persistence.
 */
export class LibraryManager {
  private items: LibraryItem[] = [];

  public addItem(item: LibraryItem | null): boolean {
    if (!item || this.findItemById(item.getItemId()) !== null) {
      return false;
    }
    this.items.push(item);
    return true;
  }

  public removeItem(itemId: string): boolean {
    const item = this.findItemById(itemId);
    if (!item) {
      return false;
    }
    const index = this.items.indexOf(item);
    if (index !== -1) {
      this.items.splice(index, 1);
      return true;
    }
    return false;
  }

  public findItemById(itemId: string | null | undefined): LibraryItem | null {
    if (!itemId) {
      return null;
    }
    const target = itemId.trim().toLowerCase();
    for (const item of this.items) {
      if (item.getItemId().toLowerCase() === target) {
        return item;
      }
    }
    return null;
  }

  public getAllItems(): readonly LibraryItem[] {
    return [...this.items];
  }

  public searchItems(
    query: string,
    typeFilter: string,
    statusFilter: string
  ): LibraryItem[] {
    const results: LibraryItem[] = [];
    for (const item of this.items) {
      if (!item.matchesQuery(query)) {
        continue;
      }
      if (typeFilter && typeFilter.toLowerCase() !== 'all') {
        if (item.getItemType().toLowerCase() !== typeFilter.toLowerCase()) {
          continue;
        }
      }
      if (statusFilter.toLowerCase() === 'available' && item.isBorrowed()) {
        continue;
      }
      if (statusFilter.toLowerCase() === 'borrowed' && !item.isBorrowed()) {
        continue;
      }
      results.push(item);
    }
    return results;
  }

  public borrowItem(itemId: string, borrowerName: string): boolean {
    const item = this.findItemById(itemId);
    if (!item || item.isBorrowed() || !borrowerName || borrowerName.trim().length === 0) {
      return false;
    }
    item.borrow(borrowerName);
    return true;
  }

  public returnItem(itemId: string): boolean {
    const item = this.findItemById(itemId);
    if (!item || !item.isBorrowed()) {
      return false;
    }
    item.returnItem();
    return true;
  }

  public getTotalCount(): number {
    return this.items.length;
  }

  public getBorrowedCount(): number {
    return this.items.filter((item) => item.isBorrowed()).length;
  }

  public getAvailableCount(): number {
    return this.getTotalCount() - this.getBorrowedCount();
  }

  public clear(): void {
    this.items = [];
  }

  public loadSampleData(): void {
    this.clear();
    this.addItem(
      new Book(
        'B001',
        'The Great Gatsby',
        'F. Scott Fitzgerald',
        '9780743273565',
        'Fiction',
        180
      )
    );
    this.addItem(
      new Book(
        'B002',
        'To Kill a Mockingbird',
        'Harper Lee',
        '9780061120084',
        'Fiction',
        281
      )
    );
    this.addItem(
      new Book(
        'B003',
        '1984',
        'George Orwell',
        '9780451524935',
        'Dystopian',
        328
      )
    );
    this.addItem(
      new Book(
        'B004',
        'Clean Code',
        'Robert C. Martin',
        '9780132350884',
        'Programming',
        464
      )
    );
    this.addItem(
      new Magazine(
        'M001',
        'National Geographic',
        'Various',
        '0027-9358',
        285,
        'January 2024'
      )
    );
    this.addItem(
      new Magazine('M002', 'TIME', 'Various', '0040-781X', 12, 'March 2024')
    );
    this.addItem(
      new Magazine(
        'M003',
        'Scientific American',
        'Various',
        '0036-8733',
        45,
        'February 2024'
      )
    );
  }

  public saveToStorage(): boolean {
    try {
      const serialized = this.items.map((item) => item.toJSON());
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(serialized));
      return true;
    } catch {
      return false;
    }
  }

  public loadFromStorage(): boolean {
    try {
      const raw = window.localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        return false;
      }
      const parsed = JSON.parse(raw) as SerializedLibraryItem[];
      if (!Array.isArray(parsed)) {
        return false;
      }
      const loaded: LibraryItem[] = [];
      for (const entry of parsed) {
        let item: LibraryItem;
        if (entry.kind === 'Book') {
          item = new Book(
            entry.itemId,
            entry.title,
            entry.author,
            entry.isbn ?? '',
            entry.genre ?? 'General',
            entry.pageCount ?? 1
          );
        } else if (entry.kind === 'Magazine') {
          item = new Magazine(
            entry.itemId,
            entry.title,
            entry.author,
            entry.issn ?? '',
            entry.issueNumber ?? 1,
            entry.publicationDate ?? 'N/A'
          );
        } else {
          continue;
        }
        item.setBorrowed(Boolean(entry.isBorrowed));
        item.setBorrowedBy(entry.borrowedBy ?? '');
        item.setDaysBorrowed(entry.daysBorrowed ?? 0);
        loaded.push(item);
      }
      this.items = loaded;
      return true;
    } catch {
      return false;
    }
  }
}

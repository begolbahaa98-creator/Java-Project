import React, { useMemo, useRef, useState } from 'react';
import { LibraryManager } from './models/LibraryManager';
import { LibraryItem } from './models/LibraryItem';
import { Book } from './models/Book';
import { Magazine } from './models/Magazine';
import { ItemFormModal, type ItemFormMode } from './components/ItemFormModal';
import { ActionModals, type ActionDialogState } from './components/ActionModals';

const currencyFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
});

function formatCurrency(value: number): string {
  return currencyFormatter.format(value);
}

function buildDefaultDetails(): string {
  return [
    'Select an item from the catalog to view full details.',
    '',
    'Tips:',
    '  * Double-click any item to edit it (Books & Magazines).',
    '  * Use the Search bar and dropdowns to filter in real time.',
    '  * Changes are saved automatically to browser storage.',
    '',
    'OOP Concepts Demonstrated:',
    '  - Abstraction:   LibraryItem abstract base class',
    '  - Inheritance:   Book & Magazine extend LibraryItem',
    '  - Encapsulation: Validated fields with getters/setters',
    '  - Polymorphism:  Dynamic fee rates, loan limits & rendering',
  ].join('\n');
}

function buildItemDetails(item: LibraryItem): string {
  const lines = [
    '========================================',
    item.getDetails(),
    '========================================',
    '',
    `Status:         ${item.isBorrowed() ? 'BORROWED' : 'AVAILABLE'}`,
  ];

  if (item.isBorrowed()) {
    lines.push(`Borrowed By:    ${item.getBorrowedBy()}`);
    lines.push(`Days Borrowed:  ${item.getDaysBorrowed()}`);
  }

  lines.push('');
  lines.push('--- Loan Policy (Polymorphic) ---');
  lines.push(`Runtime Class:  ${item.getRuntimeClassName()}`);
  lines.push(`Max Loan Days:  ${item.getMaxLoanDays()} days`);
  lines.push(`Daily Late Fee: ${formatCurrency(item.getDailyLateFee())}/day`);
  lines.push(`5 Days Late:    ${formatCurrency(item.calculateLateFee(5))}`);
  lines.push(`10 Days Late:   ${formatCurrency(item.calculateLateFee(10))}`);

  return lines.join('\n');
}

export function App(): React.ReactElement {
  const managerRef = useRef<LibraryManager | null>(null);
  const initialStatusRef = useRef<string>('Ready');

  if (!managerRef.current) {
    const manager = new LibraryManager();
    const loaded = manager.loadFromStorage();
    if (loaded) {
      initialStatusRef.current = `Loaded ${manager.getTotalCount()} items from saved storage`;
    } else {
      manager.loadSampleData();
      initialStatusRef.current = 'Ready';
    }
    managerRef.current = manager;
  }

  const libraryManager = managerRef.current;

  const [, setVersion] = useState(0);
  const [searchQuery, setSearchQuery] = useState('');
  const [typeFilter, setTypeFilter] = useState('All');
  const [statusFilter, setStatusFilter] = useState('All');
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [statusText, setStatusText] = useState(initialStatusRef.current);

  const [formMode, setFormMode] = useState<ItemFormMode | null>(null);
  const [actionDialog, setActionDialog] = useState<ActionDialogState>(null);

  const refresh = () => setVersion((v) => v + 1);

  const saveQuietly = () => {
    const ok = libraryManager.saveToStorage();
    if (!ok) {
      setStatusText('Warning: Failed to save data to browser storage');
    }
  };

  const filteredItems = libraryManager.searchItems(
    searchQuery,
    typeFilter,
    statusFilter
  );

  const selectedItem = useMemo(() => {
    if (!selectedId) return null;
    return (
      filteredItems.find(
        (item) => item.getItemId().toLowerCase() === selectedId.toLowerCase()
      ) ?? null
    );
  }, [filteredItems, selectedId]);

  const totalCount = libraryManager.getTotalCount();
  const availableCount = libraryManager.getAvailableCount();
  const borrowedCount = libraryManager.getBorrowedCount();

  const handleClearFilters = () => {
    setSearchQuery('');
    setTypeFilter('All');
    setStatusFilter('All');
  };

  const handleEditSelected = (itemToEdit?: LibraryItem | null) => {
    const target = itemToEdit ?? selectedItem;
    if (!target) return;
    if (target instanceof Book) {
      setFormMode({ kind: 'edit-book', item: target });
    } else if (target instanceof Magazine) {
      setFormMode({ kind: 'edit-magazine', item: target });
    }
  };

  const handleSubmitBook = (data: {
    isEdit: boolean;
    itemId: string;
    title: string;
    author: string;
    isbn: string;
    genre: string;
    pageCountRaw: string;
  }): string | null => {
    const trimmedPages = data.pageCountRaw.trim();
    if (!/^-?\d+$/.test(trimmedPages)) {
      return 'Page count must be a valid integer.';
    }
    const pages = Number.parseInt(trimmedPages, 10);

    try {
      if (data.isEdit) {
        const existing = libraryManager.findItemById(data.itemId);
        if (!(existing instanceof Book)) {
          return 'Selected item could not be found.';
        }
        existing.setTitle(data.title);
        existing.setAuthor(data.author);
        existing.setIsbn(data.isbn);
        existing.setGenre(data.genre);
        existing.setPageCount(pages);

        saveQuietly();
        refresh();
        setFormMode(null);
        setStatusText(`Updated book: ${existing.getTitle()}`);
        return null;
      } else {
        const id = data.itemId.trim();
        if (libraryManager.findItemById(id) !== null) {
          return `Item ID '${id}' already exists!`;
        }
        const book = new Book(
          id,
          data.title,
          data.author,
          data.isbn,
          data.genre,
          pages
        );
        libraryManager.addItem(book);
        saveQuietly();
        setSelectedId(book.getItemId());
        refresh();
        setFormMode(null);
        setStatusText(`Added book: ${book.getTitle()}`);
        return null;
      }
    } catch (err) {
      return err instanceof Error ? err.message : 'Invalid book input.';
    }
  };

  const handleSubmitMagazine = (data: {
    isEdit: boolean;
    itemId: string;
    title: string;
    author: string;
    issn: string;
    issueNumberRaw: string;
    publicationDate: string;
  }): string | null => {
    const trimmedIssue = data.issueNumberRaw.trim();
    if (!/^-?\d+$/.test(trimmedIssue)) {
      return 'Issue number must be a valid integer.';
    }
    const issueNumber = Number.parseInt(trimmedIssue, 10);

    try {
      if (data.isEdit) {
        const existing = libraryManager.findItemById(data.itemId);
        if (!(existing instanceof Magazine)) {
          return 'Selected item could not be found.';
        }
        existing.setTitle(data.title);
        existing.setAuthor(data.author);
        existing.setIssn(data.issn);
        existing.setIssueNumber(issueNumber);
        existing.setPublicationDate(data.publicationDate);

        saveQuietly();
        refresh();
        setFormMode(null);
        setStatusText(`Updated magazine: ${existing.getTitle()}`);
        return null;
      } else {
        const id = data.itemId.trim();
        if (libraryManager.findItemById(id) !== null) {
          return `Item ID '${id}' already exists!`;
        }
        const magazine = new Magazine(
          id,
          data.title,
          data.author,
          data.issn,
          issueNumber,
          data.publicationDate
        );
        libraryManager.addItem(magazine);
        saveQuietly();
        setSelectedId(magazine.getItemId());
        refresh();
        setFormMode(null);
        setStatusText(`Added magazine: ${magazine.getTitle()}`);
        return null;
      }
    } catch (err) {
      return err instanceof Error ? err.message : 'Invalid magazine input.';
    }
  };

  const handleConfirmBorrow = (itemId: string, borrowerName: string) => {
    const item = libraryManager.findItemById(itemId);
    if (item && libraryManager.borrowItem(itemId, borrowerName)) {
      saveQuietly();
      refresh();
      setStatusText(`Borrowed '${item.getTitle()}' to ${borrowerName.trim()}`);
    }
    setActionDialog(null);
  };

  const handleConfirmReturn = (itemId: string) => {
    const item = libraryManager.findItemById(itemId);
    if (item && libraryManager.returnItem(itemId)) {
      saveQuietly();
      refresh();
      setStatusText(`Returned '${item.getTitle()}'`);
    }
    setActionDialog(null);
  };

  const handleConfirmDelete = (itemId: string) => {
    const item = libraryManager.findItemById(itemId);
    if (item && libraryManager.removeItem(itemId)) {
      if (selectedId?.toLowerCase() === itemId.toLowerCase()) {
        setSelectedId(null);
      }
      saveQuietly();
      refresh();
      setStatusText(`Deleted item: ${item.getTitle()}`);
    }
    setActionDialog(null);
  };

  const handleCalculateLateFee = (
    item: LibraryItem,
    daysLateRaw: string
  ): string | null => {
    const trimmed = daysLateRaw.trim();
    if (!/^-?\d+$/.test(trimmed)) {
      return 'Please enter a valid number.';
    }
    const daysLate = Number.parseInt(trimmed, 10);
    if (daysLate < 0) {
      return 'Days late cannot be negative.';
    }
    const fee = item.calculateLateFee(daysLate);
    setActionDialog({
      kind: 'late-fee-result',
      itemTitle: item.getTitle(),
      itemType: item.getItemType(),
      daysLate,
      dailyRateFormatted: formatCurrency(item.getDailyLateFee()),
      totalFeeFormatted: formatCurrency(fee),
    });
    return null;
  };

  const handleConfirmReset = () => {
    libraryManager.loadSampleData();
    saveQuietly();
    setSelectedId(null);
    refresh();
    setActionDialog(null);
    setStatusText('Catalog reset to default sample data.');
  };

  const hasSelection = selectedItem !== null;

  return (
    <div className="flex h-screen min-h-[580px] flex-col bg-[#f1f5f9] text-[#0f172a] select-none">
      {/* ===== TOP HEADER + SEARCH BAR ===== */}
      <header className="shrink-0">
        <div className="flex flex-wrap items-center justify-between gap-4 bg-[#1e293b] px-5 py-3.5">
          <div>
            <h1 className="text-[22px] font-bold leading-tight text-white">
              Library Management System
            </h1>
            <p className="mt-0.5 text-xs text-[#94a3b8]">
              OOP Architecture: Abstraction, Inheritance, Encapsulation &amp; Polymorphism
            </p>
          </div>
          <div className="text-[13px] font-bold text-[#e2e8f0]">
            Total: {totalCount} &nbsp;|&nbsp; Available: {availableCount} &nbsp;|&nbsp; Borrowed:{' '}
            {borrowedCount}
          </div>
        </div>

        {/* Search & Filter Bar */}
        <div className="flex flex-wrap items-center gap-2.5 border-b border-[#cbd5e1] bg-white px-3 py-2">
          <label htmlFor="search-input" className="text-xs font-bold text-[#0f172a]">
            Search:
          </label>
          <input
            id="search-input"
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="ID, Title, Author, ISBN/ISSN, Genre, or Borrower"
            title="Search by ID, Title, Author, ISBN/ISSN, Genre, or Borrower"
            className="w-60 rounded border border-slate-300 bg-white px-2.5 py-1 text-[13px] text-[#0f172a] focus:border-blue-500 focus:outline-none"
          />

          <label htmlFor="type-filter" className="ml-1 text-xs font-bold text-[#0f172a]">
            Type:
          </label>
          <select
            id="type-filter"
            value={typeFilter}
            onChange={(e) => setTypeFilter(e.target.value)}
            className="rounded border border-slate-300 bg-white px-2 py-1 text-xs text-[#0f172a] focus:border-blue-500 focus:outline-none"
          >
            <option value="All">All</option>
            <option value="Book">Book</option>
            <option value="Magazine">Magazine</option>
          </select>

          <label htmlFor="status-filter" className="ml-1 text-xs font-bold text-[#0f172a]">
            Status:
          </label>
          <select
            id="status-filter"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="rounded border border-slate-300 bg-white px-2 py-1 text-xs text-[#0f172a] focus:border-blue-500 focus:outline-none"
          >
            <option value="All">All</option>
            <option value="Available">Available</option>
            <option value="Borrowed">Borrowed</option>
          </select>

          <button
            type="button"
            onClick={handleClearFilters}
            className="rounded-lg bg-[#475569] px-3.5 py-1.5 text-xs font-bold text-white hover:bg-[#334155] active:bg-[#1e293b] cursor-pointer"
          >
            Clear Filters
          </button>
        </div>
      </header>

      {/* ===== CENTER SPLIT PANE ===== */}
      <main className="grid min-h-0 flex-1 grid-cols-1 gap-3 px-4 py-3 md:grid-cols-[1.15fr_0.85fr]">
        {/* Left: Library Catalog */}
        <section className="flex min-h-0 flex-col rounded-none border border-[#cbd5e1] bg-white p-2.5">
          <h2 className="mb-1.5 text-sm font-bold text-[#0f172a]">
            Library Catalog
          </h2>
          <div
            className="min-h-0 flex-1 overflow-y-auto border border-[#cbd5e1] bg-white"
            role="listbox"
            aria-label="Library Catalog"
          >
            {filteredItems.length === 0 ? (
              <div className="p-6 text-center text-xs text-[#64748b]">
                No library items match the current search or filters.
              </div>
            ) : (
              filteredItems.map((item, index) => {
                const isSelected =
                  selectedItem?.getItemId().toLowerCase() ===
                  item.getItemId().toLowerCase();
                const isBorrowed = item.isBorrowed();

                return (
                  <div
                    key={item.getItemId()}
                    role="option"
                    aria-selected={isSelected}
                    tabIndex={0}
                    onClick={() => setSelectedId(item.getItemId())}
                    onDoubleClick={() => {
                      setSelectedId(item.getItemId());
                      handleEditSelected(item);
                    }}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter') {
                        setSelectedId(item.getItemId());
                        handleEditSelected(item);
                      } else if (e.key === ' ') {
                        e.preventDefault();
                        setSelectedId(item.getItemId());
                      }
                    }}
                    className={`flex items-center justify-between gap-2.5 border-b border-[#e2e8f0] px-2.5 py-2 cursor-pointer transition-colors ${
                      isSelected
                        ? 'bg-[#dbeafe]'
                        : index % 2 === 0
                          ? 'bg-white hover:bg-slate-100/70'
                          : 'bg-[#f8fafc] hover:bg-slate-100/70'
                    }`}
                  >
                    <div className="min-w-0 flex-1">
                      <div
                        className={`truncate text-[13px] font-bold ${
                          isSelected ? 'text-[#1e3a8a]' : 'text-[#0f172a]'
                        }`}
                      >
                        [{item.getItemId()}] {item.getTitle()}
                      </div>
                      <div
                        className={`mt-0.5 truncate text-[11px] ${
                          isSelected ? 'text-[#334155]' : 'text-[#64748b]'
                        }`}
                      >
                        {item.getItemType()} &nbsp;|&nbsp; {item.getAuthor()}
                      </div>
                    </div>

                    <span
                      className={`shrink-0 px-2 py-0.5 text-[10px] font-bold ${
                        isBorrowed
                          ? 'bg-[#fee2e2] text-[#b91c1c]'
                          : 'bg-[#dcfce7] text-[#15803d]'
                      }`}
                    >
                      {isBorrowed ? 'BORROWED' : 'AVAILABLE'}
                    </span>
                  </div>
                );
              })
            )}
          </div>
        </section>

        {/* Right: Item Details & Polymorphism Inspector */}
        <section className="flex min-h-0 flex-col rounded-none border border-[#cbd5e1] bg-white p-2.5">
          <h2 className="mb-1.5 text-sm font-bold text-[#0f172a]">
            Item Details &amp; Polymorphism Inspector
          </h2>
          <div className="min-h-0 flex-1 overflow-y-auto border border-[#cbd5e1] bg-[#f8fafc] p-3">
            <pre className="whitespace-pre-wrap break-words font-mono text-[13px] leading-relaxed text-[#0f172a] select-text">
              {selectedItem
                ? buildItemDetails(selectedItem)
                : buildDefaultDetails()}
            </pre>
          </div>
        </section>
      </main>

      {/* ===== BOTTOM PANEL: ACTION BUTTONS + STATUS BAR ===== */}
      <footer className="shrink-0 bg-[#f1f5f9]">
        <div className="flex flex-wrap items-center justify-center gap-2 border-y border-[#cbd5e1] bg-white px-3 py-2.5">
          <button
            type="button"
            onClick={() => setFormMode({ kind: 'add-book' })}
            className="rounded-lg bg-[#16a34a] px-3.5 py-2 text-xs font-bold text-white hover:bg-[#15803d] active:bg-[#166534] cursor-pointer"
          >
            + Add Book
          </button>

          <button
            type="button"
            onClick={() => setFormMode({ kind: 'add-magazine' })}
            className="rounded-lg bg-[#2563eb] px-3.5 py-2 text-xs font-bold text-white hover:bg-[#1d4ed8] active:bg-[#1e40af] cursor-pointer"
          >
            + Add Magazine
          </button>

          <button
            type="button"
            disabled={!hasSelection}
            onClick={() => handleEditSelected()}
            className={`rounded-lg px-3.5 py-2 text-xs font-bold ${
              hasSelection
                ? 'bg-[#4f46e5] text-white hover:bg-[#4338ca] active:bg-[#3730a3] cursor-pointer'
                : 'bg-[#e2e8f0] text-[#94a3b8] cursor-not-allowed'
            }`}
          >
            Edit Item
          </button>

          <button
            type="button"
            disabled={!hasSelection}
            onClick={() =>
              selectedItem &&
              setActionDialog({ kind: 'delete', item: selectedItem })
            }
            className={`rounded-lg px-3.5 py-2 text-xs font-bold ${
              hasSelection
                ? 'bg-[#dc2626] text-white hover:bg-[#b91c1c] active:bg-[#991b1b] cursor-pointer'
                : 'bg-[#e2e8f0] text-[#94a3b8] cursor-not-allowed'
            }`}
          >
            Delete Item
          </button>

          <button
            type="button"
            disabled={!hasSelection || selectedItem.isBorrowed()}
            onClick={() =>
              selectedItem &&
              !selectedItem.isBorrowed() &&
              setActionDialog({ kind: 'borrow', item: selectedItem })
            }
            className={`rounded-lg px-3.5 py-2 text-xs font-bold ${
              hasSelection && !selectedItem.isBorrowed()
                ? 'bg-[#d97706] text-white hover:bg-[#b45309] active:bg-[#92400e] cursor-pointer'
                : 'bg-[#e2e8f0] text-[#94a3b8] cursor-not-allowed'
            }`}
          >
            Borrow
          </button>

          <button
            type="button"
            disabled={!hasSelection || !selectedItem.isBorrowed()}
            onClick={() =>
              selectedItem &&
              selectedItem.isBorrowed() &&
              setActionDialog({ kind: 'return', item: selectedItem })
            }
            className={`rounded-lg px-3.5 py-2 text-xs font-bold ${
              hasSelection && selectedItem.isBorrowed()
                ? 'bg-[#7e22ce] text-white hover:bg-[#6b21a8] active:bg-[#581c87] cursor-pointer'
                : 'bg-[#e2e8f0] text-[#94a3b8] cursor-not-allowed'
            }`}
          >
            Return
          </button>

          <button
            type="button"
            disabled={!hasSelection}
            onClick={() =>
              selectedItem &&
              setActionDialog({ kind: 'late-fee-input', item: selectedItem })
            }
            className={`rounded-lg px-3.5 py-2 text-xs font-bold ${
              hasSelection
                ? 'bg-[#b91c1c] text-white hover:bg-[#991b1b] active:bg-[#7f1d1d] cursor-pointer'
                : 'bg-[#e2e8f0] text-[#94a3b8] cursor-not-allowed'
            }`}
          >
            Late Fee
          </button>

          <button
            type="button"
            onClick={() => setActionDialog({ kind: 'reset-sample' })}
            className="rounded-lg bg-[#475569] px-3.5 py-2 text-xs font-bold text-white hover:bg-[#334155] active:bg-[#1e293b] cursor-pointer"
          >
            Reset Sample
          </button>
        </div>

        <div className="px-3 py-1.5 text-xs text-[#64748b]">
          &nbsp;&nbsp;{statusText}
        </div>
      </footer>

      {/* Modals */}
      {formMode && (
        <ItemFormModal
          mode={formMode}
          onClose={() => setFormMode(null)}
          onSubmitBook={handleSubmitBook}
          onSubmitMagazine={handleSubmitMagazine}
        />
      )}

      <ActionModals
        dialog={actionDialog}
        onClose={() => setActionDialog(null)}
        onConfirmBorrow={handleConfirmBorrow}
        onConfirmReturn={handleConfirmReturn}
        onConfirmDelete={handleConfirmDelete}
        onCalculateLateFee={handleCalculateLateFee}
        onConfirmReset={handleConfirmReset}
      />
    </div>
  );
}

export default App;

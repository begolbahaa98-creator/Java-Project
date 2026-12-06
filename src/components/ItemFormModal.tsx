import React, { useEffect, useState } from 'react';
import { Book } from '../models/Book';
import { Magazine } from '../models/Magazine';

export type ItemFormMode =
  | { kind: 'add-book' }
  | { kind: 'add-magazine' }
  | { kind: 'edit-book'; item: Book }
  | { kind: 'edit-magazine'; item: Magazine };

interface ItemFormModalProps {
  mode: ItemFormMode;
  onClose: () => void;
  onSubmitBook: (data: {
    isEdit: boolean;
    itemId: string;
    title: string;
    author: string;
    isbn: string;
    genre: string;
    pageCountRaw: string;
  }) => string | null;
  onSubmitMagazine: (data: {
    isEdit: boolean;
    itemId: string;
    title: string;
    author: string;
    issn: string;
    issueNumberRaw: string;
    publicationDate: string;
  }) => string | null;
}

export const ItemFormModal: React.FC<ItemFormModalProps> = ({
  mode,
  onClose,
  onSubmitBook,
  onSubmitMagazine,
}) => {
  const isBook = mode.kind === 'add-book' || mode.kind === 'edit-book';
  const isEdit = mode.kind === 'edit-book' || mode.kind === 'edit-magazine';

  const [itemId, setItemId] = useState(() =>
    isEdit ? mode.item.getItemId() : ''
  );
  const [title, setTitle] = useState(() =>
    isEdit ? mode.item.getTitle() : ''
  );
  const [author, setAuthor] = useState(() =>
    isEdit ? mode.item.getAuthor() : ''
  );

  // Book fields
  const [isbn, setIsbn] = useState(() =>
    mode.kind === 'edit-book' ? mode.item.getIsbn() : ''
  );
  const [genre, setGenre] = useState(() =>
    mode.kind === 'edit-book' ? mode.item.getGenre() : ''
  );
  const [pageCountRaw, setPageCountRaw] = useState(() =>
    mode.kind === 'edit-book' ? String(mode.item.getPageCount()) : ''
  );

  // Magazine fields
  const [issn, setIssn] = useState(() =>
    mode.kind === 'edit-magazine' ? mode.item.getIssn() : ''
  );
  const [issueNumberRaw, setIssueNumberRaw] = useState(() =>
    mode.kind === 'edit-magazine' ? String(mode.item.getIssueNumber()) : ''
  );
  const [publicationDate, setPublicationDate] = useState(() =>
    mode.kind === 'edit-magazine' ? mode.item.getPublicationDate() : ''
  );

  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [onClose]);

  const dialogTitle =
    mode.kind === 'add-book'
      ? 'Add New Book'
      : mode.kind === 'add-magazine'
        ? 'Add New Magazine'
        : mode.kind === 'edit-book'
          ? 'Edit Book Details'
          : 'Edit Magazine Details';

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    let err: string | null = null;
    if (isBook) {
      err = onSubmitBook({
        isEdit,
        itemId,
        title,
        author,
        isbn,
        genre,
        pageCountRaw,
      });
    } else {
      err = onSubmitMagazine({
        isEdit,
        itemId,
        title,
        author,
        issn,
        issueNumberRaw,
        publicationDate,
      });
    }
    if (err) {
      setError(err);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="item-modal-title"
    >
      <div className="w-full max-w-md rounded-lg border border-slate-300 bg-white shadow-xl">
        <div className="border-b border-slate-200 bg-slate-50 px-5 py-3.5 rounded-t-lg">
          <h2 id="item-modal-title" className="text-base font-bold text-slate-900">
            {dialogTitle}
          </h2>
        </div>

        <form onSubmit={handleSubmit} className="p-5 space-y-3">
          {error && (
            <div className="rounded border border-red-300 bg-red-50 px-3 py-2 text-xs font-medium text-red-700">
              {error}
            </div>
          )}

          <div className="grid grid-cols-[140px_1fr] items-center gap-x-3 gap-y-2.5 text-sm">
            <label htmlFor="field-id" className="font-medium text-slate-700">
              {isEdit ? 'Item ID (read-only):' : 'Item ID:'}
            </label>
            <input
              id="field-id"
              type="text"
              value={itemId}
              readOnly={isEdit}
              onChange={(e) => setItemId(e.target.value)}
              autoFocus={!isEdit}
              className={`rounded border border-slate-300 px-2.5 py-1.5 text-sm focus:border-blue-500 focus:outline-none ${
                isEdit ? 'bg-slate-100 text-slate-500 cursor-not-allowed' : 'bg-white text-slate-900'
              }`}
            />

            <label htmlFor="field-title" className="font-medium text-slate-700">
              Title:
            </label>
            <input
              id="field-title"
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              autoFocus={isEdit}
              className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
            />

            <label htmlFor="field-author" className="font-medium text-slate-700">
              {isBook ? 'Author:' : 'Author / Editor:'}
            </label>
            <input
              id="field-author"
              type="text"
              value={author}
              onChange={(e) => setAuthor(e.target.value)}
              className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
            />

            {isBook ? (
              <>
                <label htmlFor="field-isbn" className="font-medium text-slate-700">
                  ISBN:
                </label>
                <input
                  id="field-isbn"
                  type="text"
                  value={isbn}
                  onChange={(e) => setIsbn(e.target.value)}
                  className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />

                <label htmlFor="field-genre" className="font-medium text-slate-700">
                  Genre:
                </label>
                <input
                  id="field-genre"
                  type="text"
                  value={genre}
                  onChange={(e) => setGenre(e.target.value)}
                  className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />

                <label htmlFor="field-pages" className="font-medium text-slate-700">
                  Page Count:
                </label>
                <input
                  id="field-pages"
                  type="text"
                  inputMode="numeric"
                  value={pageCountRaw}
                  onChange={(e) => setPageCountRaw(e.target.value)}
                  className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />
              </>
            ) : (
              <>
                <label htmlFor="field-issn" className="font-medium text-slate-700">
                  ISSN:
                </label>
                <input
                  id="field-issn"
                  type="text"
                  value={issn}
                  onChange={(e) => setIssn(e.target.value)}
                  className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />

                <label htmlFor="field-issue" className="font-medium text-slate-700">
                  Issue Number:
                </label>
                <input
                  id="field-issue"
                  type="text"
                  inputMode="numeric"
                  value={issueNumberRaw}
                  onChange={(e) => setIssueNumberRaw(e.target.value)}
                  className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />

                <label htmlFor="field-pubdate" className="font-medium text-slate-700">
                  Publication Date:
                </label>
                <input
                  id="field-pubdate"
                  type="text"
                  value={publicationDate}
                  onChange={(e) => setPublicationDate(e.target.value)}
                  className="rounded border border-slate-300 bg-white px-2.5 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />
              </>
            )}
          </div>

          <div className="flex justify-end gap-2 pt-3 border-t border-slate-200">
            <button
              type="button"
              onClick={onClose}
              className="rounded-md border border-slate-300 bg-white px-4 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="rounded-md bg-blue-600 px-4 py-1.5 text-xs font-bold text-white hover:bg-blue-700 cursor-pointer"
            >
              OK
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

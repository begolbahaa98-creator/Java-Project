import React, { useEffect, useState } from 'react';
import { LibraryItem } from '../models/LibraryItem';

export type ActionDialogState =
  | { kind: 'borrow'; item: LibraryItem }
  | { kind: 'return'; item: LibraryItem }
  | { kind: 'delete'; item: LibraryItem }
  | { kind: 'late-fee-input'; item: LibraryItem }
  | {
      kind: 'late-fee-result';
      itemTitle: string;
      itemType: string;
      daysLate: number;
      dailyRateFormatted: string;
      totalFeeFormatted: string;
    }
  | { kind: 'reset-sample' }
  | null;

interface ActionModalsProps {
  dialog: ActionDialogState;
  onClose: () => void;
  onConfirmBorrow: (itemId: string, borrowerName: string) => void;
  onConfirmReturn: (itemId: string) => void;
  onConfirmDelete: (itemId: string) => void;
  onCalculateLateFee: (item: LibraryItem, daysLateRaw: string) => string | null;
  onConfirmReset: () => void;
}

export const ActionModals: React.FC<ActionModalsProps> = ({
  dialog,
  onClose,
  onConfirmBorrow,
  onConfirmReturn,
  onConfirmDelete,
  onCalculateLateFee,
  onConfirmReset,
}) => {
  const [inputValue, setInputValue] = useState('');
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setInputValue('');
    setError(null);
  }, [dialog]);

  useEffect(() => {
    if (!dialog) return;
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [dialog, onClose]);

  if (!dialog) {
    return null;
  }

  if (dialog.kind === 'borrow') {
    const handleSubmit = (e: React.FormEvent) => {
      e.preventDefault();
      if (!inputValue.trim()) {
        setError('Borrower name cannot be empty.');
        return;
      }
      onConfirmBorrow(dialog.item.getItemId(), inputValue);
    };

    return (
      <div
        className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
        role="dialog"
        aria-modal="true"
      >
        <div className="w-full max-w-sm rounded-lg border border-slate-300 bg-white shadow-xl">
          <div className="border-b border-slate-200 bg-slate-50 px-5 py-3 rounded-t-lg">
            <h2 className="text-sm font-bold text-slate-900">Borrow Item</h2>
          </div>
          <form onSubmit={handleSubmit} className="p-5 space-y-3">
            <p className="text-sm text-slate-700">
              Enter borrower name for &apos;{dialog.item.getTitle()}&apos;:
            </p>
            {error && (
              <div className="rounded border border-red-300 bg-red-50 px-3 py-2 text-xs font-medium text-red-700">
                {error}
              </div>
            )}
            <input
              type="text"
              autoFocus
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              className="w-full rounded border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
            />
            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={onClose}
                className="rounded-md border border-slate-300 bg-white px-4 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-md bg-amber-600 px-4 py-1.5 text-xs font-bold text-white hover:bg-amber-700 cursor-pointer"
              >
                OK
              </button>
            </div>
          </form>
        </div>
      </div>
    );
  }

  if (dialog.kind === 'late-fee-input') {
    const handleSubmit = (e: React.FormEvent) => {
      e.preventDefault();
      const err = onCalculateLateFee(dialog.item, inputValue);
      if (err) {
        setError(err);
      }
    };

    return (
      <div
        className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
        role="dialog"
        aria-modal="true"
      >
        <div className="w-full max-w-sm rounded-lg border border-slate-300 bg-white shadow-xl">
          <div className="border-b border-slate-200 bg-slate-50 px-5 py-3 rounded-t-lg">
            <h2 className="text-sm font-bold text-slate-900">Calculate Late Fee</h2>
          </div>
          <form onSubmit={handleSubmit} className="p-5 space-y-3">
            <p className="text-sm text-slate-700">
              Enter days late for &apos;{dialog.item.getTitle()}&apos;:
            </p>
            {error && (
              <div className="rounded border border-red-300 bg-red-50 px-3 py-2 text-xs font-medium text-red-700">
                {error}
              </div>
            )}
            <input
              type="text"
              inputMode="numeric"
              autoFocus
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              className="w-full rounded border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
            />
            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={onClose}
                className="rounded-md border border-slate-300 bg-white px-4 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-md bg-red-700 px-4 py-1.5 text-xs font-bold text-white hover:bg-red-800 cursor-pointer"
              >
                Calculate
              </button>
            </div>
          </form>
        </div>
      </div>
    );
  }

  if (dialog.kind === 'late-fee-result') {
    return (
      <div
        className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
        role="dialog"
        aria-modal="true"
      >
        <div className="w-full max-w-sm rounded-lg border border-slate-300 bg-white shadow-xl">
          <div className="border-b border-slate-200 bg-slate-50 px-5 py-3 rounded-t-lg">
            <h2 className="text-sm font-bold text-slate-900">Late Fee Calculation</h2>
          </div>
          <div className="p-5 space-y-3">
            <div className="rounded border border-slate-200 bg-slate-50 p-3 font-mono text-xs leading-relaxed text-slate-800 whitespace-pre-wrap">
              {[
                `Item: ${dialog.itemTitle} (${dialog.itemType})`,
                `Days Late: ${dialog.daysLate}`,
                `Daily Rate: ${dialog.dailyRateFormatted}/day`,
                ``,
                `Total Late Fee: ${dialog.totalFeeFormatted}`,
              ].join('\n')}
            </div>
            <div className="flex justify-end">
              <button
                type="button"
                autoFocus
                onClick={onClose}
                className="rounded-md bg-slate-700 px-4 py-1.5 text-xs font-bold text-white hover:bg-slate-800 cursor-pointer"
              >
                OK
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (dialog.kind === 'return') {
    return (
      <div
        className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
        role="dialog"
        aria-modal="true"
      >
        <div className="w-full max-w-sm rounded-lg border border-slate-300 bg-white shadow-xl">
          <div className="border-b border-slate-200 bg-slate-50 px-5 py-3 rounded-t-lg">
            <h2 className="text-sm font-bold text-slate-900">Confirm Return</h2>
          </div>
          <div className="p-5 space-y-4">
            <p className="text-sm text-slate-700">
              Return &apos;{dialog.item.getTitle()}&apos; borrowed by{' '}
              {dialog.item.getBorrowedBy()}?
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={onClose}
                className="rounded-md border border-slate-300 bg-white px-4 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 cursor-pointer"
              >
                No
              </button>
              <button
                type="button"
                autoFocus
                onClick={() => onConfirmReturn(dialog.item.getItemId())}
                className="rounded-md bg-purple-700 px-4 py-1.5 text-xs font-bold text-white hover:bg-purple-800 cursor-pointer"
              >
                Yes
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (dialog.kind === 'delete') {
    return (
      <div
        className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
        role="dialog"
        aria-modal="true"
      >
        <div className="w-full max-w-sm rounded-lg border border-slate-300 bg-white shadow-xl">
          <div className="border-b border-slate-200 bg-slate-50 px-5 py-3 rounded-t-lg">
            <h2 className="text-sm font-bold text-slate-900">Confirm Delete</h2>
          </div>
          <div className="p-5 space-y-4">
            <p className="text-sm text-slate-700">
              Are you sure you want to delete &apos;{dialog.item.getTitle()}&apos; (
              {dialog.item.getItemId()})?
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={onClose}
                className="rounded-md border border-slate-300 bg-white px-4 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 cursor-pointer"
              >
                No
              </button>
              <button
                type="button"
                autoFocus
                onClick={() => onConfirmDelete(dialog.item.getItemId())}
                className="rounded-md bg-red-600 px-4 py-1.5 text-xs font-bold text-white hover:bg-red-700 cursor-pointer"
              >
                Yes
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  // reset-sample
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4"
      role="dialog"
      aria-modal="true"
    >
      <div className="w-full max-w-sm rounded-lg border border-slate-300 bg-white shadow-xl">
        <div className="border-b border-slate-200 bg-slate-50 px-5 py-3 rounded-t-lg">
          <h2 className="text-sm font-bold text-slate-900">Reset Sample Data</h2>
        </div>
        <div className="p-5 space-y-4">
          <p className="text-sm text-slate-700">
            Reset catalog to default sample items? Current changes will be overwritten.
          </p>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={onClose}
              className="rounded-md border border-slate-300 bg-white px-4 py-1.5 text-xs font-bold text-slate-700 hover:bg-slate-100 cursor-pointer"
            >
              No
            </button>
            <button
              type="button"
              autoFocus
              onClick={onConfirmReset}
              className="rounded-md bg-slate-600 px-4 py-1.5 text-xs font-bold text-white hover:bg-slate-700 cursor-pointer"
            >
              Yes
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

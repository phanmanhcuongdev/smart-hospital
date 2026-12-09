import { ReactNode, useEffect, useRef, useState } from 'react';
import { Loader2, Search, X } from 'lucide-react';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Component tìm kiếm có gợi ý phía server (debounce, phân biệt trùng tên, không tải cả bảng về client)
 */

interface SearchableAutocompleteProps<T> {
  value: T | null;
  onChange: (item: T | null) => void;
  onSearch: (keyword: string) => Promise<T[]>;
  getKey: (item: T) => string;
  getLabel: (item: T) => string;
  renderOption: (item: T) => ReactNode;
  placeholder?: string;
  disabled?: boolean;
  label?: string;
  required?: boolean;
  error?: string;
  minChars?: number;
  maxResults?: number;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Component tìm kiếm có gợi ý phía server theo từ khóa và phân trang giới hạn
 */
export function SearchableAutocomplete<T>({
  value,
  onChange,
  onSearch,
  getKey,
  getLabel,
  renderOption,
  placeholder = 'Nhập mã hoặc tên (có dấu / không dấu)...',
  disabled = false,
  label,
  required = false,
  error,
  minChars = 0,
  maxResults = 10,
}: SearchableAutocompleteProps<T>) {
  const [query, setQuery] = useState('');
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [items, setItems] = useState<T[]>([]);
  const [searchError, setSearchError] = useState('');
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleOutside = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  useEffect(() => {
    if (!open) return;
    const trimmed = query.trim();
    if (minChars > 0 && trimmed.length < minChars) {
      setItems([]);
      setLoading(false);
      setSearchError('');
      return;
    }
    let active = true;
    const timer = window.setTimeout(async () => {
      setLoading(true);
      setSearchError('');
      try {
        const res = await onSearch(trimmed);
        if (active) setItems(res.slice(0, maxResults));
      } catch (err) {
        if (active) {
          setItems([]);
          setSearchError(err instanceof Error ? err.message : 'Lỗi tìm kiếm dữ liệu');
        }
      } finally {
        if (active) setLoading(false);
      }
    }, 250);
    return () => {
      active = false;
      window.clearTimeout(timer);
    };
  }, [query, open, onSearch, minChars, maxResults]);

  const handleSelect = (item: T) => {
    onChange(item);
    setQuery('');
    setOpen(false);
  };

  return (
    <div className="form-group" ref={containerRef}>
      {label && (
        <label className="form-label">
          {label} {required && <span className="required">*</span>}
        </label>
      )}
      <div className="autocomplete-wrap">
        {value ? (
          <div className="autocomplete-selected">
            <span>{getLabel(value)}</span>
            {!disabled && (
              <button
                type="button"
                className="icon-btn"
                onClick={() => {
                  onChange(null);
                  setOpen(true);
                }}
                aria-label="Xóa lựa chọn"
              >
                <X size={15} />
              </button>
            )}
          </div>
        ) : (
          <div className="input-icon-wrap">
            <Search size={16} className="input-icon" />
            <input
              type="text"
              className="form-control input-with-icon"
              value={query}
              disabled={disabled}
              placeholder={placeholder}
              onFocus={() => setOpen(true)}
              onChange={(e) => {
                setQuery(e.target.value);
                if (!open) setOpen(true);
              }}
            />
          </div>
        )}

        {open && !value && (
          <div className="autocomplete-dropdown">
            {loading && (
              <div className="autocomplete-status">
                <Loader2 size={15} className="spin" />
                <span>Đang tìm kiếm...</span>
              </div>
            )}
            {!loading && searchError && <div className="autocomplete-status text-danger">{searchError}</div>}
            {!loading && !searchError && minChars > 0 && query.trim().length < minChars && (
              <div className="autocomplete-status">Nhập tối thiểu {minChars} ký tự để tìm kiếm...</div>
            )}
            {!loading && !searchError && (minChars === 0 || query.trim().length >= minChars) && items.length === 0 && (
              <div className="autocomplete-status">Không tìm thấy kết quả phù hợp.</div>
            )}
            {!loading &&
              items.map((item) => (
                <button
                  key={getKey(item)}
                  type="button"
                  className="autocomplete-option"
                  onClick={() => handleSelect(item)}
                >
                  {renderOption(item)}
                </button>
              ))}
          </div>
        )}
      </div>
      {error && <span className="field-error">{error}</span>}
    </div>
  );
}

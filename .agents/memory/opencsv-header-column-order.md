---
name: OpenCSV HeaderColumnNameMappingStrategy column order
description: Why a custom column-order comparator on HeaderColumnNameMappingStrategy can silently no-op
---

When writing CSV via OpenCSV's `HeaderColumnNameMappingStrategy` with `@CsvBindByName(column = "...")`, the strategy stores field keys internally uppercased (case-insensitive matching), regardless of the exact case given in the `column` attribute. The generated header is also emitted uppercased.

If you call `setColumnOrderOnWrite(Comparator<String>)` to control column order, the comparator receives these uppercased internal keys. A comparator built from a list of mixed-case/camelCase names (e.g. `"filmName"`) will fail to match any key (`indexOf` returns -1 for all), making the comparator a no-op — OpenCSV falls back to its default (alphabetical) order with no error or warning.

**Why:** Discovered while building CSV report generation — the ordering fix appeared to have no effect on the first attempt because the comparator's reference list used the same casing as the DTO annotations instead of uppercase.

**How to apply:** When defining a custom column order for OpenCSV header-based CSV writing, build the ordering list using uppercase column names (matching internal storage), not the case used in the `@CsvBindByName` annotations.

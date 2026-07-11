import { getDepartmentCatalog } from '../api/auth';

const EMPTY_CATALOG = {
  departments: [],
  byCode: new Map(),
  byLookupKey: new Map(),
};

let catalogPromise = null;

export async function loadDepartmentCatalog() {
  if (!catalogPromise) {
    catalogPromise = (async () => {
      try {
        const response = await getDepartmentCatalog();
        const normalized = normalizeCatalogRows(response?.data);
        if (normalized.departments.length) {
          return normalized;
        }
      } catch (error) {
        // Fall back to static file when backend endpoint is unavailable.
      }

      const staticResponse = await fetch(`${import.meta.env.BASE_URL}departments.json`);
      if (!staticResponse.ok) {
        throw new Error('Failed to load departments catalog');
      }

      const staticRows = await staticResponse.json();
      return normalizeCatalogRows(staticRows);
    })();
  }

  return catalogPromise;
}

export function getDepartmentOptions(catalog, emptyLabel = 'Select department') {
  const source = catalog?.departments || [];
  return [
    { value: '', label: emptyLabel },
    ...source.map((department) => ({
      value: department.code,
      label: `${department.code} - ${department.name}`,
    })),
  ];
}

export function normalizeDepartmentCode(value, catalog) {
  const matched = findDepartment(value, catalog);
  return matched ? matched.code : '';
}

export function departmentNameFor(value, catalog) {
  const matched = findDepartment(value, catalog);
  if (matched) {
    return matched.name;
  }
  const trimmed = String(value ?? '').trim();
  return trimmed || 'N/A';
}

export function formatDepartmentCsv(value, catalog, emptyLabel = 'All Departments') {
  if (!value) {
    return emptyLabel;
  }

  const entries = Array.isArray(value)
    ? value
    : String(value)
        .split(',')
        .map((entry) => entry.trim())
        .filter(Boolean);

  if (!entries.length) {
    return emptyLabel;
  }

  const uniqueNames = [...new Set(entries.map((entry) => departmentNameFor(entry, catalog)))];
  return uniqueNames.join(', ');
}

function findDepartment(value, catalog) {
  if (value === null || value === undefined) {
    return null;
  }

  const lookupKey = normalizeLookupKey(String(value));
  if (!lookupKey) {
    return null;
  }

  const byLookupKey = catalog?.byLookupKey || EMPTY_CATALOG.byLookupKey;
  return byLookupKey.get(lookupKey) || null;
}

function normalizeCatalogRows(rows) {
  const inputRows = Array.isArray(rows) ? rows : [];

  const departments = inputRows
    .filter((row) => row && row.active !== false)
    .map((row) => {
      const code = String(row.code ?? '').trim().toUpperCase();
      if (!code) return null;

      const name = String(row.name ?? row.shortName ?? code).trim();
      const shortName = String(row.shortName ?? code).trim();
      const id = String(row.id ?? '').trim();
      const searchAliases = Array.isArray(row.searchAliases)
        ? row.searchAliases
            .map((alias) => String(alias ?? '').trim())
            .filter(Boolean)
        : [];

      const displayOrderRaw = Number(row.displayOrder);
      const displayOrder = Number.isFinite(displayOrderRaw)
        ? displayOrderRaw
        : Number.MAX_SAFE_INTEGER;

      return {
        code,
        name,
        shortName,
        id,
        displayOrder,
        searchAliases,
      };
    })
    .filter(Boolean)
    .sort((left, right) => {
      if (left.displayOrder !== right.displayOrder) {
        return left.displayOrder - right.displayOrder;
      }
      return left.name.localeCompare(right.name);
    });

  const byCode = new Map();
  const byLookupKey = new Map();

  departments.forEach((department) => {
    byCode.set(department.code, department);

    indexLookup(byLookupKey, department.code, department);
    indexLookup(byLookupKey, department.name, department);
    indexLookup(byLookupKey, department.shortName, department);
    indexLookup(byLookupKey, department.id, department);
    department.searchAliases.forEach((alias) => indexLookup(byLookupKey, alias, department));
  });

  return {
    departments,
    byCode,
    byLookupKey,
  };
}

function indexLookup(map, rawValue, department) {
  const key = normalizeLookupKey(rawValue);
  if (!key || map.has(key)) return;
  map.set(key, department);
}

function normalizeLookupKey(rawValue) {
  const value = String(rawValue ?? '').trim().toUpperCase();
  if (!value) return '';

  let normalized = '';
  for (const character of value) {
    if ((character >= 'A' && character <= 'Z') || (character >= '0' && character <= '9')) {
      normalized += character;
    }
  }
  return normalized;
}

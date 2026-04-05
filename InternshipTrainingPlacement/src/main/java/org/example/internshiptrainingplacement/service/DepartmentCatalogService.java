package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.example.internshiptrainingplacement.dto.DepartmentCatalogResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class DepartmentCatalogService {

    private final ObjectMapper objectMapper;

    private volatile List<DepartmentRecord> activeDepartments = List.of();
    private volatile Map<String, DepartmentRecord> byCode = Map.of();
    private volatile Map<String, String> lookupToCode = Map.of();

    public DepartmentCatalogService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        loadCatalog();
    }

    public List<DepartmentCatalogResponse> getActiveDepartments() {
        return activeDepartments.stream()
                .map(record -> new DepartmentCatalogResponse(
                        record.code,
                        record.name,
                        record.shortName,
                        record.displayOrder,
                        record.searchAliases))
                .toList();
    }

    public Optional<String> normalizeToCode(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        String resolvedCode = lookupToCode.get(normalizeKey(value));
        if (resolvedCode == null) {
            return Optional.empty();
        }
        return Optional.of(resolvedCode);
    }

    public String normalizeToCodeOrSameUppercase(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return normalizeToCode(value)
                .orElseGet(() -> value.trim().toUpperCase(Locale.ROOT));
    }

    public String normalizeDepartmentsCsvToCodes(String csv) {
        if (csv == null || csv.isBlank()) {
            return null;
        }

        LinkedHashSet<String> normalizedCodes = splitCsv(csv).stream()
                .map(this::normalizeToCode)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        if (normalizedCodes.isEmpty()) {
            return null;
        }

        return String.join(", ", normalizedCodes);
    }

    public Set<String> normalizedCodeSetFromCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return Set.of();
        }

        return splitCsv(csv).stream()
                .map(this::normalizeToCodeOrSameUppercase)
                .filter(value -> !value.isBlank())
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
    }

    public Set<String> mentorDepartmentSearchValues(String value) {
        String canonicalCode = normalizeToCode(value).orElse(null);
        if (canonicalCode == null) {
            if (value == null || value.isBlank()) {
                return Set.of();
            }
            return Set.of(value.trim().toUpperCase(Locale.ROOT));
        }

        DepartmentRecord record = byCode.get(canonicalCode);
        if (record == null) {
            return Set.of(canonicalCode);
        }

        LinkedHashSet<String> variants = new LinkedHashSet<>();
        variants.add(canonicalCode);
        addNormalizedValue(variants, record.name);
        addNormalizedValue(variants, record.shortName);
        addNormalizedValue(variants, record.id);
        record.searchAliases.forEach(alias -> addNormalizedValue(variants, alias));

        return variants;
    }

    public String displayNameFor(String value) {
        return normalizeToCode(value)
                .map(byCode::get)
                .filter(Objects::nonNull)
                .map(record -> record.name)
                .orElseGet(() -> value == null ? null : value.trim());
    }

    public String displayCodeFor(String value) {
        return normalizeToCode(value)
                .orElseGet(() -> value == null ? null : value.trim().toUpperCase(Locale.ROOT));
    }

    private void loadCatalog() {
        try (InputStream inputStream = new ClassPathResource("departments.json").getInputStream()) {
            List<DepartmentFileRow> rows = objectMapper.readValue(inputStream, new TypeReference<>() {
            });
            initializeCatalog(rows);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load departments.json from classpath", exception);
        }
    }

    private void initializeCatalog(List<DepartmentFileRow> rows) {
        if (rows == null) {
            activeDepartments = List.of();
            byCode = Map.of();
            lookupToCode = Map.of();
            return;
        }

        List<DepartmentRecord> normalizedRows = rows.stream()
                .filter(Objects::nonNull)
                .filter(row -> row.active == null || row.active)
                .map(this::toDepartmentRecord)
                .filter(record -> record.code != null && !record.code.isBlank())
            .sorted(Comparator.comparingInt((DepartmentRecord record) ->
                    record.displayOrder != null ? record.displayOrder : Integer.MAX_VALUE)
                .thenComparing(record -> record.name != null ? record.name : record.code))
                .toList();

        LinkedHashMap<String, DepartmentRecord> codeMap = new LinkedHashMap<>();
        LinkedHashMap<String, String> lookupMap = new LinkedHashMap<>();

        for (DepartmentRecord record : normalizedRows) {
            codeMap.put(record.code, record);
            indexLookup(lookupMap, record.code, record.code);
            indexLookup(lookupMap, record.name, record.code);
            indexLookup(lookupMap, record.shortName, record.code);
            indexLookup(lookupMap, record.id, record.code);
            for (String alias : record.searchAliases) {
                indexLookup(lookupMap, alias, record.code);
            }
        }

        this.activeDepartments = Collections.unmodifiableList(new ArrayList<>(normalizedRows));
        this.byCode = Collections.unmodifiableMap(codeMap);
        this.lookupToCode = Collections.unmodifiableMap(lookupMap);
    }

    private DepartmentRecord toDepartmentRecord(DepartmentFileRow row) {
        String code = safeUpper(row.code);
        String name = safeTrim(row.name);
        String shortName = safeTrim(row.shortName);
        String id = safeTrim(row.id);
        List<String> aliases = row.searchAliases == null
                ? List.of()
                : row.searchAliases.stream()
                        .map(this::safeTrim)
                        .filter(value -> value != null && !value.isBlank())
                        .toList();
        return new DepartmentRecord(code, name, shortName, id, row.displayOrder, aliases);
    }

    private void indexLookup(Map<String, String> map, String value, String code) {
        if (value == null || value.isBlank()) {
            return;
        }
        map.putIfAbsent(normalizeKey(value), code);
    }

    private String normalizeKey(String value) {
        StringBuilder builder = new StringBuilder();
        for (char character : value.trim().toUpperCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(character)) {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return List.of(csv.split(","));
    }

    private String safeTrim(String value) {
        if (value == null) {
            return null;
        }
        return value.trim();
    }

    private String safeUpper(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private void addNormalizedValue(Set<String> target, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        target.add(value.trim().toUpperCase(Locale.ROOT));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class DepartmentFileRow {
        public String id;
        public String code;
        public String name;
        public String shortName;
        public Integer displayOrder;
        public Boolean active;
        public List<String> searchAliases;
    }

    private record DepartmentRecord(
            String code,
            String name,
            String shortName,
            String id,
            Integer displayOrder,
            List<String> searchAliases
    ) {
    }
}

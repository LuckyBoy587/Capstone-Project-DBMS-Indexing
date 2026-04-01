package org.example.internshiptrainingplacement.dto;

import java.util.List;

public record DepartmentCatalogResponse(
        String code,
        String name,
        String shortName,
        Integer displayOrder,
        List<String> searchAliases
) {
}

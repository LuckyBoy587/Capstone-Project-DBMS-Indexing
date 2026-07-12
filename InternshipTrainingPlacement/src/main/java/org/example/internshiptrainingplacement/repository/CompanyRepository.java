package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.Company;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CompanyRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public CompanyRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<Company> findAll() {
        List<Company> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("companies").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Company c = doc.toObject(Company.class);
                c.setCompanyId(Long.valueOf(doc.getId()));
                list.add(c);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<Company> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("companies").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                Company c = doc.toObject(Company.class);
                c.setCompanyId(Long.valueOf(doc.getId()));
                return Optional.of(c);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<Company> findByRecruiterEmailIgnoreCase(String recruiterEmail) {
        if (recruiterEmail == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("companies").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String email = doc.getString("recruiterEmail");
                if (email != null && email.equalsIgnoreCase(recruiterEmail)) {
                    Company c = doc.toObject(Company.class);
                    c.setCompanyId(Long.valueOf(doc.getId()));
                    return Optional.of(c);
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public boolean existsByRecruiterEmailIgnoreCase(String recruiterEmail) {
        return findByRecruiterEmailIgnoreCase(recruiterEmail).isPresent();
    }

    public Optional<Company> findByCompanyNameIgnoreCase(String name) {
        if (name == null || name.trim().isEmpty()) return Optional.empty();
        for (Company company : findAll()) {
            if (company.getCompanyName() != null && company.getCompanyName().equalsIgnoreCase(name.trim())) {
                return Optional.of(company);
            }
        }
        return Optional.empty();
    }


    public long count() {
        try {
            return db.collection("companies").count().get().get().getCount();
        } catch (Exception e) {
            return 0;
        }
    }

    public Company save(Company company) {
        if (company == null) return null;
        if (company.getCompanyId() == null) {
            if (company.getCompanyName() != null) {
                try {
                    QuerySnapshot snap = db.collection("companies")
                            .whereEqualTo("companyName", company.getCompanyName())
                            .get().get();
                    if (!snap.isEmpty()) {
                        throw new IllegalArgumentException("Company name already exists!");
                    }
                } catch (Exception ignored) {}
            }
            company.setCompanyId(idGenerator.getNextId("companies"));
        }
        db.collection("companies").document(String.valueOf(company.getCompanyId())).set(company);
        return company;
    }

    public void delete(Company company) {
        if (company != null && company.getCompanyId() != null) {
            deleteById(company.getCompanyId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        db.collection("companies").document(String.valueOf(id)).delete();
    }
}

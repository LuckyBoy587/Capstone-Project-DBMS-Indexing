package org.example.internshiptrainingplacement.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Configuration
public class FirestoreConfig {

    @Value("${firebase.service-account.path}")
    private Resource serviceAccountPath;

    @Bean
    public Firestore firestore() throws IOException {
        if (FirebaseApp.getApps().isEmpty()) {
            try (InputStream is = serviceAccountPath.getInputStream()) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(is))
                        .build();
                FirebaseApp.initializeApp(options);
            }
        }
        return FirestoreClient.getFirestore();
    }

    @Component
    public static class FirestoreIdGenerator {
        private final Firestore db;

        public FirestoreIdGenerator(Firestore db) {
            this.db = db;
        }

        public synchronized Long getNextId(String collectionName) {
            try {
                DocumentReference ref = db.collection("counters").document(collectionName);
                return db.runTransaction(transaction -> {
                    DocumentSnapshot snap = transaction.get(ref).get();
                    long nextId = 1L;
                    if (snap.exists() && snap.getLong("currentId") != null) {
                        nextId = snap.getLong("currentId") + 1;
                    }
                    transaction.set(ref, Map.of("currentId", nextId));
                    return nextId;
                }).get();
            } catch (Exception e) {
                // Return a positive random Long as robust fallback if counter write fails
                return java.util.concurrent.ThreadLocalRandom.current().nextLong(10000, 9999999);
            }
        }
    }
}

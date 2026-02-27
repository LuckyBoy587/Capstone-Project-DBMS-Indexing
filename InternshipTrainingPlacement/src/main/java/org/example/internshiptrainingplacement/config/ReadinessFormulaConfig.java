package org.example.internshiptrainingplacement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "readiness")
public class ReadinessFormulaConfig {

    private final Weight weight = new Weight();
    private final Formula formula = new Formula();

    public Weight getWeight() {
        return weight;
    }

    public Formula getFormula() {
        return formula;
    }

    public static class Weight {
        private double dsa = 0.40;
        private double consistency = 0.25;
        private double academic = 0.20;
        private double skill = 0.15;

        public double getDsa() {
            return dsa;
        }

        public void setDsa(double dsa) {
            this.dsa = dsa;
        }

        public double getConsistency() {
            return consistency;
        }

        public void setConsistency(double consistency) {
            this.consistency = consistency;
        }

        public double getAcademic() {
            return academic;
        }

        public void setAcademic(double academic) {
            this.academic = academic;
        }

        public double getSkill() {
            return skill;
        }

        public void setSkill(double skill) {
            this.skill = skill;
        }
    }

    public static class Formula {
        private String version = "v1.2";

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }
    }
}

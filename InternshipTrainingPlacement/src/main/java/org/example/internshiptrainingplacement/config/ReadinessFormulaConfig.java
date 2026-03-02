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
        private double pss = 40.0;
        private double dbs = 15.0;
        private double css = 25.0;
        private double ses = 10.0;
        private double vs = 10.0;

        public double getPss() {
            return pss;
        }

        public void setPss(double pss) {
            this.pss = pss;
        }

        public double getDbs() {
            return dbs;
        }

        public void setDbs(double dbs) {
            this.dbs = dbs;
        }

        public double getCss() {
            return css;
        }

        public void setCss(double css) {
            this.css = css;
        }

        public double getSes() {
            return ses;
        }

        public void setSes(double ses) {
            this.ses = ses;
        }

        public double getVs() {
            return vs;
        }

        public void setVs(double vs) {
            this.vs = vs;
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

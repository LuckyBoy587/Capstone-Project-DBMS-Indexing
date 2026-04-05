package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.internshiptrainingplacement.config.ReadinessFormulaConfig;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ReadinessServiceSkillScoreTest {

    private ReadinessService service;

    @BeforeEach
    void setUp() {
        // computeSkillScore uses no injected dependencies; pass nulls for all to keep the test lightweight
        ReadinessFormulaConfig config = new ReadinessFormulaConfig();
        service = new ReadinessService(null, null, null, null, null, null, config, null);
    }

    // --- helpers ---

    private StudentSkill skill(String name, String category, int proficiency, boolean verified,
                               String source, int daysOld) {
        StudentSkill s = new StudentSkill();
        s.setSkillName(name);
        s.setCategory(category);
        s.setProficiencyLevel(proficiency);
        s.setIsVerified(verified);
        s.setSource(source);
        s.setUpdatedAt(daysOld >= 0 ? LocalDateTime.now().minusDays(daysOld) : null);
        return s;
    }

    // --- tests ---

    @Test
    void emptySkillList_returnsZero() {
        ReadinessService.SkillScoreResult result = service.computeSkillScore(List.of());
        assertThat(result.score()).isEqualTo(0.0);
        assertThat(result.totalSkills()).isEqualTo(0);
    }

    @Test
    void nullSkillList_returnsZero() {
        ReadinessService.SkillScoreResult result = service.computeSkillScore(null);
        assertThat(result.score()).isEqualTo(0.0);
    }

    @Test
    void singleSkill_verifiedCertificateRecentExpert_producesPositiveScore() {
        List<StudentSkill> skills = List.of(skill("Java", "Backend", 3, true, "certificate", 10));
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        // coverage=1/12, breadth=1/6, verif=1.0 → score > 0
        assertThat(result.score()).isGreaterThan(0.0);
        assertThat(result.verifiedSkillCount()).isEqualTo(1);
        assertThat(result.uniqueCategories()).isEqualTo(1);
    }

    @Test
    void allVerifiedRecentExpert_sixCategories_twelveSkills_scoresNearMax() {
        List<StudentSkill> skills = new ArrayList<>();
        String[] cats = {"Backend", "Frontend", "Databases", "DevOps", "ML", "Security"};
        for (int i = 0; i < 12; i++) {
            skills.add(skill("Skill" + i, cats[i % 6], 3, true, "certificate", 30));
        }
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        // coverage=1.0, avgQ=1.0, breadth=1.0, verif=1.0 → 10+3+2=15
        assertThat(result.score()).isCloseTo(15.0, within(0.01));
    }

    @Test
    void moreThanTwelveSkills_onlyTopTwelveCountForAvgQuality() {
        List<StudentSkill> skills = new ArrayList<>();
        // 12 high-quality skills
        for (int i = 0; i < 12; i++) {
            skills.add(skill("Good" + i, "Backend", 3, true, "certificate", 10));
        }
        // 3 low-quality skills (should not hurt the avg because they're excluded)
        for (int i = 0; i < 3; i++) {
            skills.add(skill("Weak" + i, "Backend", 1, false, "self_reported", 400));
        }
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        assertThat(result.totalSkills()).isEqualTo(15);
        // avgTop12Quality should still be high since weak skills are excluded
        assertThat(result.avgTop12Quality()).isGreaterThan(0.9);
    }

    @Test
    void allSelfReportedUnverified_stale_lowProficiency_producesLowScore() {
        List<StudentSkill> skills = List.of(
                skill("A", "Backend", 1, false, "self_reported", 400),
                skill("B", "Backend", 1, false, "self_reported", 400)
        );
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        // p=0.40, v=0.80, s=0.90, r=0.60 → q=0.1728
        // coverage=2/12, breadth=1/6, verif=0
        // score = 10*(2/12)*0.1728 + 3*(1/6) + 2*0 ≈ 0.288 + 0.5 = 0.788
        assertThat(result.score()).isLessThan(2.0);
        assertThat(result.verifiedSkillCount()).isEqualTo(0);
    }

    @Test
    void mixedCategories_breadthCappedAtSix() {
        List<StudentSkill> skills = new ArrayList<>();
        String[] cats = {"A", "B", "C", "D", "E", "F", "G", "H"};
        for (String cat : cats) {
            skills.add(skill("Skill-" + cat, cat, 2, false, "project", 50));
        }
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        // 8 unique categories but breadth is capped at min(8,6)/6 = 1.0
        assertThat(result.breadth()).isCloseTo(1.0, within(0.001));
        assertThat(result.uniqueCategories()).isEqualTo(8);
    }

    @Test
    void nullUpdatedAt_treatedAsStale() {
        List<StudentSkill> skills = List.of(skill("Java", "Backend", 3, true, "certificate", -1));
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        // r=0.60 for null updatedAt
        // q = 1.0 * 1.0 * 1.0 * 0.60 = 0.60
        assertThat(result.avgTop12Quality()).isCloseTo(0.60, within(0.001));
    }

    @Test
    void recencyWeights_appliedCorrectly() {
        // fresh (≤90 days): r=1.00
        StudentSkill fresh = skill("X", "Backend", 3, true, "certificate", 30);
        // mid (91-180 days): r=0.90
        StudentSkill mid = skill("Y", "Backend", 3, true, "certificate", 150);
        // aging (181-365): r=0.75
        StudentSkill aging = skill("Z", "Backend", 3, true, "certificate", 300);
        // stale (366+): r=0.60
        StudentSkill stale = skill("W", "Backend", 3, true, "certificate", 400);

        double freshQ  = service.computeSkillScore(List.of(fresh)).avgTop12Quality();
        double midQ    = service.computeSkillScore(List.of(mid)).avgTop12Quality();
        double agingQ  = service.computeSkillScore(List.of(aging)).avgTop12Quality();
        double staleQ  = service.computeSkillScore(List.of(stale)).avgTop12Quality();

        assertThat(freshQ).isGreaterThan(midQ);
        assertThat(midQ).isGreaterThan(agingQ);
        assertThat(agingQ).isGreaterThan(staleQ);
        assertThat(staleQ).isCloseTo(0.60, within(0.001)); // p=1, v=1, s=1, r=0.60
    }

    @Test
    void scoreNeverExceedsFifteen() {
        // Construct the maximum possible scenario
        List<StudentSkill> skills = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            skills.add(skill("Skill" + i, "Cat" + (i % 6), 3, true, "certificate", 1));
        }
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        assertThat(result.score()).isLessThanOrEqualTo(15.0);
    }

    @Test
    void sampleStudentWithManyRecentUnverifiedSelfReported_scoreInExpectedRange() {
        // Approximates the sample reference case from the task spec: ~8.7–8.9
        List<StudentSkill> skills = new ArrayList<>();
        String[] cats = {"Programming Languages", "Databases", "Frontend Development",
                "Backend Development", "DevOps", "Security"};
        for (int i = 0; i < 18; i++) {
            skills.add(skill("Skill" + i, cats[i % 6], 2 + (i % 2), false, "self_reported", 30 + i * 5));
        }
        ReadinessService.SkillScoreResult result = service.computeSkillScore(skills);
        assertThat(result.score()).isGreaterThan(5.0);
        assertThat(result.score()).isLessThanOrEqualTo(15.0);
    }
}

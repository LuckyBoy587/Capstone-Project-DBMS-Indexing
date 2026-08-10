import api from './axios';

// ─── Profile ───────────────────────────────────────────
export const getProfile = () => api.get('/student/profile');
export const updateSection = (section) => api.put('/student/profile/section', { section });

// ─── Progress ──────────────────────────────────────────
export const getProgress = (page = 0, size = 30) =>
  api.get('/student/progress', { params: { page, size, sort: 'progressDate,desc' } });

export const syncProgress = () => api.post('/student/progress/sync');

// ─── LeetCode ──────────────────────────────────────────
export const getLeetCodeStatus = () => api.get('/student/leetcode/status');

export const linkLeetCode = (username) => api.post('/student/leetcode', { username });

// ─── Readiness ─────────────────────────────────────────
export const computeReadiness = () => api.post('/student/readiness/compute');
export const getLatestReadiness = () => api.get('/student/readiness/latest');
export const getReadinessBreakdown = () => api.get('/student/readiness/breakdown');
export const getReadinessHistory = (from, to) =>
  api.get('/student/readiness/history', { params: { from, to } });

// ─── Academics ─────────────────────────────────────────
export const getMyAcademics = () => api.get('/student/academics');
export const getMyAcademicCgpa = () => api.get('/student/academics/cgpa');

export const getMyAcademicSemester = (semesterNo, academicYear) =>
  api.get(`/student/academics/${semesterNo}`, {
    params: { academicYear: academicYear || undefined },
  });

// ─── Applications ──────────────────────────────────────
export const getApplications = (page = 0, size = 10) =>
  api.get('/student/applications', { params: { page, size } });

export const createApplication = (driveId) =>
  api.post('/student/applications', { driveId });

export const getApplication = (id) => api.get(`/student/applications/${id}`);

export const getApplicationRoundProgress = (applicationId) =>
  api.get(`/student/applications/${applicationId}/round-progress`);

export const getEligibleDrives = () => api.get('/student/eligible-drives');

// ─── Skills ────────────────────────────────────────────
export const getSkills = () => api.get('/student/skills');

export const createSkill = (skillName, category, proficiencyLevel) =>
  api.post('/student/skills', { skillName, category, proficiencyLevel });

export const updateSkill = (id, proficiencyLevel) =>
  api.put(`/student/skills/${id}`, { proficiencyLevel });

export const deleteSkill = (id) => api.delete(`/student/skills/${id}`);

export const extractSkillsFromResume = () => api.post('/student/skills/from-resume');

// ─── Recommendations ──────────────────────────────────
export const getJobRecommendations = (limit = 10) =>
  api.get('/recommendations/jobs', { params: { limit } });

// ─── Resume ───────────────────────────────────────────
export const uploadResume = (resumeDriveUrl) => {
  return api
    .post('/v1/students/me/resume', { resumeDriveUrl })
    .catch((error) => {
      console.log(
        'Resume upload error:',
        error.response?.data,
        error.response?.status,
        error.message
      );
      throw error;
    });
};

export const downloadResume = () =>
  api
    .get('/v1/students/me/resume')
    .then((res) => res.data);

import api from './axios';

// Placement Cell
export const createOpportunity = (payload) => api.post('/v1/placement-cell/opportunities', payload);
export const listOpportunities = () => api.get('/v1/placement-cell/opportunities');
export const listCompanies = () => api.get('/v1/placement-cell/companies');
export const listAllApplications = () => api.get('/v1/placement-cell/applications');
export const getPlacementStats = () => api.get('/v1/placement-cell/analytics/stats');
export const verifyApplication = (applicationId) =>
  api.patch(`/v1/placement-cell/applications/${applicationId}/verify`);

// Faculty Mentor
export const getPendingApprovals = () => api.get('/v1/faculty-mentor/approvals/pending');
export const updateApproval = (approvalId) =>
  api.patch(`/v1/faculty-mentor/approvals/${approvalId}`);

// Interviews
export const scheduleInterview = () => api.post('/v1/interviews/schedule');
export const getMySchedule = () => api.get('/v1/interviews/my-schedule');

// Recruiter
export const getRecruiterStudents = ({
  department,
  minScore,
  graduationYear,
  minCgpa,
  page = 0,
  size = 20,
} = {}) =>
  api.get('/v1/recruiter/students', {
    params: {
      department: department || undefined,
      minScore: minScore || undefined,
      graduationYear: graduationYear || undefined,
      minCgpa: minCgpa || undefined,
      page,
      size,
    },
  });

export const updateRecruiterApplicationStatus = (applicationId, payload) =>
  api.patch(`/v1/recruiter/applications/${applicationId}/status`, payload);

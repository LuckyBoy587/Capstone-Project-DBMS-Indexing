import api from './axios';

// Placement Cell
export const getPlacementDashboard = () => api.get('/v1/placement-cell/dashboard');

export const createPlacementDrive = (payload) => api.post('/v1/placement-cell/drives', payload);
export const updatePlacementDrive = (id, payload) => api.put(`/v1/placement-cell/drives/${id}`, payload);
export const listPlacementDrives = (status, companyId, page = 0, size = 10) =>
  api.get('/v1/placement-cell/drives', { params: { status, companyId, page, size } });
export const getPlacementDrive = (id) => api.get(`/v1/placement-cell/drives/${id}`);
export const publishPlacementDrive = (id) => api.patch(`/v1/placement-cell/drives/${id}/publish`);
export const closePlacementDrive = (id) => api.patch(`/v1/placement-cell/drives/${id}/close`);
export const cancelPlacementDrive = (id) => api.patch(`/v1/placement-cell/drives/${id}/cancel`);

// Round Management
export const addDriveRound = (driveId, payload) => api.post(`/v1/placement-cell/drives/${driveId}/rounds`, payload);
export const listDriveRounds = (driveId) => api.get(`/v1/placement-cell/drives/${driveId}/rounds`);

// Application Management (Cell)
export const getApplicationsByDrive = (driveId, status, page = 0, size = 10) =>
  api.get(`/v1/placement-cell/drives/${driveId}/applications`, { params: { status, page, size } });
export const getApplicationDetail = (id) => api.get(`/v1/placement-cell/applications/${id}`);
export const updateApplicationStatus = (id, status, notes) =>
  api.patch(`/v1/placement-cell/applications/${id}/status`, { status, notes });

export const getApplicationRoundProgress = (applicationId) =>
  api.get(`/v1/placement-cell/applications/${applicationId}/round-progress`);

export const getDriveApplicationRoundProgress = (driveId) =>
  api.get(`/v1/placement-cell/drives/${driveId}/applications/round-progress`);

export const bulkShortlistRound = (driveId, roundId, payload) =>
  api.post(`/v1/placement-cell/drives/${driveId}/rounds/${roundId}/shortlist`, payload);

export const updateRoundProgress = (applicationId, roundId, status, notes) =>
  api.patch(`/v1/placement-cell/applications/${applicationId}/rounds/${roundId}/progress`, { status, notes });

export const listCompanies = () => api.get('/v1/placement-cell/companies');

// Faculty Mentor
export const getPendingApprovals = () => api.get('/v1/faculty-mentor/approvals/pending');
export const getApprovalDetail = (applicationId) =>
  api.get(`/v1/faculty-mentor/approvals/${applicationId}`);
export const updateApproval = (applicationId, payload) =>
  api.patch(`/v1/faculty-mentor/approvals/${applicationId}`, payload);

export const getMentorStudentAcademics = (studentId) =>
  api.get(`/v1/faculty-mentor/students/${studentId}/academics`);

export const upsertMentorSemesterAcademics = (studentId, semesterNo, payload) =>
  api.post(`/v1/faculty-mentor/students/${studentId}/academics/${semesterNo}`, payload);

export const updateMentorAcademicSubjectRecord = (subjectRecordId, payload) =>
  api.put(`/v1/faculty-mentor/academic-subject-records/${subjectRecordId}`, payload);

export const publishMentorSemesterAcademics = (semesterRecordId) =>
  api.patch(`/v1/faculty-mentor/academics/${semesterRecordId}/publish`);

export const lockMentorSemesterAcademics = (semesterRecordId) =>
  api.patch(`/v1/faculty-mentor/academics/${semesterRecordId}/lock`);

export const publishAllMentorSemesterAcademics = ({ academicYear, semesterNo }) =>
  api.patch('/v1/faculty-mentor/academics/publish-all', null, {
    params: {
      academicYear,
      semesterNo,
    },
  });

export const getMentorAcademicMatrix = ({
  academicYear,
  semesterNo,
  page = 0,
  size = 20,
} = {}) =>
  api.get('/v1/faculty-mentor/academics/matrix', {
    params: {
      academicYear,
      semesterNo,
      page,
      size,
    },
  });

export const getMentorAcademicStudents = ({
  academicYear,
  page = 0,
  size = 20,
} = {}) =>
  api.get('/v1/faculty-mentor/academics/students', {
    params: {
      academicYear,
      page,
      size,
    },
  });

export const getMentorStudentAcademicMatrix = (studentId, {
  academicYear,
  semesterNo,
} = {}) =>
  api.get(`/v1/faculty-mentor/academics/students/${studentId}/matrix`, {
    params: {
      academicYear,
      semesterNo,
    },
  });

export const updateMentorAcademicMatrixRow = (studentId, payload) =>
  api.put(`/v1/faculty-mentor/academics/matrix/students/${studentId}`, payload);

export const getMentorProfile = () => api.get('/v1/faculty-mentor/profile');
export const updateMentorProfile = (payload) => api.put('/v1/faculty-mentor/profile', payload);

export const assignStudentMentor = (studentId, mentorId) =>
  api.put(`/v1/placement-cell/students/${studentId}/mentor-assignment`, { mentorId });

export const getPlacementCellStudentAcademicAggregate = (studentId) =>
  api.get(`/v1/placement-cell/students/${studentId}/academics/aggregate`);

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

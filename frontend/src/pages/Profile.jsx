import { useState, useEffect } from 'react';
import {
  User,
  Mail,
  Phone,
  Hash,
  Building2,
  Calendar,
  GraduationCap,
  Award,
  Code2,
  ExternalLink,
  CheckCircle2,
  Clock,
} from 'lucide-react';
import { getProfile } from '../api/student';
import './Profile.css';

export default function Profile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getProfile()
      .then((res) => setProfile(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading profile…</span>
      </div>
    );
  }

  if (!profile) {
    return (
      <div className="empty-state">
        <h3>Unable to load profile</h3>
        <p>Please try refreshing the page.</p>
      </div>
    );
  }

  return (
    <div className="profile-page">
      <div className="page-header">
        <h1>My Profile</h1>
        <p>Your academic and account information</p>
      </div>

      {/* Profile Hero */}
      <div className="profile-hero card">
        <div className="profile-hero-avatar">
          {profile.fullName?.charAt(0) || 'S'}
        </div>
        <div className="profile-hero-info">
          <h2>{profile.fullName}</h2>
          <p>{profile.department}</p>
          <div className="profile-hero-badges">
            <span className="badge badge-primary">
              Year {profile.yearOfStudy}
            </span>
            <span className="badge badge-info">
              Grad {profile.graduationYear}
            </span>
            <span className="badge badge-success">
              CGPA {parseFloat(profile.cgpa).toFixed(2)}
            </span>
          </div>
        </div>
      </div>

      <div className="profile-grid">
        {/* Personal Info */}
        <div className="card">
          <h3 className="profile-section-title">Personal Information</h3>
          <div className="profile-fields">
            <ProfileField icon={User} label="Full Name" value={profile.fullName} />
            <ProfileField icon={Mail} label="Email" value={profile.email} />
            <ProfileField
              icon={Phone}
              label="Phone"
              value={profile.phone || 'Not provided'}
            />
            <ProfileField icon={Hash} label="Roll No" value={profile.collegeRollNo} />
          </div>
        </div>

        {/* Academic Info */}
        <div className="card">
          <h3 className="profile-section-title">Academic Details</h3>
          <div className="profile-fields">
            <ProfileField icon={Building2} label="Department" value={profile.department} />
            <ProfileField
              icon={Calendar}
              label="Year of Study"
              value={`${profile.yearOfStudy}${ordinal(profile.yearOfStudy)} Year`}
            />
            <ProfileField
              icon={GraduationCap}
              label="Graduation Year"
              value={profile.graduationYear}
            />
            <ProfileField
              icon={Award}
              label="CGPA"
              value={parseFloat(profile.cgpa).toFixed(2)}
            />
          </div>
        </div>

        {/* Coding Platform */}
        <div className="card profile-coding-card">
          <h3 className="profile-section-title">Coding Platform</h3>
          <div className="profile-fields">
            <ProfileField
              icon={Code2}
              label="LeetCode Username"
              value={profile.codingUsername || 'Not linked'}
            />
            <ProfileField
              icon={profile.accountVerified ? CheckCircle2 : Clock}
              label="Verification"
              value={
                <span
                  className={`badge ${
                    profile.accountVerified ? 'badge-success' : 'badge-warning'
                  }`}
                >
                  {profile.accountVerified ? 'Verified' : 'Pending'}
                </span>
              }
            />
            {profile.profileUrl && (
              <ProfileField
                icon={ExternalLink}
                label="Profile URL"
                value={
                  <a
                    href={profile.profileUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="profile-link"
                  >
                    {profile.profileUrl}
                  </a>
                }
              />
            )}
            <ProfileField
              icon={Clock}
              label="Last Synced"
              value={
                profile.lastSyncedAt
                  ? new Date(profile.lastSyncedAt).toLocaleString()
                  : 'Never synced'
              }
            />
          </div>
        </div>
      </div>
    </div>
  );
}

function ProfileField({ icon: Icon, label, value }) {
  return (
    <div className="profile-field">
      <div className="profile-field-icon">
        <Icon size={18} />
      </div>
      <div className="profile-field-content">
        <span className="profile-field-label">{label}</span>
        <span className="profile-field-value">{value}</span>
      </div>
    </div>
  );
}

function ordinal(n) {
  const s = ['th', 'st', 'nd', 'rd'];
  const v = n % 100;
  return s[(v - 20) % 10] || s[v] || s[0];
}

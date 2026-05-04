// Dashboard functionality
document.addEventListener('DOMContentLoaded', function() {
    const userType = localStorage.getItem('userType');
    const userName = localStorage.getItem('userName');

    if (!jwtToken) {
        window.location.href = 'index.html';
        return;
    }

    // Display user info
    document.getElementById('profile-info').innerHTML = `
        <strong>Name:</strong> ${userName}<br>
        <strong>Role:</strong> ${userType}
    `;

    if (userType === 'ADMIN') {
        loadAdminDashboard();
    } else {
        loadUserDashboard();
        if (userType === 'STUDENT') {
            document.getElementById('resume-upload').classList.remove('d-none');
        } else if (userType === 'COMPANY') {
            document.getElementById('company-section').classList.remove('d-none');
            loadCompanyJobs();
        }
    }

    // Post job form
    const postJobForm = document.getElementById('post-job-form');
    if (postJobForm) {
        postJobForm.addEventListener('submit', handlePostJob);
    }
});

async function loadAdminDashboard() {
    document.getElementById('admin-dashboard').classList.remove('d-none');
    document.getElementById('user-dashboard').classList.add('d-none');

    try {
        const response = await fetch(`${API_BASE_URL}/api/admin/dashboard`, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        });

        if (response.ok) {
            const stats = await response.json();
            document.getElementById('total-students').textContent = stats.totalStudents;
            document.getElementById('total-companies').textContent = stats.totalCompanies;
            document.getElementById('total-jobs').textContent = stats.totalJobs;
            document.getElementById('total-applications').textContent = stats.totalApplications;
        }
    } catch (error) {
        console.error('Error loading admin dashboard:', error);
    }
}

async function loadUserDashboard() {
    try {
        const endpoint = localStorage.getItem('userType') === 'STUDENT' ? '/api/applications/student' : '/api/applications/job/'; // For companies, we'd need their job IDs
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        });

        if (response.ok) {
            const applications = await response.json();
            displayApplications(applications);
        }
    } catch (error) {
        console.error('Error loading applications:', error);
    }
}

function displayApplications(applications) {
    const container = document.getElementById('applications-list');
    if (applications.length === 0) {
        container.innerHTML = '<p>No applications yet.</p>';
        return;
    }

    container.innerHTML = applications.map(app => `
        <div class="mb-3 p-3 border rounded">
            <h6>Job: ${app.job.title}</h6>
            <p>Company: ${app.job.company.name}</p>
            <span class="badge bg-${getStatusColor(app.status)}">${app.status}</span>
        </div>
    `).join('');
}

function getStatusColor(status) {
    switch (status.toLowerCase()) {
        case 'applied': return 'primary';
        case 'accepted': return 'success';
        case 'rejected': return 'danger';
        default: return 'secondary';
    }
}

async function loadCompanyJobs() {
    try {
        const response = await fetch(`${API_BASE_URL}/api/companies/my-jobs`, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        });

        if (response.ok) {
            const jobs = await response.json();
            displayCompanyJobs(jobs);
        }
    } catch (error) {
        console.error('Error loading company jobs:', error);
    }
}

function displayCompanyJobs(jobs) {
    const container = document.getElementById('company-jobs-list');
    if (jobs.length === 0) {
        container.innerHTML = '<p>No jobs posted yet.</p>';
        return;
    }

    container.innerHTML = jobs.map(job => `
        <div class="mb-3 p-3 border rounded">
            <h6>${job.title}</h6>
            <p>${job.description}</p>
            <small class="text-muted">${job.location} - ₹${job.salary}</small>
        </div>
    `).join('');
}

function showPostJobModal() {
    const modal = new bootstrap.Modal(document.getElementById('postJobModal'));
    modal.show();
}

async function handlePostJob(e) {
    e.preventDefault();
    const formData = new FormData(e.target);

    const jobData = {
        title: formData.get('title'),
        description: formData.get('description'),
        location: formData.get('location'),
        salary: parseFloat(formData.get('salary'))
    };

    try {
        const response = await fetch(`${API_BASE_URL}/api/companies/post-job`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${jwtToken}`
            },
            body: JSON.stringify(jobData)
        });

        if (response.ok) {
            alert('Job posted successfully!');
            e.target.reset();
            bootstrap.Modal.getInstance(document.getElementById('postJobModal')).hide();
            loadCompanyJobs();
        } else {
            alert('Failed to post job');
        }
    } catch (error) {
        console.error('Error posting job:', error);
        alert('Error posting job');
    }
}

async function uploadResume() {
    const fileInput = document.getElementById('resume-file');
    const file = fileInput.files[0];

    if (!file) {
        alert('Please select a file');
        return;
    }

    const formData = new FormData();
    formData.append('file', file);

    try {
        const response = await fetch(`${API_BASE_URL}/api/students/upload-resume`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            },
            body: formData
        });

        if (response.ok) {
            alert('Resume uploaded successfully!');
            fileInput.value = '';
        } else {
            alert('Failed to upload resume');
        }
    } catch (error) {
        console.error('Error uploading resume:', error);
        alert('Error uploading resume');
    }
}
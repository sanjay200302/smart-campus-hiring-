/**
 * Smart Campus Placement - Role Based UI Management
 * This script handles role-based UI visibility and functionality
 */

// API BASE URL - reuses global if script.js is present.
const ROLE_UI_API_BASE_URL = window.API_BASE_URL || localStorage.getItem('apiUrl') || 'http://localhost:8080';

// Role enum
const USER_ROLE = {
    STUDENT: 'STUDENT',
    COMPANY: 'COMPANY',
    ADMIN: 'ADMIN'
};

/**
 * Check if user is logged in
 */
function isLoggedIn() {
    return !!(localStorage.getItem('jwtToken') || localStorage.getItem('authToken'));
}

/**
 * Get user role from localStorage
 */
function getUserRole() {
    return localStorage.getItem('userRole');
}

/**
 * Get user email from localStorage
 */
function getUserEmail() {
    return localStorage.getItem('userEmail');
}

/**
 * Get user name from localStorage
 */
function getUserName() {
    return localStorage.getItem('userName');
}

/**
 * Protect page - redirect to login if not logged in
 */
function protectPage() {
    if (!isLoggedIn()) {
        window.location.href = 'index.html';
    }
}

/**
 * Hide elements based on role
 */
function updateUIBasedOnRole() {
    const userRole = getUserRole();

    if (!userRole) {
        // Hide role-specific elements if not logged in
        hideAllRoleElements();
        return;
    }

    // Hide all role-specific elements first
    hideAllRoleElements();

    // Show elements for current role
    const roleElements = document.querySelectorAll(`[data-role="${userRole}"]`);
    roleElements.forEach(element => {
        element.style.display = '';
    });

    // Update user info
    updateUserInfo();
}

/**
 * Hide all role-specific elements
 */
function hideAllRoleElements() {
    const roleElements = document.querySelectorAll('[data-role]');
    roleElements.forEach(element => {
        element.style.display = 'none';
    });
}

/**
 * Update user info in navbar/header
 */
function updateUserInfo() {
    const userNameElement = document.getElementById('userName');
    const userEmailElement = document.getElementById('userEmail');
    const userRoleElement = document.getElementById('userRole');

    if (userNameElement) userNameElement.textContent = getUserName() || 'User';
    if (userEmailElement) userEmailElement.textContent = getUserEmail() || '';
    if (userRoleElement) userRoleElement.textContent = getUserRole() || '';
}

/**
 * Handle login
 */
async function handleLogin(email, password, userType) {
    try {
        const response = await fetch(`${ROLE_UI_API_BASE_URL}/api/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ email, password })
        });

        if (!response.ok) {
            throw new Error('Login failed');
        }

        const data = await response.json();

        // Store auth info
        localStorage.setItem('jwtToken', data.jwt || data.token);
        localStorage.setItem('authToken', data.jwt || data.token);
        localStorage.setItem('userEmail', email);
        localStorage.setItem('userRole', data.role || userType);
        localStorage.setItem('userName', data.name || email);
        localStorage.setItem('apiUrl', ROLE_UI_API_BASE_URL);

        // Redirect to dashboard
        window.location.href = 'dashboard.html';
    } catch (error) {
        console.error('Login error:', error);
        alert('Login failed: ' + error.message);
    }
}

/**
 * Handle logout
 */
function handleLogout() {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('authToken');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userName');
    window.location.href = 'index.html';
}

/**
 * Get API headers with authentication
 */
function getAuthHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + (localStorage.getItem('jwtToken') || localStorage.getItem('authToken'))
    };
}

/**
 * Fetch jobs with pagination
 */
async function fetchJobsWithPagination(page = 0, size = 10) {
    try {
        const response = await fetch(`${ROLE_UI_API_BASE_URL}/api/jobs/paginated?page=${page}&size=${size}`, {
            method: 'GET',
            headers: getAuthHeaders()
        });

        if (!response.ok) {
            throw new Error('Failed to fetch jobs');
        }

        return await response.json();
    } catch (error) {
        console.error('Error fetching jobs:', error);
        return null;
    }
}

/**
 * Display jobs with pagination controls
 */
function displayJobsWithPagination(jobsData) {
    const jobsContainer = document.getElementById('jobsContainer');
    
    if (!jobsContainer) return;

    jobsContainer.innerHTML = '';

    // Display jobs
    if (jobsData.content && jobsData.content.length > 0) {
        jobsData.content.forEach(job => {
            const jobCard = createJobCard(job);
            jobsContainer.appendChild(jobCard);
        });
    } else {
        jobsContainer.innerHTML = '<p>No jobs available</p>';
    }

    // Display pagination controls
    displayPaginationControls(jobsData);
}

/**
 * Create job card element
 */
function createJobCard(job) {
    const card = document.createElement('div');
    card.className = 'job-card';
    card.innerHTML = `
        <div class="job-header">
            <h3>${job.title}</h3>
            <span class="company-name">${job.companyName}</span>
        </div>
        <div class="job-details">
            <p><strong>Location:</strong> ${job.location}</p>
            <p><strong>Salary:</strong> $${job.salary}</p>
            <p class="description">${job.description}</p>
        </div>
        <div class="job-actions">
            ${getUserRole() === USER_ROLE.STUDENT ? `
                <button onclick="applyForJob(${job.id})" class="btn-primary">Apply Now</button>
            ` : ''}
            ${getUserRole() === USER_ROLE.COMPANY ? `
                <button onclick="viewApplicants(${job.id})" class="btn-secondary">View Applicants</button>
            ` : ''}
        </div>
    `;
    return card;
}

/**
 * Display pagination controls
 */
function displayPaginationControls(jobsData) {
    const paginationContainer = document.getElementById('paginationContainer');
    
    if (!paginationContainer) return;

    paginationContainer.innerHTML = '';

    if (jobsData.totalPages <= 1) return;

    const currentPage = jobsData.number || 0;

    // Previous button
    if (currentPage > 0) {
        const prevBtn = document.createElement('button');
        prevBtn.textContent = 'Previous';
        prevBtn.className = 'btn-pagination';
        prevBtn.onclick = () => loadJobsPage(currentPage - 1);
        paginationContainer.appendChild(prevBtn);
    }

    // Page info
    const pageInfo = document.createElement('span');
    pageInfo.className = 'page-info';
    pageInfo.textContent = `Page ${currentPage + 1} of ${jobsData.totalPages}`;
    paginationContainer.appendChild(pageInfo);

    // Next button
    if (currentPage < jobsData.totalPages - 1) {
        const nextBtn = document.createElement('button');
        nextBtn.textContent = 'Next';
        nextBtn.className = 'btn-pagination';
        nextBtn.onclick = () => loadJobsPage(currentPage + 1);
        paginationContainer.appendChild(nextBtn);
    }
}

/**
 * Load jobs for a specific page
 */
async function loadJobsPage(page) {
    const jobsData = await fetchJobsWithPagination(page);
    if (jobsData) {
        displayJobsWithPagination(jobsData);
    }
}

/**
 * Apply for job (STUDENT role)
 */
async function applyForJob(jobId) {
    if (!isLoggedIn()) {
        alert('Please login to apply for jobs');
        window.location.href = 'index.html';
        return;
    }

    try {
        const response = await fetch(`${ROLE_UI_API_BASE_URL}/api/applications?jobId=${jobId}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (response.ok) {
            alert('Application submitted successfully!');
            location.reload();
        } else {
            alert('Failed to submit application');
        }
    } catch (error) {
        console.error('Error applying for job:', error);
        alert('Error: ' + error.message);
    }
}

/**
 * View applicants (COMPANY role)
 */
function viewApplicants(jobId) {
    window.location.href = `applicants.html?jobId=${jobId}`;
}

/**
 * Post new job (COMPANY role)
 */
async function postNewJob(jobData) {
    try {
        const response = await fetch(`${ROLE_UI_API_BASE_URL}/api/jobs/create`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(jobData)
        });

        if (response.ok) {
            alert('Job posted successfully!');
            window.location.href = 'dashboard.html';
        } else {
            alert('Failed to post job');
        }
    } catch (error) {
        console.error('Error posting job:', error);
        alert('Error: ' + error.message);
    }
}

/**
 * Search jobs with pagination
 */
async function searchJobsWithPagination(title, location, minSalary, maxSalary, page = 0, size = 10) {
    try {
        const params = new URLSearchParams();
        if (title) params.append('title', title);
        if (location) params.append('location', location);
        if (minSalary) params.append('minSalary', minSalary);
        if (maxSalary) params.append('maxSalary', maxSalary);
        params.append('page', page);
        params.append('size', size);

        const response = await fetch(`${ROLE_UI_API_BASE_URL}/api/jobs/search/paginated?${params}`, {
            method: 'GET',
            headers: getAuthHeaders()
        });

        if (!response.ok) {
            throw new Error('Failed to search jobs');
        }

        return await response.json();
    } catch (error) {
        console.error('Error searching jobs:', error);
        return null;
    }
}

// Initialize role-based UI on page load
document.addEventListener('DOMContentLoaded', function() {
    updateUIBasedOnRole();
});

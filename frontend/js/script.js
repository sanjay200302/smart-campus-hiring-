// API Base URL
// Priority: localStorage override -> localhost dev default (8081)
const API_BASE_URL = localStorage.getItem("apiBaseUrl") || "http://localhost:8081";
window.API_BASE_URL = API_BASE_URL;

function getStoredToken() {
    return localStorage.getItem("jwtToken") || localStorage.getItem("authToken");
}

function setStoredToken(token) {
    if (!token) {
        return;
    }
    localStorage.setItem("jwtToken", token);
    localStorage.setItem("authToken", token);
}

let jwtToken = getStoredToken();
window.jwtToken = jwtToken;

function isUserLoggedIn() {
    return !!getStoredToken();
}

function handleLogout(event) {
    if (event) {
        event.preventDefault();
    }
    localStorage.removeItem("jwtToken");
    localStorage.removeItem("authToken");
    localStorage.removeItem("userId");
    localStorage.removeItem("userType");
    localStorage.removeItem("userRole");
    localStorage.removeItem("userName");
    localStorage.removeItem("userEmail");
    jwtToken = null;
    window.jwtToken = null;
    window.location.href = "index.html";
}

function checkAuthentication() {
    const publicPages = ["index.html"];
    const currentPage = window.location.pathname.split("/").pop() || "index.html";
    if (!publicPages.includes(currentPage) && !isUserLoggedIn()) {
        window.location.href = "index.html";
    }
}

document.addEventListener("DOMContentLoaded", function () {
    checkAuthentication();

    const currentPage = window.location.pathname.split("/").pop() || "index.html";
    if (isUserLoggedIn() && currentPage === "index.html") {
        window.location.href = "dashboard.html";
        return;
    }

    const loginTab = document.getElementById("login-tab");
    const registerTab = document.getElementById("register-tab");
    const loginForm = document.getElementById("login-form");
    const registerForm = document.getElementById("register-form");

    if (loginTab && registerTab && loginForm && registerForm) {
        loginTab.addEventListener("click", function () {
            loginForm.classList.add("active");
            registerForm.classList.remove("active");
        });
        registerTab.addEventListener("click", function () {
            registerForm.classList.add("active");
            loginForm.classList.remove("active");
        });
    }

    if (loginForm) {
        loginForm.addEventListener("submit", handleLogin);
    }
    if (registerForm) {
        registerForm.addEventListener("submit", handleRegister);
    }

    const applyForm = document.getElementById("apply-form");
    if (applyForm) {
        applyForm.addEventListener("submit", handleApplySubmit);
    }

    if (document.getElementById("jobs-list")) {
        loadJobs();
    }

    const logoutBtn = document.getElementById("logout-btn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", handleLogout);
    }

    const searchBox = document.getElementById("search-box");
    const companyFilter = document.getElementById("company-filter");
    const locationFilter = document.getElementById("location-filter");
    const salaryFilter = document.getElementById("salary-filter");
    if (searchBox) searchBox.addEventListener("input", filterJobs);
    if (companyFilter) companyFilter.addEventListener("change", filterJobs);
    if (locationFilter) locationFilter.addEventListener("change", filterJobs);
    if (salaryFilter) salaryFilter.addEventListener("change", filterJobs);
});

async function handleLogin(e) {
    e.preventDefault();
    const email = e.target.querySelector('input[type="email"]').value;
    const password = e.target.querySelector('input[type="password"]').value;
    const userType = document.getElementById("login-user-type").value;
    if (!userType) {
        alert("Please select user type");
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });

        if (!response.ok) {
            const error = await response.json().catch(() => ({}));
            alert(error.message || "Login failed");
            return;
        }

        const data = await response.json();
        jwtToken = data.token || data.jwt;
        window.jwtToken = jwtToken;
        setStoredToken(jwtToken);
        localStorage.setItem("userId", data.id || "");
        localStorage.setItem("userType", data.role || userType);
        localStorage.setItem("userRole", data.role || userType);
        localStorage.setItem("userName", data.name || "");
        localStorage.setItem("userEmail", email);
        window.location.href = "dashboard.html";
    } catch (error) {
        console.error("Login error:", error);
        alert("Login failed. Please try again.");
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const formData = new FormData(e.target);
    const password = formData.get("password");
    const confirmPassword = formData.get("confirm_password");
    if (password !== confirmPassword) {
        alert("Passwords do not match");
        return;
    }

    const userType = formData.get("user_type");
    if (!userType) {
        alert("Please select user type");
        return;
    }
    const endpoint = userType === "student" ? "/api/students/register" : "/api/companies/register";
    const userData = {
        name: formData.get("name"),
        email: formData.get("email"),
        password
    };

    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(userData)
        });
        if (response.ok) {
            alert("Registration successful! Please login.");
            e.target.reset();
            document.getElementById("login-tab").click();
        } else {
            const errorData = await response.json().catch(() => ({}));
            alert(errorData.message || "Registration failed. Please try again.");
        }
    } catch (error) {
        console.error("Register error:", error);
        alert("Registration failed. Please try again.");
    }
}

async function loadJobs() {
    const jobsList = document.getElementById("jobs-list");
    if (!jobsList) return;
    try {
        const response = await fetch(`${API_BASE_URL}/api/jobs/all`, {
            headers: { Authorization: `Bearer ${getStoredToken()}` }
        });
        if (response.ok) {
            const jobs = await response.json();
            displayJobs(jobs);
            populateFilters(jobs);
        } else if (response.status === 401) {
            handleLogout();
        } else {
            jobsList.innerHTML = '<div class="col-12"><p class="text-center">Failed to load jobs</p></div>';
        }
    } catch (error) {
        console.error("Error loading jobs:", error);
        jobsList.innerHTML = '<div class="col-12"><p class="text-center">Error loading jobs</p></div>';
    }
}

function displayJobs(jobs) {
    const jobsList = document.getElementById("jobs-list");
    if (jobs.length === 0) {
        jobsList.innerHTML = '<div class="col-12"><p class="text-center">No jobs available</p></div>';
        return;
    }
    jobsList.innerHTML = jobs.map(job => `
        <div class="col-md-6 col-lg-4 mb-4">
            <div class="card h-100">
                <div class="card-body">
                    <h5 class="card-title">${job.title}</h5>
                    <h6 class="card-subtitle mb-2 text-muted">${job.companyName}</h6>
                    <p class="card-text">${job.description}</p>
                    <div class="mb-2">
                        <small class="text-muted">
                            <i class="fas fa-map-marker-alt"></i> ${job.location || "Location not specified"}
                        </small>
                    </div>
                    <div class="mb-3">
                        <strong>₹${job.salary ? job.salary.toLocaleString() : "Not disclosed"}</strong>
                    </div>
                    <a href="apply.html?jobId=${job.id}" class="btn btn-primary">Apply Now</a>
                </div>
            </div>
        </div>
    `).join("");
}

function populateFilters(jobs) {
    const companyFilter = document.getElementById("company-filter");
    const locationFilter = document.getElementById("location-filter");
    if (!companyFilter || !locationFilter) return;
    companyFilter.innerHTML = '<option value="">All Companies</option>';
    locationFilter.innerHTML = '<option value="">All Locations</option>';

    const companies = [...new Set(jobs.map(job => job.companyName).filter(Boolean))];
    const locations = [...new Set(jobs.map(job => job.location).filter(Boolean))];
    companies.forEach(company => {
        const option = document.createElement("option");
        option.value = company;
        option.textContent = company;
        companyFilter.appendChild(option);
    });
    locations.forEach(location => {
        const option = document.createElement("option");
        option.value = location;
        option.textContent = location;
        locationFilter.appendChild(option);
    });
}

function filterJobs() {
    const searchTerm = document.getElementById("search-box").value.toLowerCase();
    const selectedCompany = document.getElementById("company-filter").value;
    const selectedLocation = document.getElementById("location-filter").value;
    const selectedSalary = document.getElementById("salary-filter").value;
    const jobCards = document.querySelectorAll("#jobs-list .card");
    jobCards.forEach(card => {
        const title = card.querySelector(".card-title").textContent.toLowerCase();
        const company = card.querySelector(".card-subtitle").textContent;
        const location = card.querySelector(".text-muted").textContent;
        const salaryText = card.querySelector("strong").textContent;
        let show = true;
        if (searchTerm && !title.includes(searchTerm)) show = false;
        if (selectedCompany && company !== selectedCompany) show = false;
        if (selectedLocation && !location.includes(selectedLocation)) show = false;
        if (selectedSalary) {
            const salary = parseSalary(salaryText);
            if (!matchesSalaryRange(salary, selectedSalary)) show = false;
        }
        card.parentElement.style.display = show ? "block" : "none";
    });
}

function parseSalary(salaryText) {
    const match = salaryText.match(/₹([\d,]+)/);
    return match ? parseInt(match[1].replace(/,/g, ""), 10) : 0;
}

function matchesSalaryRange(salary, range) {
    switch (range) {
        case "0-50000": return salary < 50000;
        case "50000-100000": return salary >= 50000 && salary < 100000;
        case "100000-200000": return salary >= 100000 && salary < 200000;
        case "200000+": return salary >= 200000;
        default: return true;
    }
}

async function handleApplySubmit(e) {
    e.preventDefault();
    const jobId = new URLSearchParams(window.location.search).get("jobId");
    if (!isUserLoggedIn()) {
        alert("Please login first");
        window.location.href = "index.html";
        return;
    }
    try {
        const response = await fetch(`${API_BASE_URL}/api/applications?jobId=${jobId}`, {
            method: "POST",
            headers: { Authorization: `Bearer ${getStoredToken()}` }
        });
        if (response.ok) {
            alert("Application submitted successfully!");
            window.location.href = "dashboard.html";
        } else if (response.status === 401) {
            handleLogout();
        } else {
            alert("Application failed. Please try again.");
        }
    } catch (error) {
        console.error("Apply error:", error);
        alert("Application failed. Please try again.");
    }
}

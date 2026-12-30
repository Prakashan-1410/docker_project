
/* =====================================
   CAMPUSFIX - JAVASCRIPT
===================================== */

// Backend API endpoints
const API_URL = "/api/issues";

// Run functions when page loads
document.addEventListener("DOMContentLoaded", function () {

    const issueForm = document.getElementById("issueForm");
    const loginForm = document.getElementById("loginForm");

    // Report issue form
    if (issueForm) {
        issueForm.addEventListener("submit", submitIssue);
    }

    // Login form
    if (loginForm) {
        loginForm.addEventListener("submit", handleLogin);
    }

    // Load issues on dashboard and admin pages
    if (
        document.getElementById("issuesContainer") ||
        document.getElementById("adminIssuesBody")
    ) {
        loadIssues();
    }
});


/* =====================================
   1. SUBMIT NEW ISSUE
===================================== */

async function submitIssue(event) {

    event.preventDefault();

    const message = document.getElementById("formMessage");
    const submitButton = event.target.querySelector(
        'button[type="submit"]'
    );

    const issueData = {
        title: document.getElementById("title").value.trim(),
        description: document.getElementById("description").value.trim(),
        category: document.getElementById("category").value,
        priority: document.getElementById("priority").value,
        reporterName: document.getElementById("reporterName").value.trim()
    };

    if (Object.values(issueData).some(value => !value)) {
        showMessage(message, "Please fill all fields.", "error");
        return;
    }

    submitButton.disabled = true;
    submitButton.textContent = "Submitting...";

    try {

        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(issueData)
        });

        if (!response.ok) {
            throw new Error("Unable to submit issue.");
        }

        showMessage(
            message,
            "Issue submitted successfully!",
            "success"
        );

        event.target.reset();

    } catch (error) {

        showMessage(
            message,
            "Submission failed. Please check the backend connection.",
            "error"
        );

        console.error("Submit error:", error);

    } finally {

        submitButton.disabled = false;
        submitButton.textContent = "Submit Issue";
    }
}


/* =====================================
   2. LOAD ALL ISSUES
===================================== */

async function loadIssues() {

    const container = document.getElementById("issuesContainer");
    const adminBody = document.getElementById("adminIssuesBody");

    if (container) {
        container.textContent = "Loading issues...";
    }

    if (adminBody) {
        adminBody.textContent = "";

        const row = adminBody.insertRow();
        const cell = row.insertCell();
        cell.colSpan = 7;
        cell.textContent = "Loading issues...";
    }

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to retrieve issues.");
        }

        const issues = await response.json();

        if (!Array.isArray(issues)) {
            throw new Error("Invalid issue data received.");
        }

        updateStatistics(issues);

        if (container) {
            displayDashboardIssues(issues, container);
        }

        if (adminBody) {
            displayAdminIssues(issues, adminBody);
        }

    } catch (error) {

        console.error("Loading error:", error);

        if (container) {
            container.textContent =
                "Unable to load issues. Please check the backend.";
        }

        if (adminBody) {
            adminBody.textContent = "";

            const row = adminBody.insertRow();
            const cell = row.insertCell();
            cell.colSpan = 7;
            cell.textContent = "Unable to load issues.";
        }
    }
}


/* =====================================
   3. DISPLAY STUDENT DASHBOARD
===================================== */

function displayDashboardIssues(issues, container) {

    container.textContent = "";

    if (issues.length === 0) {
        container.textContent = "No campus issues reported yet.";
        return;
    }

    issues.forEach(issue => {

        const card = document.createElement("div");
        card.className = "issue-card";

        const title = document.createElement("h3");
        title.textContent = issue.title || "Untitled Issue";

        const description = document.createElement("p");
        description.textContent =
            issue.description || "No description available";

        const category = document.createElement("p");
        category.textContent = "Category: " + (issue.category || "N/A");

        const priority = document.createElement("p");
        priority.textContent = "Priority: " + (issue.priority || "N/A");

        const reporter = document.createElement("p");
        reporter.textContent =
            "Reported by: " +
            (issue.reporterName || issue.reporter_name || "N/A");

        const status = document.createElement("span");
        status.textContent = issue.status || "Pending";
        status.className = "status " + getStatusClass(issue.status);

        const date = document.createElement("p");
        date.textContent =
            "Date: " + formatDate(issue.createdAt || issue.created_at);

        const meta = document.createElement("div");
        meta.className = "issue-meta";

        meta.appendChild(status);

        card.append(
            title,
            description,
            category,
            priority,
            reporter,
            date,
            meta
        );

        container.appendChild(card);
    });
}


/* =====================================
   4. DISPLAY ADMIN ISSUES
===================================== */

function displayAdminIssues(issues, tableBody) {

    tableBody.textContent = "";

    if (issues.length === 0) {

        const row = tableBody.insertRow();
        const cell = row.insertCell();

        cell.colSpan = 7;
        cell.textContent = "No issues available.";

        return;
    }

    issues.forEach(issue => {

        const row = tableBody.insertRow();

        addCell(row, issue.id);
        addCell(row, issue.title);
        addCell(row, issue.category);
        addCell(row, issue.priority);
        addCell(
            row,
            issue.reporterName || issue.reporter_name || "N/A"
        );

        const statusCell = row.insertCell();

        const status = document.createElement("span");
        status.textContent = issue.status || "Pending";
        status.className = "status " + getStatusClass(issue.status);

        statusCell.appendChild(status);

        const actionCell = row.insertCell();

        const select = document.createElement("select");

        ["Pending", "In Progress", "Resolved"].forEach(value => {

            const option = document.createElement("option");

            option.value = value;
            option.textContent = value;

            if (
                (issue.status || "Pending").toLowerCase() ===
                value.toLowerCase()
            ) {
                option.selected = true;
            }

            select.appendChild(option);
        });

        const updateButton = document.createElement("button");

        updateButton.textContent = "Update";
        updateButton.className = "btn btn-primary";

        updateButton.addEventListener("click", function () {
            updateIssueStatus(issue.id, select.value, updateButton);
        });

        actionCell.append(select, updateButton);
    });
}


/* =====================================
   5. UPDATE ISSUE STATUS
===================================== */

async function updateIssueStatus(id, status, button) {

    if (!confirm("Are you sure you want to update this issue?")) {
        return;
    }

    button.disabled = true;
    button.textContent = "Updating...";

    try {

        const response = await fetch(
            `${API_URL}/${encodeURIComponent(id)}/status`,
            {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    status: status
                })
            }
        );

        if (!response.ok) {
            throw new Error("Status update failed.");
        }

        alert("Issue status updated successfully!");

        await loadIssues();

    } catch (error) {

        console.error("Update error:", error);

        alert("Unable to update status. Please try again.");

        button.disabled = false;
        button.textContent = "Update";
    }
}


/* =====================================
   6. UPDATE DASHBOARD STATISTICS
===================================== */

function updateStatistics(issues) {

    const total = issues.length;

    const pending = issues.filter(issue =>
        (issue.status || "Pending").toLowerCase() === "pending"
    ).length;

    const progress = issues.filter(issue =>
        (issue.status || "").toLowerCase() === "in progress"
    ).length;

    const resolved = issues.filter(issue =>
        (issue.status || "").toLowerCase() === "resolved"
    ).length;

    setText("totalCount", total);
    setText("pendingCount", pending);
    setText("progressCount", progress);
    setText("resolvedCount", resolved);
}


/* =====================================
   7. HELPER FUNCTIONS
===================================== */

// Set text content safely
function setText(id, value) {

    const element = document.getElementById(id);

    if (element) {
        element.textContent = value;
    }
}


// Add table cell
function addCell(row, value) {

    const cell = row.insertCell();

    cell.textContent = value ?? "N/A";

    return cell;
}


// Get status CSS class
function getStatusClass(status) {

    switch ((status || "Pending").toLowerCase()) {

        case "pending":
            return "status-pending";

        case "in progress":
            return "status-in-progress";

        case "resolved":
            return "status-resolved";

        default:
            return "status-pending";
    }
}


// Format reported date
function formatDate(dateValue) {

    if (!dateValue) {
        return "N/A";
    }

    const date = new Date(dateValue);

    if (isNaN(date.getTime())) {
        return String(dateValue);
    }

    return date.toLocaleDateString("en-IN");
}


// Display success and error messages
function showMessage(element, message, type) {

    if (!element) {
        return;
    }

    element.textContent = message;
    element.className = "message " + type;
}


/* =====================================
   8. LOGIN FORM
===================================== */

function handleLogin(event) {

    event.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    const message = document.getElementById("loginMessage");

    if (!username || !password) {

        showMessage(
            message,
            "Please enter username and password.",
            "error"
        );

        return;
    }

    showMessage(
        message,
        "Login authentication is not connected yet. Please contact the backend developer.",
        "error"
    );
}

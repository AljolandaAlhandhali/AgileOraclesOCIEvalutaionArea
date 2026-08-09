(function () {
    "use strict";

    const API = {
        user: "/api/auth/user",
        upload: "/api/leave-requests/upload",
        login: "/oauth2/authorization/google",
        logout: "/logout"
    };

    const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;
    const DEFAULT_VALUE = "Not available";

    let selectedFile = null;
    let isProcessing = false;
    const elements = {};

    document.addEventListener("DOMContentLoaded", function () {
        bindElements();
        bindEvents();
        checkAuthentication();
    });

    function bindElements() {
        elements.initialLoader = document.getElementById("initialLoader");
        elements.loginView = document.getElementById("loginView");
        elements.loginAlert = document.getElementById("loginAlert");
        elements.dashboardView = document.getElementById("dashboardView");
        elements.userName = document.getElementById("userName");
        elements.userEmail = document.getElementById("userEmail");
        elements.userAvatar = document.getElementById("userAvatar");
        elements.logoutButton = document.getElementById("logoutButton");
        elements.welcomeTitle = document.getElementById("welcomeTitle");
        elements.uploadForm = document.getElementById("uploadForm");
        elements.uploadAlert = document.getElementById("uploadAlert");
        elements.fileInput = document.getElementById("fileInput");
        elements.uploadDropZone = document.getElementById("uploadDropZone");
        elements.selectedFilePanel = document.getElementById("selectedFilePanel");
        elements.selectedFileName = document.getElementById("selectedFileName");
        elements.selectedFileSize = document.getElementById("selectedFileSize");
        elements.selectedFileType = document.getElementById("selectedFileType");
        elements.removeFileButton = document.getElementById("removeFileButton");
        elements.submitButton = document.getElementById("submitButton");
        elements.submitReady = elements.submitButton.querySelector(".submit-ready");
        elements.submitProcessing = elements.submitButton.querySelector(".submit-processing");
        elements.resultSection = document.getElementById("resultSection");
        elements.categoryBadge = document.getElementById("categoryBadge");
        elements.resultUser = document.getElementById("resultUser");
        elements.resultFileName = document.getElementById("resultFileName");
        elements.resultFileSize = document.getElementById("resultFileSize");
        elements.resultContentType = document.getElementById("resultContentType");
        elements.matchedKeywords = document.getElementById("matchedKeywords");
        elements.resultReason = document.getElementById("resultReason");
        elements.resultTimestamp = document.getElementById("resultTimestamp");
        elements.resultObjectName = document.getElementById("resultObjectName");
        elements.resultObjectId = document.getElementById("resultObjectId");
        elements.resultContent = document.getElementById("resultContent");
        elements.toastContainer = document.getElementById("toastContainer");
    }

    function bindEvents() {
        elements.logoutButton.addEventListener("click", function () {
            window.location.assign(API.logout);
        });

        elements.uploadDropZone.addEventListener("click", function (event) {
            if (isProcessing || event.target.closest("button")) {
                return;
            }

            elements.fileInput.click();
        });

        elements.uploadDropZone.addEventListener("keydown", function (event) {
            if (isProcessing || (event.key !== "Enter" && event.key !== " ")) {
                return;
            }

            event.preventDefault();
            elements.fileInput.click();
        });

        ["dragenter", "dragover"].forEach(function (eventName) {
            elements.uploadDropZone.addEventListener(eventName, function (event) {
                event.preventDefault();

                if (!isProcessing) {
                    elements.uploadDropZone.classList.add("is-dragging");
                }
            });
        });

        ["dragleave", "drop"].forEach(function (eventName) {
            elements.uploadDropZone.addEventListener(eventName, function (event) {
                event.preventDefault();
                elements.uploadDropZone.classList.remove("is-dragging");
            });
        });

        elements.uploadDropZone.addEventListener("drop", function (event) {
            if (isProcessing) {
                return;
            }

            const file = event.dataTransfer.files && event.dataTransfer.files[0];
            selectFile(file);
        });

        elements.fileInput.addEventListener("change", function () {
            const file = elements.fileInput.files && elements.fileInput.files[0];
            selectFile(file);
        });

        elements.removeFileButton.addEventListener("click", function (event) {
            event.stopPropagation();
            clearSelectedFile();
        });

        elements.uploadForm.addEventListener("submit", submitLeaveRequest);
    }

    async function checkAuthentication() {
        showInitialLoader(true);

        try {
            const response = await fetch(API.user, {
                method: "GET",
                credentials: "include",
                headers: {
                    "Accept": "application/json"
                }
            });

            if (response.status === 200) {
                const user = await response.json();
                renderDashboard(user);
                return;
            }

            if (response.status === 401) {
                renderLogin();
                return;
            }

            renderLogin("Unable to verify your session. Please sign in again.");
        } catch (error) {
            renderLogin("Unable to connect to the authentication service. Please try again.");
        } finally {
            showInitialLoader(false);
        }
    }

    function renderLogin(message) {
        elements.dashboardView.classList.add("is-hidden");
        elements.loginView.classList.remove("is-hidden");

        if (message) {
            elements.loginAlert.textContent = message;
            elements.loginAlert.classList.remove("is-hidden");
        } else {
            elements.loginAlert.textContent = "";
            elements.loginAlert.classList.add("is-hidden");
        }
    }

    function renderDashboard(user) {
        const displayName = getDisplayName(user);
        const email = getDisplayEmail(user);

        elements.loginView.classList.add("is-hidden");
        elements.dashboardView.classList.remove("is-hidden");
        elements.userName.textContent = displayName;
        elements.userEmail.textContent = email;
        elements.welcomeTitle.textContent = "Welcome, " + getWelcomeName(displayName, email);
        renderAvatar(user, displayName, email);
    }

    function renderAvatar(user, displayName, email) {
        elements.userAvatar.replaceChildren();

        const pictureUrl = user && (user.picture || user.avatarUrl || user.imageUrl);
        if (pictureUrl) {
            const image = document.createElement("img");
            image.src = pictureUrl;
            image.alt = displayName + " profile photo";
            elements.userAvatar.appendChild(image);
            elements.userAvatar.removeAttribute("aria-hidden");
            return;
        }

        elements.userAvatar.textContent = getInitials(displayName, email);
        elements.userAvatar.setAttribute("aria-hidden", "true");
    }

    function selectFile(file) {
        hideUploadAlert();

        if (!file) {
            return;
        }

        const validationMessage = validateFile(file);
        if (validationMessage) {
            clearSelectedFile();
            showUploadAlert(validationMessage, "danger");
            showToast(validationMessage, "danger");
            return;
        }

        selectedFile = file;
        elements.fileInput.value = "";
        elements.selectedFileName.textContent = file.name || "leave-request.txt";
        elements.selectedFileSize.textContent = formatFileSize(file.size);
        elements.selectedFileType.textContent = file.type || "text/plain";
        elements.selectedFilePanel.classList.remove("is-hidden");
        elements.uploadDropZone.classList.add("has-file");
    }

    function clearSelectedFile() {
        selectedFile = null;
        elements.fileInput.value = "";
        elements.selectedFileName.textContent = "No file selected";
        elements.selectedFileSize.textContent = "0 Bytes";
        elements.selectedFileType.textContent = "text/plain";
        elements.selectedFilePanel.classList.add("is-hidden");
        elements.uploadDropZone.classList.remove("has-file");
        hideUploadAlert();
    }

    function validateFile(file) {
        const fileName = (file.name || "").toLowerCase();

        if (!fileName.endsWith(".txt")) {
            return "Unsupported file type. Only .txt files are allowed.";
        }

        if (file.size > MAX_FILE_SIZE_BYTES) {
            return "File size must not exceed 5 MB.";
        }

        return "";
    }

    async function submitLeaveRequest(event) {
        event.preventDefault();

        if (isProcessing) {
            return;
        }

        hideUploadAlert();

        if (!selectedFile) {
            const message = "Please select a .txt leave request document before submitting.";
            showUploadAlert(message, "warning");
            showToast(message, "warning");
            elements.uploadDropZone.focus();
            return;
        }

        const validationMessage = validateFile(selectedFile);
        if (validationMessage) {
            showUploadAlert(validationMessage, "danger");
            showToast(validationMessage, "danger");
            return;
        }

        setProcessing(true);
        elements.resultSection.classList.add("is-hidden");

        try {
            const formData = new FormData();
            formData.append("file", selectedFile);

            const response = await fetch(API.upload, {
                method: "POST",
                body: formData,
                credentials: "include",
                headers: {
                    "Accept": "application/json"
                }
            });

            if (response.ok) {
                const result = await response.json();
                renderResult(result);
                showUploadAlert("Leave request analyzed and uploaded successfully.", "success");
                showToast("Leave request analyzed and uploaded successfully.", "success");
                return;
            }

            await handleUploadError(response);
        } catch (error) {
            const message = "Something went wrong while processing your request.";
            showUploadAlert(message, "danger");
            showToast(message, "danger");
        } finally {
            setProcessing(false);
        }
    }

    async function handleUploadError(response) {
        if (response.status === 401) {
            const message = "Your session has expired. Please sign in again.";
            renderLogin(message);
            showToast(message, "danger");
            return;
        }

        const body = await readResponseBody(response);
        const message = getFriendlyErrorMessage(response.status, body);
        showUploadAlert(message, response.status === 400 ? "warning" : "danger");
        showToast(message, response.status === 400 ? "warning" : "danger");
    }

    async function readResponseBody(response) {
        const text = await response.text();
        if (!text) {
            return {};
        }

        try {
            return JSON.parse(text);
        } catch (error) {
            return {
                message: text
            };
        }
    }

    function getFriendlyErrorMessage(status, body) {
        if (status === 400) {
            const message = sanitizeBackendMessage(body && body.message);
            return message || "Please check the selected file and try again.";
        }

        if (status === 413) {
            return "File size must not exceed 5 MB.";
        }

        if (status === 502) {
            return "Unable to upload the document to OCI Object Storage.";
        }

        if (status === 500) {
            return "Something went wrong while processing your request.";
        }

        return "Something went wrong while processing your request.";
    }

    function sanitizeBackendMessage(message) {
        if (typeof message !== "string") {
            return "";
        }

        const trimmedMessage = message.trim();
        if (!trimmedMessage) {
            return "";
        }

        const looksLikeTrace = /exception|stack trace|java\.|org\.springframework|\sat\s.+\(.+:\d+\)/i.test(trimmedMessage);
        if (looksLikeTrace || trimmedMessage.length > 220 || trimmedMessage.includes("\n")) {
            return "";
        }

        return trimmedMessage;
    }

    function renderResult(result) {
        const category = displayValue(result.leaveCategory, "Other");
        const categoryMeta = getCategoryMeta(category);

        elements.categoryBadge.className = "category-badge " + categoryMeta.className;
        elements.categoryBadge.replaceChildren(createIcon(categoryMeta.icon), document.createTextNode(category));
        elements.resultUser.textContent = displayValue(result.authenticatedUser);
        elements.resultFileName.textContent = displayValue(result.fileName);
        elements.resultFileSize.textContent = formatFileSize(result.fileSize);
        elements.resultContentType.textContent = displayValue(result.contentType);
        elements.resultReason.textContent = displayValue(result.reason);
        elements.resultTimestamp.textContent = formatTimestamp(result.uploadTimestamp);
        elements.resultObjectName.textContent = displayValue(result.objectName);
        elements.resultObjectId.textContent = displayValue(result.objectId);
        elements.resultContent.textContent = result.content || "No document content was returned.";
        renderKeywords(result.matchedKeywords);

        elements.resultSection.classList.remove("is-hidden");
        elements.resultSection.scrollIntoView({ behavior: "smooth", block: "start" });
    }

    function renderKeywords(keywords) {
        elements.matchedKeywords.replaceChildren();

        if (!Array.isArray(keywords) || keywords.length === 0) {
            const empty = document.createElement("span");
            empty.className = "empty-keywords";
            empty.textContent = "No matched keywords returned.";
            elements.matchedKeywords.appendChild(empty);
            return;
        }

        keywords.forEach(function (keyword) {
            const badge = document.createElement("span");
            badge.className = "keyword-badge";
            badge.textContent = String(keyword);
            elements.matchedKeywords.appendChild(badge);
        });
    }

    function getCategoryMeta(category) {
        const normalized = String(category || "").toLowerCase();

        if (normalized.includes("sick")) {
            return { icon: "bi-heart-pulse", className: "category-sick" };
        }

        if (normalized.includes("annual")) {
            return { icon: "bi-calendar2-week", className: "category-annual" };
        }

        if (normalized.includes("emergency")) {
            return { icon: "bi-exclamation-triangle", className: "category-emergency" };
        }

        if (normalized.includes("maternity")) {
            return { icon: "bi-people", className: "category-maternity" };
        }

        if (normalized.includes("unpaid")) {
            return { icon: "bi-wallet2", className: "category-unpaid" };
        }

        return { icon: "bi-file-earmark-text", className: "category-other" };
    }

    function createIcon(iconClass) {
        const icon = document.createElement("i");
        icon.className = "bi " + iconClass;
        icon.setAttribute("aria-hidden", "true");
        return icon;
    }

    function setProcessing(processing) {
        isProcessing = processing;
        elements.submitButton.disabled = processing;
        elements.fileInput.disabled = processing;
        elements.removeFileButton.disabled = processing;
        elements.uploadDropZone.classList.toggle("is-processing", processing);
        elements.uploadDropZone.setAttribute("aria-disabled", String(processing));
        elements.submitReady.classList.toggle("is-hidden", processing);
        elements.submitProcessing.classList.toggle("is-hidden", !processing);
    }

    function showUploadAlert(message, type) {
        elements.uploadAlert.textContent = message;
        elements.uploadAlert.className = "upload-alert is-" + type;
    }

    function hideUploadAlert() {
        elements.uploadAlert.textContent = "";
        elements.uploadAlert.className = "upload-alert is-hidden";
    }

    function showInitialLoader(show) {
        elements.initialLoader.classList.toggle("is-hidden", !show);
    }

    function showToast(message, type) {
        const toastType = type || "info";
        const toast = document.createElement("div");
        toast.className = "app-toast app-toast-" + toastType;
        toast.setAttribute("role", toastType === "danger" ? "alert" : "status");

        const icon = createIcon(getToastIcon(toastType));
        const copy = document.createElement("div");
        const title = document.createElement("strong");
        const text = document.createElement("p");
        const close = document.createElement("button");

        title.textContent = getToastTitle(toastType);
        text.textContent = message;
        close.className = "toast-close";
        close.type = "button";
        close.setAttribute("aria-label", "Dismiss notification");
        close.appendChild(createIcon("bi-x"));
        close.addEventListener("click", function () {
            dismissToast(toast);
        });

        copy.appendChild(title);
        copy.appendChild(text);
        toast.appendChild(icon);
        toast.appendChild(copy);
        toast.appendChild(close);
        elements.toastContainer.appendChild(toast);

        window.requestAnimationFrame(function () {
            toast.classList.add("is-visible");
        });

        window.setTimeout(function () {
            dismissToast(toast);
        }, 5200);
    }

    function dismissToast(toast) {
        if (!toast || toast.classList.contains("is-leaving")) {
            return;
        }

        toast.classList.add("is-leaving");
        window.setTimeout(function () {
            toast.remove();
        }, 220);
    }

    function getToastIcon(type) {
        if (type === "success") {
            return "bi-check-circle-fill";
        }

        if (type === "danger") {
            return "bi-exclamation-triangle-fill";
        }

        if (type === "warning") {
            return "bi-exclamation-circle-fill";
        }

        return "bi-info-circle-fill";
    }

    function getToastTitle(type) {
        if (type === "success") {
            return "Success";
        }

        if (type === "danger") {
            return "Action needed";
        }

        if (type === "warning") {
            return "Please check";
        }

        return "Notice";
    }

    function getDisplayName(user) {
        return displayValue(user && user.name, getDisplayEmail(user));
    }

    function getDisplayEmail(user) {
        return displayValue(user && user.email, "Authenticated user");
    }

    function getWelcomeName(displayName, email) {
        if (displayName && displayName !== "Authenticated user") {
            return displayName.split(" ")[0] || displayName;
        }

        return email;
    }

    function getInitials(displayName, email) {
        const source = displayName && displayName !== "Authenticated user" ? displayName : email;
        const cleaned = String(source || "Employee").replace(/@.*/, "").trim();
        const parts = cleaned.split(/[\s._-]+/).filter(Boolean);

        if (parts.length === 0) {
            return "HR";
        }

        return parts.slice(0, 2).map(function (part) {
            return part.charAt(0).toUpperCase();
        }).join("");
    }

    function displayValue(value, fallback) {
        if (value === null || value === undefined || value === "") {
            return fallback || DEFAULT_VALUE;
        }

        return String(value);
    }

    function formatFileSize(bytes) {
        const size = Number(bytes);

        if (!Number.isFinite(size) || size < 0) {
            return DEFAULT_VALUE;
        }

        if (size < 1024) {
            return size + " Bytes";
        }

        if (size < 1024 * 1024) {
            return formatDecimal(size / 1024) + " KB";
        }

        return formatDecimal(size / (1024 * 1024)) + " MB";
    }

    function formatDecimal(value) {
        return value >= 10 ? value.toFixed(1) : value.toFixed(2);
    }

    function formatTimestamp(value) {
        if (!value) {
            return DEFAULT_VALUE;
        }

        const date = new Date(value);
        if (Number.isNaN(date.getTime())) {
            return String(value);
        }

        return new Intl.DateTimeFormat(undefined, {
            dateStyle: "medium",
            timeStyle: "short"
        }).format(date);
    }
})();

# Intelligent Leave Request Application

A Spring Boot HR leave management application that authenticates employees with Google OAuth 2.0, accepts leave request documents, validates uploaded files, categorizes leave requests, uploads documents to OCI Object Storage, and displays the result in a polished static frontend.

## Features

- Google OAuth 2.0 authentication through Spring Security
- Static enterprise HR dashboard served by Spring Boot
- Drag-and-drop `.txt` leave request upload
- File validation for required file, supported type, empty file, and 5 MB maximum size
- Automatic leave category detection based on request content
- OCI Object Storage upload for secure document archiving
- Result panel showing category, matched keywords, authenticated user, file metadata, upload timestamp, OCI object name, and OCI object ID
- Uploaded Files section for viewing documents stored in OCI Object Storage
- Clean display names for OCI object names such as `uuid-file-name.txt` -> `file-name.txt`
- File download through the Spring Boot backend
- File deletion with confirmation and automatic list refresh
- Professional error handling for validation, authentication, upload, and server errors

## Tech Stack

- Java 17
- Spring Boot 4.1.0
- Spring MVC
- Spring Security OAuth 2.0 Client
- Oracle OCI Java SDK
- Maven
- HTML, CSS, Vanilla JavaScript
- Bootstrap 5 and Bootstrap Icons via CDN

## Project Structure

```text
src/main/java/com/agileoracles/leave_portal_app/
  config/
  controller/
  dto/
  exception/
  model/
  repository/
  service/

src/main/resources/
  application.properties
  static/
    index.html
    css/
      styles.css
    js/
      app.js
```

## Configuration

The application runs on port `8081` by default.

Required environment variables:

```properties
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret
OCI_REGION=us-ashburn-1
OCI_BUCKET_NAME=your-oci-bucket-name
OCI_CONFIG_FILE=C:/Users/your-user/.oci/config
OCI_PROFILE=DEFAULT
```

The project supports loading these values from a local `.env` file through `spring.config.import=optional:file:.env[.properties]`.

Do not commit real Google OAuth credentials or OCI credentials.

## Run Locally

Start the application:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Open the frontend:

```text
http://localhost:8081/
```

## Authentication

The login button redirects to:

```text
/oauth2/authorization/google
```

The frontend checks the current session on page load using:

```text
GET /api/auth/user
```

Logout navigates to:

```text
/logout
```

Authentication is managed by Spring Security and the existing browser session cookie. The frontend does not store authentication data in `localStorage` and does not expose client secrets.

## API Endpoints

Current authenticated user:

```http
GET /api/auth/user
```

Leave request upload:

```http
POST /api/leave-requests/upload
Content-Type: multipart/form-data
```

Multipart field:

```text
file
```

Successful response example:

```json
{
  "authenticatedUser": "user@gmail.com",
  "fileName": "sick-leave.txt",
  "fileSize": 74,
  "contentType": "text/plain",
  "content": "I visited the doctor because I have a fever.",
  "leaveCategory": "Sick Leave",
  "matchedKeywords": ["doctor", "fever"],
  "reason": "Matched Sick Leave keywords.",
  "uploadTimestamp": "2026-08-08T21:27:45+04:00",
  "objectName": "sick-leave.txt",
  "objectId": "39997c10-0953-4480-85f4-6777cf7e8c55"
}
```

List uploaded files:

```http
GET /api/leave-requests/files
```

Example response:

```json
[
  "aljolanda/leave-requests/14e02daa-101c-4409-b93f-829130551ed2-test-leave.txt",
  "aljolanda/leave-requests/43232287-7ff7-4ece-877e-f3ae557529e2-sick-leave.txt"
]
```

The frontend displays readable names such as `test-leave.txt` and keeps the full object name internally for backend calls.

Download uploaded file:

```http
GET /api/leave-requests/download?objectName={encodedObjectName}
```

Delete uploaded file:

```http
DELETE /api/leave-requests/files?objectName={encodedObjectName}
```

The frontend URL-encodes the full OCI object name with `encodeURIComponent(objectName)` before calling download or delete.

## Frontend Behavior

- Unauthenticated users see a professional Google sign-in screen.
- Authenticated users see the HR dashboard and upload workflow.
- The upload form accepts `.txt` files only.
- Maximum upload size is 5 MB.
- Upload uses `FormData` and browser-managed multipart boundaries.
- Fetch requests use relative URLs and `credentials: "include"`.
- Backend validation and upload errors are shown as user-friendly alerts and toast notifications.
- Uploaded files load automatically after login.
- Uploaded files can be refreshed without reloading the browser page.
- File downloads are triggered in the browser using the clean readable file name.
- File deletion requires confirmation before calling the backend.
- The uploaded-files list refreshes automatically after successful upload or delete.

## Error Handling

- `400`: Shows validation messages such as empty file, missing file field, or unsupported file type.
- `401`: Shows session expired messaging and a Google sign-in action.
- `413`: Shows `File size must not exceed 5 MB.`
- `500`: Shows a generic processing error.
- `502`: Shows an OCI Object Storage upload error.
- File listing failures show `Unable to load uploaded files.` with a retry action.
- Download failures show `Unable to download the file.`
- Delete failures show `Unable to delete the file.`

Raw stack traces are not displayed in the frontend.

## Test

Run the test suite:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

Build without running tests:

```powershell
.\mvnw.cmd -DskipTests package
```

If JPA persistence is enabled, make sure the datasource URL and dialect are configured before running the full Spring Boot context test.

## Demo Checklist

- Open `http://localhost:8081/` and confirm the frontend loads.
- Sign in with Google.
- Confirm the authenticated user appears in the header.
- Upload a valid `.txt` leave request document.
- Confirm the leave category appears in the result panel.
- Confirm matched keywords appear as badges.
- Confirm the OCI Object ID appears.
- Confirm Uploaded Files loads after login.
- Confirm uploaded file names are shown in readable form without the UUID prefix.
- Click Refresh and confirm the file list reloads without a full browser refresh.
- Download a file and confirm it uses the clean file name.
- Delete a file, cancel once, then confirm deletion and verify the list refreshes.
- Upload a new `.txt` file and confirm it appears in Uploaded Files automatically.
- Try an unsupported file type and confirm validation messaging.
- Confirm unauthenticated users cannot call protected `/api/**` endpoints.
- Resize the browser or use mobile view to confirm the responsive layout.

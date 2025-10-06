# Quick Test Script for Job Platform
# This script helps test the API endpoints and verify functionality

$baseUrl = "http://localhost:7070/api"

# Function to display results nicely
function Show-Result {
    param($Title, $Response, $StatusCode)
    Write-Host "`n=== $Title ===" -ForegroundColor Cyan
    if ($StatusCode) {
        Write-Host "Status Code: $StatusCode" -ForegroundColor Yellow
    }
    if ($Response) {
        $Response | ConvertTo-Json -Depth 5 | Write-Host
    }
}

# Function to handle errors
function Invoke-SafeRequest {
    param($Uri, $Method, $Body, $Headers)
    try {
        $params = @{
            Uri = $Uri
            Method = $Method
            ContentType = "application/json"
        }
        if ($Body) { $params.Body = $Body }
        if ($Headers) { $params.Headers = $Headers }
        
        $response = Invoke-RestMethod @params
        return @{ Success = $true; Data = $response }
    }
    catch {
        $errorDetail = $_.ErrorDetails.Message | ConvertFrom-Json -ErrorAction SilentlyContinue
        return @{ 
            Success = $false
            Error = $errorDetail
            StatusCode = $_.Exception.Response.StatusCode.Value__
        }
    }
}

Write-Host @"

╔═══════════════════════════════════════════════╗
║   Job Platform API Test Script                ║
║   Testing Backend on $baseUrl                 ║
╚═══════════════════════════════════════════════╝

"@ -ForegroundColor Green

# Step 1: Register Employer
Write-Host "`n[1/6] Registering Employer (jane@test.com)..." -ForegroundColor Yellow
$employerData = @{
    name = "Jane Doe"
    email = "jane@test.com"
    password = "password123"
    role = "EMPLOYER"
} | ConvertTo-Json

$employerResult = Invoke-SafeRequest -Uri "$baseUrl/auth/register" -Method POST -Body $employerData
if ($employerResult.Success) {
    Show-Result "Employer Registered" $employerResult.Data
    $employerToken = $employerResult.Data.token
    $employerId = $employerResult.Data.user.userId
} else {
    Write-Host "Note: Employer might already exist" -ForegroundColor DarkYellow
    Show-Result "Registration Error" $employerResult.Error $employerResult.StatusCode
}

# Step 2: Login Employer (if registration failed)
if (-not $employerToken) {
    Write-Host "`n[2/6] Logging in Employer..." -ForegroundColor Yellow
    $loginData = @{
        email = "jane@test.com"
        password = "password123"
    } | ConvertTo-Json
    
    $loginResult = Invoke-SafeRequest -Uri "$baseUrl/auth/login" -Method POST -Body $loginData
    if ($loginResult.Success) {
        Show-Result "Employer Logged In" $loginResult.Data
        $employerToken = $loginResult.Data.token
        $employerId = $loginResult.Data.user.userId
    } else {
        Write-Host "ERROR: Could not login employer" -ForegroundColor Red
        Show-Result "Login Error" $loginResult.Error $loginResult.StatusCode
        exit
    }
} else {
    Write-Host "`n[2/6] Skipping login (already have token)" -ForegroundColor DarkGray
}

# Step 3: Create a Job
Write-Host "`n[3/6] Creating a Test Job..." -ForegroundColor Yellow
$jobData = @{
    title = "Senior Software Engineer"
    description = "We are looking for an experienced software engineer to join our team."
    pay = 85000.00
    location = "San Francisco, CA"
    category = "Technology"
} | ConvertTo-Json

$headers = @{ Authorization = "Bearer $employerToken" }
$createJobResult = Invoke-SafeRequest -Uri "$baseUrl/jobs" -Method POST -Body $jobData -Headers $headers
if ($createJobResult.Success) {
    Show-Result "Job Created" $createJobResult.Data
    $jobId = $createJobResult.Data.id
} else {
    Show-Result "Job Creation Error" $createJobResult.Error $createJobResult.StatusCode
}

# Step 4: Get All Jobs
Write-Host "`n[4/6] Fetching All Jobs..." -ForegroundColor Yellow
$allJobsResult = Invoke-SafeRequest -Uri "$baseUrl/jobs" -Method GET
if ($allJobsResult.Success) {
    Show-Result "All Jobs (Count: $($allJobsResult.Data.Count))" $allJobsResult.Data
} else {
    Show-Result "Fetch All Jobs Error" $allJobsResult.Error $allJobsResult.StatusCode
}

# Step 5: Get Employer's Jobs
Write-Host "`n[5/6] Fetching Employer's Jobs..." -ForegroundColor Yellow
$employerJobsResult = Invoke-SafeRequest -Uri "$baseUrl/users/$employerId/jobs" -Method GET -Headers $headers
if ($employerJobsResult.Success) {
    Show-Result "Employer's Jobs (Count: $($employerJobsResult.Data.Count))" $employerJobsResult.Data
} else {
    Show-Result "Fetch Employer Jobs Error" $employerJobsResult.Error $employerJobsResult.StatusCode
}

# Step 6: Get Job by ID (if we created one)
if ($jobId) {
    Write-Host "`n[6/6] Fetching Job by ID ($jobId)..." -ForegroundColor Yellow
    $jobDetailResult = Invoke-SafeRequest -Uri "$baseUrl/jobs/$jobId" -Method GET
    if ($jobDetailResult.Success) {
        Show-Result "Job Details" $jobDetailResult.Data
    } else {
        Show-Result "Fetch Job Detail Error" $jobDetailResult.Error $jobDetailResult.StatusCode
    }
} else {
    Write-Host "`n[6/6] Skipping job detail fetch (no job created)" -ForegroundColor DarkGray
}

# Summary
Write-Host @"

╔═══════════════════════════════════════════════╗
║   Test Complete                                ║
╚═══════════════════════════════════════════════╝

"@ -ForegroundColor Green

Write-Host "Summary:" -ForegroundColor Cyan
Write-Host "  - Employer Token: " -NoNewline; Write-Host $employerToken -ForegroundColor Yellow
Write-Host "  - Employer ID: " -NoNewline; Write-Host $employerId -ForegroundColor Yellow
if ($jobId) {
    Write-Host "  - Created Job ID: " -NoNewline; Write-Host $jobId -ForegroundColor Yellow
}

Write-Host "`nNext Steps:" -ForegroundColor Cyan
Write-Host "  1. Check if backend console shows SQL queries with JOIN FETCH"
Write-Host "  2. Open frontend: http://localhost:3000"
Write-Host "  3. Login with: jane@test.com / password123"
Write-Host "  4. Verify jobs appear in Employer Dashboard"
Write-Host "`nIf errors occurred, check e:\javalin\DEBUGGING_GUIDE.md" -ForegroundColor Yellow

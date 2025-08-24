package auca.ac.rw.onlineJobPortal.controller;

import auca.ac.rw.onlineJobPortal.model.ApplicationDetailsDTO;
import auca.ac.rw.onlineJobPortal.model.ApplicationStatus;
import auca.ac.rw.onlineJobPortal.model.Category;
import auca.ac.rw.onlineJobPortal.model.EmploymentType;
import auca.ac.rw.onlineJobPortal.model.Job;
import auca.ac.rw.onlineJobPortal.model.JobDTO;
import auca.ac.rw.onlineJobPortal.model.LocationEnum;
import auca.ac.rw.onlineJobPortal.model.RecruiterProfile;
import auca.ac.rw.onlineJobPortal.model.RecruiterProfileUpdateDTO;
import auca.ac.rw.onlineJobPortal.model.BasicProfileDTO;
import auca.ac.rw.onlineJobPortal.model.User;
import auca.ac.rw.onlineJobPortal.repository.ApplicationRepository;
import auca.ac.rw.onlineJobPortal.service.MessageTemplateService;
import auca.ac.rw.onlineJobPortal.service.ApplicationService;
import auca.ac.rw.onlineJobPortal.service.CategoryService;
import auca.ac.rw.onlineJobPortal.service.JobService;
import auca.ac.rw.onlineJobPortal.service.RecruiterProfileService;
import auca.ac.rw.onlineJobPortal.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/recruiter")
public class RecruiterController {

    @Autowired
    private JobService jobService;

    @Autowired
    private ApplicationRepository applicationRepository;

      @Autowired
    private RecruiterProfileService recruiterProfileService;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    

    @Autowired
    private MessageTemplateService messageTemplateService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private auca.ac.rw.onlineJobPortal.repository.RecruiterProfileRepository recruiterProfileRepository;

    @Autowired
    private auca.ac.rw.onlineJobPortal.util.JwtUtil jwtUtil;


    @PostMapping(value = "/recruiter_profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveRecruiterProfile(
            @RequestPart("profile") RecruiterProfileUpdateDTO profileDto,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);

            Optional<User> userOpt = userService.findByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            User user = userOpt.get();

            // Update basic user fields if provided
            BasicProfileDTO basic = profileDto.getProfile();
            if (basic != null) {
                if (basic.getFirstName() != null) user.setFirstName(basic.getFirstName());
                if (basic.getLastName() != null) user.setLastName(basic.getLastName());
                if (basic.getPhoneNumber() != null) user.setPhoneNumber(basic.getPhoneNumber());
                userService.saveUser(user);
            }

            // Upsert recruiter profile for this user
            RecruiterProfile rp = recruiterProfileRepository.findByUser_Username(username)
                    .orElseGet(RecruiterProfile::new);
            rp.setUser(user);
            if (profileDto.getCompanyName() != null) rp.setCompanyName(profileDto.getCompanyName());
            if (profileDto.getDescription() != null) rp.setCompanyDescription(profileDto.getDescription());
            if (profileDto.getWebsite() != null) rp.setWebsite(profileDto.getWebsite());

            recruiterProfileService.saveProfile(rp);

            HashMap<String, Object> response = new HashMap<>();
            response.put("message", "Recruiter profile saved successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to save recruiter profile: " + e.getMessage());
        }
    }

    @GetMapping("/recruiter_profile/me")
    public ResponseEntity<?> getLoggedInUserProfile(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);

        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        User user = userOpt.get();
        Optional<RecruiterProfile> profileOpt = recruiterProfileService.getProfileByUsername(username);

        HashMap<String, Object> response = new HashMap<>();
        response.put("firstName", user.getFirstName());
        response.put("lastName", user.getLastName());
        response.put("username", user.getUsername());
        response.put("phoneNumber", user.getPhoneNumber());

        profileOpt.ifPresent(p -> {
            response.put("companyName", p.getCompanyName());
            response.put("description", p.getCompanyDescription());
            response.put("website", p.getWebsite());
        });

        return ResponseEntity.ok(response);
    }


//     @GetMapping("/recruiter_profile/me")
// public ResponseEntity<?> getLoggedInUserProfile(@AuthenticationPrincipal UserDetails userDetails) {
//     if (userDetails == null) {
//         return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
//     }

//     String username = userDetails.getUsername(); // Fetch the username (or email) from the authenticated user
//     Optional<RecruiterProfile> profile = recruiterProfileService.getProfileByUsername(username);

//     if (profile.isPresent()) {
//         // Get the user object from the profile
//         User user = profile.get().getUser();
//         // Create a response with only the necessary fields from the User
//         Map<String, Object> response = new HashMap<>();
//         response.put("firstName", user.getFirstName());
//         response.put("lastName", user.getLastName());
//         response.put("email", user.getUsername());
//         response.put("phoneNumber", user.getPhoneNumber());

//         return ResponseEntity.ok(response); // Return the data in the response body
//     }

//     return ResponseEntity.notFound().build(); // If no profile is found, return 404
// }

    
//Save Job that works!!
    // @PostMapping("/jobs")
    // public ResponseEntity<String> postJob(@RequestBody Job job) {
    //     System.out.println("Received job: " + job);
    //     jobService.saveJob(job);
    //     return ResponseEntity.ok("Job posted successfully");
    // }

    //otherrr
//     @PostMapping("/jobs")
// public ResponseEntity<String> postJob(@RequestBody Map<String, Object> jobData) {
//     try {
//         // Extract recruiterId (UUID as String) from jobData
//         String recruiterIdString = (String) jobData.get("recruiter");
//         if (recruiterIdString == null || recruiterIdString.isEmpty()) {
//             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Recruiter ID is missing.");
//         }

//         // Convert recruiterIdString to UUID
//         UUID recruiterId;
//         try {
//             recruiterId = UUID.fromString(recruiterIdString);
//         } catch (IllegalArgumentException e) {
//             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Recruiter ID format.");
//         }

//         // Find the recruiter in the database
//         Optional<User> recruiterOptional = userService.findById(recruiterId);
//         if (!recruiterOptional.isPresent()) {
//             return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recruiter not found.");
//         }

//         User recruiter = recruiterOptional.get();

//         // Create a new Job object
//         Job job = new Job();
//         job.setTitle((String) jobData.get("title"));
//         job.setEmploymentType(EmploymentType.valueOf((String) jobData.get("employmentType")));
//         job.setLocation(LocationEnum.valueOf((String) jobData.get("location")));
//         job.setDescription((String) jobData.get("description"));
//         job.setRequirements((String) jobData.get("requirements"));
//         // job.setMinSalary((Double) jobData.get("minSalary"));
//         // job.setMaxSalary((Double) jobData.get("maxSalary"));
//         job.setPostedDate(new Date()); // Set current date
//         job.setApplicationDeadline(new Date((Long) jobData.get("applicationDeadline")));
//         job.setRecruiter(recruiter);

//         // Save the job
//         jobService.saveJob(job);

//         return ResponseEntity.ok("Job posted successfully.");
//     } catch (Exception e) {
//         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                 .body("An error occurred while saving the job: " + e.getMessage());
//     }
// }


@PostMapping("/jobs")
public ResponseEntity<String> postJob(@RequestBody Map<String, Object> jobData) {
    try {
        // Logging incoming data
        System.out.println("Received job data: " + jobData);

        // Extract recruiterId and validate
        String recruiterIdString = (String) jobData.get("recruiter");
        if (recruiterIdString == null || recruiterIdString.isEmpty()) {
            System.out.println("Recruiter ID is missing.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Recruiter ID is missing.");
        }

        String categoryId = (String) jobData.get("categoryId");
        Category category = categoryService.findById(UUID.fromString(categoryId))
                .orElseThrow(() -> new IllegalArgumentException("Invalid category ID."));

        // Convert recruiterIdString to UUID
        UUID recruiterId;
        try {
            recruiterId = UUID.fromString(recruiterIdString);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid Recruiter ID format: " + recruiterIdString);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Recruiter ID format.");
        }

        // Find the recruiter
        Optional<User> recruiterOptional = userService.findById(recruiterId);
        if (!recruiterOptional.isPresent()) {
            System.out.println("Recruiter not found: " + recruiterId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recruiter not found.");
        }

        User recruiter = recruiterOptional.get();

        // Create Job
        Job job = new Job();
        job.setTitle((String) jobData.get("title"));
        job.setEmploymentType(EmploymentType.valueOf((String) jobData.get("employmentType")));
        job.setLocation(LocationEnum.valueOf((String) jobData.get("location")));
        job.setDescription((String) jobData.get("description"));
        job.setRequirements((String) jobData.get("requirements"));
//        job.setMinSalary((Double) jobData.get("minSalary"));
//        job.setMaxSalary((Double) jobData.get("maxSalary"));
        Object minSalaryObj = jobData.get("minSalary");
        Object maxSalaryObj = jobData.get("maxSalary");

        double minSalary = minSalaryObj instanceof Number
                ? ((Number) minSalaryObj).doubleValue()
                : Double.parseDouble(minSalaryObj.toString());

        double maxSalary = maxSalaryObj instanceof Number
                ? ((Number) maxSalaryObj).doubleValue()
                : Double.parseDouble(maxSalaryObj.toString());

        job.setMinSalary(minSalary);
        job.setMaxSalary(maxSalary);

        job.setPostedDate(new Date()); // Set current date
        job.setApplicationDeadline(new Date((Long) jobData.get("applicationDeadline")));
        job.setRecruiter(recruiter);
        job.setCategory(category);

        System.out.println("Prepared job: " + job);

        // Save Job
        jobService.saveJob(job);
        return ResponseEntity.ok("Job posted successfully.");
    } catch (Exception e) {
        e.printStackTrace(); // Print stack trace for debugging
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An error occurred while saving the job: " + e.getMessage());
    }
}





    

//     @PostMapping("/jobs")
// public ResponseEntity<String> postJob(
//         @RequestBody Job job,
//         @RequestHeader("Authorization") String authHeader) {

//     if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//         return ResponseEntity.status(401).body("Missing or invalid Authorization header");
//     }

//     // Extract token from Authorization header
//     String token = authHeader.substring(7); // Remove "Bearer " prefix
//     String username = jwtUtil.extractUsername(token); // Extract username from token

//     // Validate the token
//     if (!jwtUtil.isTokenValid(token, username)) {
//         return ResponseEntity.status(401).body("Invalid or expired token");
//     }

//     // Find the user by username
//     Optional<User> user = userService.findByUsername(username);
//     if (user.isEmpty()) {
//         return ResponseEntity.status(404).body("User not found");
//     }

//     // Check user role (if specific role authorization is needed)
//     String role = user.get().getRole().toString(); // Assuming role is a field in User

//     // If role-specific access is required
//     if (!role.equals("jobrecruiter")) { // Example: only job recruiters can post jobs
//         return ResponseEntity.status(403).body("Access denied: insufficient permissions");
//     }

//     // Save the job
//     jobService.saveJob(job);
//     return ResponseEntity.ok("Job posted successfully");
// }

// @PostMapping("/jobs")
// public ResponseEntity<String> postJob(
//         @RequestBody Job job,
//         @RequestHeader("Authorization") String authHeader) {

//     if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//         return ResponseEntity.status(401).body("Missing or invalid Authorization header");
//     }

//     // Extract token from Authorization header
//     String token = authHeader.substring(7); // Remove "Bearer " prefix
//     String username = jwtUtil.extractUsername(token); // Extract username from token

//     //Validate the token
//     if (!jwtUtil.isTokenValid(token, username)) {
//         return ResponseEntity.status(401).body("Invalid or expired token");
//     }

//     // Find the user by username
//     Optional<User> user = userService.findByUsername(username);
//     if (user.isEmpty()) {
//         return ResponseEntity.status(404).body("User not found");
//     }

//     // Check user role (if specific role authorization is needed)
//     String role = user.get().getRole().toString(); // Assuming role is a field in User

//     // If role-specific access is required
//     if (!role.equals("jobrecruiter")) { // Example: only job recruiters can post jobs
//         return ResponseEntity.status(403).body("Access denied: insufficient permissions");
//     }

//     // Save the job
//     jobService.saveJob(job);
//     return ResponseEntity.ok("Job posted successfully");
// }

    

    // @GetMapping("/applications/{jobId}")
    // public ResponseEntity<List<Application>> viewApplications(@PathVariable UUID jobId) {
    //     return ResponseEntity.ok(applicationService.getApplicationsByJob(jobId));
    // }

    // @PutMapping("/applications/{applicationId}/update")
    // public ResponseEntity<String> updateApplicationStatus(@PathVariable UUID applicationId, @RequestParam String status) {
    //     // Logic to update application status here
    //     return ResponseEntity.ok("Application status updated");
    // }

//     @GetMapping("/getjobs")
// public ResponseEntity<?> getJobsByRecruiter(@RequestParam UUID recruiterId) {
//     // Validate recruiter existence
//     Optional<User> recruiter = userService.findById(recruiterId);
//     if (recruiter.isEmpty()) {
//         return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recruiter not found");
//     }

//     // Fetch jobs by recruiter
//     List<Job> jobs = jobService.getJobsByRecruiter(recruiterId);

//     // Return the list of jobs
//     return ResponseEntity.ok(jobs);
// }

// @GetMapping("/getjobs")
// public ResponseEntity<List<JobDTO>> getJobsByRecruiter(@RequestParam UUID recruiterId) {
//     List<Job> jobs = jobService.getJobsByRecruiter(recruiterId);
//     System.out.println("Fetched jobs: " + jobs);
//     List<JobDTO> jobDTOs = jobs.stream()
//         .map(job -> new JobDTO(job.getJobId(), job.getTitle(), job.getDescription(), job.getLocation(), job.getEmploymentType()
//         ,job.getPostedDate(),job.getApplicationDeadline(),job.getRequirements()))
//         .collect(Collectors.toList());
//     return ResponseEntity.ok(jobDTOs);
// }

@GetMapping("/getjobs")
public ResponseEntity<List<JobDTO>> getJobsByRecruiter(@RequestParam UUID recruiterId) {
    List<Job> jobs = jobService.getJobsByRecruiter(recruiterId);

    // Log to confirm job data from service
    System.out.println("Fetched jobs from service: " + jobs);

    List<JobDTO> jobDTOs = jobs.stream()
        .map(job -> new JobDTO(
            job.getJobId(), 
            job.getTitle(), 
            job.getDescription(), 
            job.getLocation(),
            job.getEmploymentType(), 
            job.getPostedDate(), 
            job.getApplicationDeadline(), 
            job.getRequirements(),
            job.getMinSalary(), 
            job.getMaxSalary())) // Ensure minSalary and maxSalary are included
        .collect(Collectors.toList());

    // Log to confirm jobDTO data
    System.out.println("Mapped JobDTOs: " + jobDTOs);

    return ResponseEntity.ok(jobDTOs);
}


 @GetMapping("/applications")
    public ResponseEntity<List<ApplicationDetailsDTO>> getApplications(@RequestParam UUID recruiterId) {
        // Build DTOs via repository projection method if available, otherwise map manually
        List<ApplicationDetailsDTO> applications = applicationRepository.findApplicationsByRecruiterId(recruiterId);
        return ResponseEntity.ok(applications);
    }


    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<String> updateApplicationStatus(
            @PathVariable UUID applicationId,
            @RequestBody Map<String, String> request) {

        String newStatus = request.get("status");
        if (newStatus == null || newStatus.isEmpty()) {
            return ResponseEntity.badRequest().body("Status is required");
        }

        try {
            applicationService.updateApplicationStatus(applicationId, ApplicationStatus.valueOf(newStatus));
            return ResponseEntity.ok("Application status updated successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status value");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating application status");
        }
    }

    @PostMapping("/message-templates")
    public ResponseEntity<?> upsertMessageTemplate(@RequestBody Map<String, String> request) {
        try {
            String recruiterIdStr = request.get("recruiterId");
            String statusStr = request.get("status");
            String subject = request.get("subject");
            String content = request.get("content");

            if (recruiterIdStr == null || statusStr == null || subject == null || content == null) {
                return ResponseEntity.badRequest().body("Missing fields");
            }

            UUID recruiterId = UUID.fromString(recruiterIdStr);
            Optional<User> recruiterOpt = userService.findById(recruiterId);
            if (recruiterOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recruiter not found");
            }

            ApplicationStatus status = ApplicationStatus.valueOf(statusStr);
            return ResponseEntity.ok(messageTemplateService.upsertTemplate(recruiterOpt.get(), status, subject, content));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error saving template");
        }
    }

    @GetMapping("/message-templates")
    public ResponseEntity<?> getMessageTemplate(@RequestParam UUID recruiterId, @RequestParam String status) {
        Optional<User> recruiterOpt = userService.findById(recruiterId);
        if (recruiterOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recruiter not found");
        }
        ApplicationStatus st;
        try {
            st = ApplicationStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status value");
        }
        return messageTemplateService.getTemplateFor(recruiterOpt.get(), st)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok().build());
    }


}



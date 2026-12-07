package com.egg.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    @GetMapping(value = "/home", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> home() {
        return ResponseEntity.ok(new ClassPathResource("static/home.html"));
    }

    @GetMapping(value = "/student-login", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> studentLogin() {
        return ResponseEntity.ok(new ClassPathResource("static/student-login.html"));
    }

    @GetMapping(value = "/student-register", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> studentRegister() {
        return ResponseEntity.ok(new ClassPathResource("static/student-register.html"));
    }

    @GetMapping(value = "/admin-login", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> adminLogin() {
        return ResponseEntity.ok(new ClassPathResource("static/admin-login.html"));
    }

    @GetMapping(value = "/student-home", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> studentHome() {
        return ResponseEntity.ok(new ClassPathResource("static/student-home.html"));
    }

    @GetMapping(value = "/my-listings", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> myListings() {
        return ResponseEntity.ok(new ClassPathResource("static/my-listings.html"));
    }

    @GetMapping("/my-listings.html")
    public String redirectMyListingsHtml() {
        return "redirect:/my-listings";
    }

    @GetMapping(value = "/schedule-meeting", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> scheduleMeeting() {
        return ResponseEntity.ok(new ClassPathResource("static/schedule-meeting.html"));
    }

    @GetMapping("/schedule-meeting.html")
    public String redirectScheduleMeetingHtml() {
        return "redirect:/schedule-meeting";
    }

    @GetMapping(value = "/reschedule-meeting", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> rescheduleMeeting() {
        return ResponseEntity.ok(new ClassPathResource("static/reschedule-meeting.html"));
    }

    @GetMapping(value = "/student-profile", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> studentProfile() {
        return ResponseEntity.ok(new ClassPathResource("static/student-profile.html"));
    }

    @GetMapping(value = "/student-edit-profile", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> studentEditProfile() {
        return ResponseEntity.ok(new ClassPathResource("static/student-edit-profile.html"));
    }

    @GetMapping(value = "/sell-book", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> sellBook() {
        return ResponseEntity.ok(new ClassPathResource("static/sell-book.html"));
    }

    @GetMapping("/sell-book.html")
    public String redirectSellBookHtml() {
        return "redirect:/sell-book";
    }

    @GetMapping(value = "/view-transaction", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody 
    public ResponseEntity<Resource> viewTransaction() {
        return ResponseEntity.ok(new ClassPathResource("static/view-transaction.html"));
    }

    @GetMapping(value = "/student-dispute", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> studentDispute() {
        return ResponseEntity.ok(new ClassPathResource("static/student-dispute.html"));
    }

    @GetMapping("/student-dispute.html")
    public String redirectStudentDisputeHtml() {
        return "redirect:/student-dispute";
    }

    @GetMapping("/view-transaction.html")
    public String redirectViewTransactionHtml() {
        return "redirect:/view-transaction";
    }

     @GetMapping(value = "/discover", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> discover() {
        return ResponseEntity.ok(new ClassPathResource("static/discover.html"));
    }

    @GetMapping("/discover.html")
    public String redirectDiscoverHtml() {
        return "redirect:/discover";
    }

    @GetMapping(value = "/book-details", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> bookDetails() {
        return ResponseEntity.ok(new ClassPathResource("static/book-details.html"));
    }

    @GetMapping("/book-details.html")
    public String redirectBookDetailsHtml() {
        return "redirect:/book-details";
    }

    @GetMapping(value = "/admin-home", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> adminHome() {
        return ResponseEntity.ok(new ClassPathResource("static/admin-home.html"));
    }

    @GetMapping(value = "/admin-reports", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> adminReports() {
        return ResponseEntity.ok(new ClassPathResource("static/admin-reports.html"));
    }

    @GetMapping(value = "/admin-delete-student", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> adminDeleteStudent() {
        return ResponseEntity.ok(new ClassPathResource("static/admin-delete-student.html"));
    }

    @GetMapping(value = "/admin-disputes", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> adminDisputes() {
        return ResponseEntity.ok(new ClassPathResource("static/admin-disputes.html"));
    }

    @GetMapping("/login")
    public String redirectLogin() {
        return "redirect:/student-login";
    }

    @GetMapping("/home.html")
    public String redirectHomeHtml() {
        return "redirect:/home";
    }

    @GetMapping("/login.html")
    public String redirectLoginHtml() {
        return "redirect:/student-login";
    }

    @GetMapping("/student-login.html")
    public String redirectStudentLoginHtml() {
        return "redirect:/student-login";
    }

    @GetMapping("/student-register.html")
    public String redirectStudentRegisterHtml() {
        return "redirect:/student-register";
    }

    @GetMapping("/admin-login.html")
    public String redirectAdminLoginHtml() {
        return "redirect:/admin-login";
    }

    @GetMapping("/student-home.html")
    public String redirectStudentHomeHtml() {
        return "redirect:/student-home";
    }

    @GetMapping("/student-profile.html")
    public String redirectStudentProfileHtml() {
        return "redirect:/student-profile";
    }

    @GetMapping("/student-edit-profile.html")
    public String redirectStudentEditProfileHtml() {
        return "redirect:/student-edit-profile";
    }

    @GetMapping("/admin-home.html")
    public String redirectAdminHomeHtml() {
        return "redirect:/admin-home";
    }

    @GetMapping("/admin-reports.html")
    public String redirectAdminReportsHtml() {
        return "redirect:/admin-reports";
    }

    @GetMapping("/admin-delete-student.html")
    public String redirectAdminDeleteStudentHtml() {
        return "redirect:/admin-delete-student";
    }

    @GetMapping("/admin-disputes.html")
    public String redirectAdminDisputesHtml() {
        return "redirect:/admin-disputes";
    }
}

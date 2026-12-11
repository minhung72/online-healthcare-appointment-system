
package com.example.datlichkhambenh.controllers;

import java.util.List;
import java.time.LocalDate;


import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.entities.Faculty;
import com.example.datlichkhambenh.entities.Role;
import com.example.datlichkhambenh.entities.Appointment;
import com.example.datlichkhambenh.repositories.AccountRepository;
import com.example.datlichkhambenh.repositories.AppointmentRepository;
import com.example.datlichkhambenh.repositories.FacultyRepository;
import com.example.datlichkhambenh.repositories.RoleRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AccountRepository accountRepository;
    private final FacultyRepository facultyRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppointmentRepository appointmentRepository;

    public AdminController(
            AccountRepository accountRepository,
            FacultyRepository facultyRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AppointmentRepository appointmentRepository) {

        this.accountRepository = accountRepository;
        this.facultyRepository = facultyRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.appointmentRepository = appointmentRepository;
    }

    // Kiểm tra tài khoản hiện tại có phải Admin không
    private boolean isAdmin(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return false;
        }

        Account account = accountRepository
                .findByEmail(authentication.getName())
                .orElse(null);

        return account != null
                && account.getRole() != null
                && "Admin".equals(account.getRole().getName());
    }

    // Hiển thị danh sách tài khoản
    @GetMapping("/accounts")
    public String accounts(
            Authentication authentication,
            Model model) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        List<Account> accounts = accountRepository.findAll();
        model.addAttribute("accounts", accounts);

        return "admin-accounts";
    }
    

    // Hiển thị danh sách bệnh nhân
    @GetMapping("/patients")
    public String patients(
            Authentication authentication,
            Model model) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        model.addAttribute(
                "patients",
                accountRepository.findByRole_Name("Patient"));

        return "admin-patients";
    }


    // Hiển thị danh sách chuyên khoa
    @GetMapping("/faculties")
    public String faculties(
            Authentication authentication,
            Model model) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        model.addAttribute("faculties", facultyRepository.findAll());

        return "admin-faculties";
    }

    // Hiển thị form tạo chuyên khoa
    @GetMapping("/faculties/create")
    public String showCreateFacultyForm(
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        return "admin-faculty-form";
    }

    // Hiển thị form tạo bác sĩ
    @GetMapping("/doctors/create")
    public String showCreateDoctorForm(
            Authentication authentication,
            Model model) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        model.addAttribute("faculties", facultyRepository.findAll());

        return "admin-doctor-form";
    }

    // Tạo tài khoản bác sĩ
    @PostMapping("/doctors/create")
    public String createDoctor(
            Authentication authentication,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam Integer facultyId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        if (fullName.isEmpty() || fullName.length() > 100) {
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage",
                    "Họ tên không được để trống hoặc vượt quá 100 ký tự.");
            return "admin-doctor-form";
        }

        if (email.isEmpty()
                || email.length() > 100
                || !email.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage", "Email không hợp lệ.");
            return "admin-doctor-form";
        }

        if (password.length() < 6 || password.length() > 72) {
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage",
                    "Mật khẩu phải có từ 6 đến 72 ký tự.");
            return "admin-doctor-form";
        }

        if (accountRepository.existsByEmail(email)) {
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage",
                    "Email này đã được sử dụng. Vui lòng nhập email khác.");
            return "admin-doctor-form";
        }

        Faculty faculty = facultyRepository
                .findById(facultyId)
                .orElse(null);

        if (faculty == null) {
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage",
                    "Chuyên khoa không tồn tại. Vui lòng chọn lại.");
            return "admin-doctor-form";
        }

        Role doctorRole = roleRepository
                .findByName("Doctor")
                .orElse(null);

        if (doctorRole == null) {
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage",
                    "Không tìm thấy vai trò Doctor trong database.");
            return "admin-doctor-form";
        }

        Account doctor = new Account();
        doctor.setFullName(fullName);
        doctor.setEmail(email);
        doctor.setPassword(passwordEncoder.encode(password));
        doctor.setRole(doctorRole);
        doctor.setFaculty(faculty);

        accountRepository.save(doctor);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Tạo tài khoản bác sĩ thành công!");

        return "redirect:/admin/accounts";
    }

    // Tạo chuyên khoa
    @PostMapping("/faculties/create")
    public String createFaculty(
            Authentication authentication,
            @RequestParam String name,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        String facultyName = name == null ? "" : name.trim();

        if (facultyName.isEmpty() || facultyName.length() > 100) {
            model.addAttribute("errorMessage",
                    "Tên chuyên khoa không được để trống hoặc vượt quá 100 ký tự.");
            return "admin-faculty-form";
        }

        boolean duplicated = facultyRepository.findAll().stream()
                .anyMatch(faculty ->
                        faculty.getName() != null
                                && faculty.getName().trim()
                                        .equalsIgnoreCase(facultyName));

        if (duplicated) {
            model.addAttribute("errorMessage",
                    "Chuyên khoa này đã tồn tại.");
            return "admin-faculty-form";
        }

        Faculty faculty = new Faculty();
        faculty.setName(facultyName);
        facultyRepository.save(faculty);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Thêm chuyên khoa thành công!");

        return "redirect:/admin/faculties";
    }

    // Hiển thị form sửa chuyên khoa
    @GetMapping("/faculties/edit/{id}")
    public String showEditFacultyForm(
            Authentication authentication,
            @PathVariable Integer id,
            Model model) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Faculty faculty = facultyRepository.findById(id).orElse(null);

        if (faculty == null) {
            return "redirect:/admin/faculties";
        }

        model.addAttribute("faculty", faculty);

        return "admin-faculty-form";
    }

    // Cập nhật chuyên khoa
    @PostMapping("/faculties/edit/{id}")
    public String updateFaculty(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam String name,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Faculty faculty = facultyRepository.findById(id).orElse(null);

        if (faculty == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không tìm thấy chuyên khoa cần cập nhật.");
            return "redirect:/admin/faculties";
        }

        String facultyName = name == null ? "" : name.trim();

        if (facultyName.isEmpty() || facultyName.length() > 100) {
            model.addAttribute("faculty", faculty);
            model.addAttribute("errorMessage",
                    "Tên chuyên khoa không được để trống hoặc vượt quá 100 ký tự.");
            return "admin-faculty-form";
        }

        boolean duplicated = facultyRepository.findAll().stream()
                .anyMatch(item ->
                        !item.getId().equals(id)
                                && item.getName() != null
                                && item.getName().trim()
                                        .equalsIgnoreCase(facultyName));

        if (duplicated) {
            model.addAttribute("faculty", faculty);
            model.addAttribute("errorMessage",
                    "Tên chuyên khoa này đã tồn tại.");
            return "admin-faculty-form";
        }

        faculty.setName(facultyName);
        facultyRepository.save(faculty);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Cập nhật chuyên khoa thành công!");

        return "redirect:/admin/faculties";
    }

    // Xóa chuyên khoa nếu không còn tài khoản sử dụng
    @PostMapping("/faculties/delete/{id}")
    public String deleteFaculty(
            Authentication authentication,
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Faculty faculty = facultyRepository.findById(id).orElse(null);

        if (faculty == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không tìm thấy chuyên khoa.");
            return "redirect:/admin/faculties";
        }

        if (accountRepository.existsByFaculty_Id(id)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không thể xóa vì chuyên khoa đang được bác sĩ sử dụng.");
            return "redirect:/admin/faculties";
        }

        facultyRepository.delete(faculty);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Đã xóa chuyên khoa thành công.");

        return "redirect:/admin/faculties";
    }

    // Xem tất cả lịch khám
    @GetMapping("/appointments")
    public String appointments(
            Authentication authentication,
            Model model,
            @RequestParam(required = false) Integer facultyId,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        List<Appointment> appointments;

        if (facultyId != null && startDate != null && endDate != null
                && !startDate.isAfter(endDate)) {
            appointments =
                    appointmentRepository
                            .findByDoctor_Faculty_IdAndDateBetweenOrderByDateDescTimeDesc(
                                    facultyId, startDate, endDate);
        } else {
            appointments = appointmentRepository.findAllByOrderByDateDescTimeDesc();
        }

        model.addAttribute("appointments", appointments);
        model.addAttribute("faculties", facultyRepository.findAll());
        model.addAttribute("selectedFacultyId", facultyId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "admin-appointments";
    }
    

    // Xem lịch khám của một bác sĩ và lọc theo khoảng thời gian
    @GetMapping("/doctors/{id}/appointments")
    public String doctorAppointments(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Account doctor = accountRepository.findById(id).orElse(null);

        if (doctor == null
                || doctor.getRole() == null
                || !"Doctor".equals(doctor.getRole().getName())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Không tìm thấy bác sĩ.");
            return "redirect:/admin/accounts";
        }

        List<Appointment> appointments;

        if (startDate == null && endDate == null) {
            appointments =
                    appointmentRepository
                            .findByDoctor_IdOrderByDateDescTimeDesc(id);
        } else if (startDate != null && endDate != null
                && !startDate.isAfter(endDate)) {
            appointments =
                    appointmentRepository
                            .findByDoctor_IdAndDateBetweenOrderByDateDescTimeDesc(
                                    id, startDate, endDate);
        } else {
            appointments = List.of();
            model.addAttribute(
                    "errorMessage",
                    "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc hợp lệ.");
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("appointments", appointments);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "admin-doctor-appointments";
    }

    
 // Hiển thị form sửa bác sĩ
    @GetMapping("/doctors/edit/{id}")
    public String showEditDoctorForm(
            Authentication authentication,
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Account doctor = accountRepository.findById(id).orElse(null);

        if (doctor == null
                || doctor.getRole() == null
                || !"Doctor".equals(doctor.getRole().getName())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Không tìm thấy bác sĩ.");
            return "redirect:/admin/accounts";
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("faculties", facultyRepository.findAll());

        return "admin-doctor-edit";
    }


    // Cập nhật bác sĩ
    @PostMapping("/doctors/edit/{id}")
    public String updateDoctor(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam Integer facultyId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Account doctor = accountRepository.findById(id).orElse(null);

        if (doctor == null
                || doctor.getRole() == null
                || !"Doctor".equals(doctor.getRole().getName())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Không tìm thấy bác sĩ.");
            return "redirect:/admin/accounts";
        }

        String name = fullName == null ? "" : fullName.trim();
        String newEmail = email == null ? "" : email.trim();

        if (name.isEmpty() || name.length() > 100) {
            model.addAttribute("doctor", doctor);
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage", "Họ tên không hợp lệ.");
            return "admin-doctor-edit";
        }

        if (newEmail.isEmpty()
                || newEmail.length() > 100
                || !newEmail.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            model.addAttribute("doctor", doctor);
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage", "Email không hợp lệ.");
            return "admin-doctor-edit";
        }

        Account existingAccount = accountRepository.findByEmail(newEmail)
                .orElse(null);

        if (existingAccount != null
                && !existingAccount.getId().equals(id)) {
            model.addAttribute("doctor", doctor);
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute(
                    "errorMessage", "Email này đã được tài khoản khác sử dụng.");
            return "admin-doctor-edit";
        }

        Faculty faculty = facultyRepository.findById(facultyId).orElse(null);

        if (faculty == null) {
            model.addAttribute("doctor", doctor);
            model.addAttribute("faculties", facultyRepository.findAll());
            model.addAttribute("errorMessage", "Chuyên khoa không tồn tại.");
            return "admin-doctor-edit";
        }

        doctor.setFullName(name);
        doctor.setEmail(newEmail);
        doctor.setFaculty(faculty);

        accountRepository.save(doctor);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Cập nhật bác sĩ thành công!");

        return "redirect:/admin/accounts";
    }


    // Xóa bác sĩ
    @PostMapping("/doctors/delete/{id}")
    public String deleteDoctor(
            Authentication authentication,
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Account doctor = accountRepository.findById(id).orElse(null);

        if (doctor == null
                || doctor.getRole() == null
                || !"Doctor".equals(doctor.getRole().getName())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Không tìm thấy bác sĩ.");
            return "redirect:/admin/accounts";
        }

        if (appointmentRepository.existsByDoctor_Id(id)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không thể xóa bác sĩ vì vẫn còn lịch khám liên quan.");
            return "redirect:/admin/accounts";
        }

        accountRepository.delete(doctor);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Đã xóa bác sĩ thành công!");

        return "redirect:/admin/accounts";
    }
    

    // Xem lịch sử khám của một bệnh nhân
    @GetMapping("/patients/{id}/appointments")
    public String patientAppointments(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(authentication)) {
            return "redirect:/login";
        }

        Account patient = accountRepository.findById(id).orElse(null);

        if (patient == null
                || patient.getRole() == null
                || !"Patient".equals(patient.getRole().getName())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Không tìm thấy bệnh nhân.");
            return "redirect:/admin/patients";
        }

        List<Appointment> appointments = List.of();

        if (startDate != null && endDate != null
                && !startDate.isAfter(endDate)) {
            appointments =
                    appointmentRepository
                            .findByPatient_IdAndDateBetweenOrderByDateDescTimeDesc(
                                    id, startDate, endDate);
        } else if (startDate == null && endDate == null) {
            appointments =
                    appointmentRepository
                            .findByPatient_IdOrderByDateDescTimeDesc(id);
        } else {
            model.addAttribute(
                    "errorMessage",
                    "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc hợp lệ.");
        }

        model.addAttribute("patient", patient);
        model.addAttribute("appointments", appointments);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "admin-patient-appointments";
    }

}

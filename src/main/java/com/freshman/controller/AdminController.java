package com.freshman.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freshman.entity.*;
import com.freshman.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private BuildingService buildingService;
    @Autowired private DormitoryService dormitoryService;
    @Autowired private MajorService majorService;
    @Autowired private ClassInfoService classInfoService;
    @Autowired private StudentService studentService;

    // ==================== 仪表盘 ====================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("studentCount", studentService.count());
        model.addAttribute("buildingCount", buildingService.count());
        model.addAttribute("dormitoryCount", dormitoryService.count());
        model.addAttribute("majorCount", majorService.count());
        model.addAttribute("classCount", classInfoService.count());
        return "admin/dashboard";
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "1") int page,
                        String searchUsername, String searchRealName,
                        String searchRole, String searchPhone, Model model) {
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<>();
        if (searchUsername != null && !searchUsername.isEmpty())
            q.like(User::getUsername, searchUsername);
        if (searchRealName != null && !searchRealName.isEmpty())
            q.like(User::getRealName, searchRealName);
        if (searchRole != null && !searchRole.isEmpty())
            q.eq(User::getRole, searchRole);
        if (searchPhone != null && !searchPhone.isEmpty())
            q.like(User::getPhone, searchPhone);
        q.orderByDesc(User::getCreateTime);

        Page<User> p = userService.page(new Page<>(page, 10), q);
        model.addAttribute("page", p);
        model.addAttribute("searchUsername", searchUsername);
        model.addAttribute("searchRealName", searchRealName);
        model.addAttribute("searchRole", searchRole);
        model.addAttribute("searchPhone", searchPhone);
        return "admin/user_list";
    }

    @GetMapping("/users/add")
    public String userAddForm() { return "admin/user_form"; }

    @PostMapping("/users/add")
    public String userAdd(User user, @RequestParam(required = false) MultipartFile photo,
                          RedirectAttributes ra) {
        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        if (photo != null && !photo.isEmpty()) {
            String f = AuthController.saveFile(photo);
            if (f != null) user.setPhoto(f);
        }
        userService.save(user);
        ra.addFlashAttribute("msg", "用户添加成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String userEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("user", userService.getById(id));
        return "admin/user_form";
    }

    @PostMapping("/users/edit/{id}")
    public String userEdit(@PathVariable Integer id, User user,
                           @RequestParam(required = false) MultipartFile photo,
                           HttpSession session, RedirectAttributes ra) {
        User db = userService.getById(id);
        db.setRealName(user.getRealName());
        db.setRole(user.getRole());
        db.setPhone(user.getPhone());
        db.setEmail(user.getEmail());
        if (user.getPassword() != null && !user.getPassword().isEmpty())
            db.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        if (photo != null && !photo.isEmpty()) {
            String f = AuthController.saveFile(photo);
            if (f != null) {
                if (db.getPhoto() != null) new File("static/uploads/" + db.getPhoto()).delete();
                db.setPhoto(f);
            }
        }
        userService.updateById(db);
        ra.addFlashAttribute("msg", "用户信息修改成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String userDelete(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        User u = userService.getById(id);
        if (u != null && !u.getId().equals(session.getAttribute("userId"))) {
            if (u.getPhoto() != null) new File("static/uploads/" + u.getPhoto()).delete();
            userService.removeById(id);
        }
        ra.addFlashAttribute("msg", "用户删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/batchDelete")
    public String userBatchDelete(@RequestParam List<Integer> ids,
                                  HttpSession session, RedirectAttributes ra) {
        for (Integer id : ids) {
            if (!id.equals(session.getAttribute("userId"))) {
                User u = userService.getById(id);
                if (u != null) {
                    if (u.getPhoto() != null) new File("static/uploads/" + u.getPhoto()).delete();
                    userService.removeById(id);
                }
            }
        }
        ra.addFlashAttribute("msg", "批量删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/users";
    }

    // ==================== 楼宇管理 ====================

    @GetMapping("/buildings")
    public String buildings(@RequestParam(defaultValue = "1") int page,
                            String searchName, String searchFloors, Model model) {
        LambdaQueryWrapper<Building> q = new LambdaQueryWrapper<>();
        if (searchName != null && !searchName.isEmpty()) q.like(Building::getName, searchName);
        if (searchFloors != null && !searchFloors.isEmpty()) q.eq(Building::getFloors, Integer.parseInt(searchFloors));
        q.orderByAsc(Building::getId);
        model.addAttribute("page", buildingService.page(new Page<>(page, 10), q));
        model.addAttribute("searchName", searchName);
        model.addAttribute("searchFloors", searchFloors);
        return "admin/building_list";
    }

    @GetMapping("/buildings/add")
    public String buildingAddForm() { return "admin/building_form"; }

    @PostMapping("/buildings/add")
    public String buildingAdd(Building b, RedirectAttributes ra) {
        buildingService.save(b);
        ra.addFlashAttribute("msg", "楼宇添加成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/buildings";
    }

    @GetMapping("/buildings/edit/{id}")
    public String buildingEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("building", buildingService.getById(id));
        return "admin/building_form";
    }

    @PostMapping("/buildings/edit/{id}")
    public String buildingEdit(@PathVariable Integer id, Building b, RedirectAttributes ra) {
        b.setId(id); buildingService.updateById(b);
        ra.addFlashAttribute("msg", "楼宇修改成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/buildings";
    }

    @GetMapping("/buildings/delete/{id}")
    public String buildingDelete(@PathVariable Integer id, RedirectAttributes ra) {
        buildingService.removeById(id);
        ra.addFlashAttribute("msg", "楼宇删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/buildings";
    }

    @PostMapping("/buildings/batchDelete")
    public String buildingBatchDelete(@RequestParam List<Integer> ids, RedirectAttributes ra) {
        buildingService.removeByIds(ids);
        ra.addFlashAttribute("msg", "批量删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/buildings";
    }

    // ==================== 寝室管理 ====================

    @GetMapping("/dormitories")
    public String dormitories(@RequestParam(defaultValue = "1") int page,
                              String searchRoom, String searchBuilding, Model model) {
        Page<Dormitory> p = dormitoryService.page(new Page<>(page, 10));
        // 填充楼宇名
        for (Dormitory d : p.getRecords())
            d.setBuilding(buildingService.getById(d.getBuildingId()));
        model.addAttribute("page", p);
        model.addAttribute("searchRoom", searchRoom);
        model.addAttribute("searchBuilding", searchBuilding);
        return "admin/dormitory_list";
    }

    @GetMapping("/dormitories/add")
    public String dormitoryAddForm(Model model) {
        model.addAttribute("buildings", buildingService.list());
        return "admin/dormitory_form";
    }

    @PostMapping("/dormitories/add")
    public String dormitoryAdd(Dormitory d, RedirectAttributes ra) {
        dormitoryService.save(d);
        ra.addFlashAttribute("msg", "寝室添加成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/dormitories";
    }

    @GetMapping("/dormitories/edit/{id}")
    public String dormitoryEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("dormitory", dormitoryService.getById(id));
        model.addAttribute("buildings", buildingService.list());
        return "admin/dormitory_form";
    }

    @PostMapping("/dormitories/edit/{id}")
    public String dormitoryEdit(@PathVariable Integer id, Dormitory d, RedirectAttributes ra) {
        d.setId(id); dormitoryService.updateById(d);
        ra.addFlashAttribute("msg", "寝室修改成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/dormitories";
    }

    @GetMapping("/dormitories/delete/{id}")
    public String dormitoryDelete(@PathVariable Integer id, RedirectAttributes ra) {
        dormitoryService.removeById(id);
        ra.addFlashAttribute("msg", "寝室删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/dormitories";
    }

    @PostMapping("/dormitories/batchDelete")
    public String dormitoryBatchDelete(@RequestParam List<Integer> ids, RedirectAttributes ra) {
        dormitoryService.removeByIds(ids);
        ra.addFlashAttribute("msg", "批量删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/dormitories";
    }

    // ==================== 专业管理 ====================

    @GetMapping("/majors")
    public String majors(@RequestParam(defaultValue = "1") int page,
                         String searchName, String searchDept, Model model) {
        LambdaQueryWrapper<Major> q = new LambdaQueryWrapper<>();
        if (searchName != null && !searchName.isEmpty()) q.like(Major::getName, searchName);
        if (searchDept != null && !searchDept.isEmpty()) q.like(Major::getDepartment, searchDept);
        q.orderByAsc(Major::getId);
        model.addAttribute("page", majorService.page(new Page<>(page, 10), q));
        model.addAttribute("searchName", searchName);
        model.addAttribute("searchDept", searchDept);
        return "admin/major_list";
    }

    @GetMapping("/majors/add")
    public String majorAddForm() { return "admin/major_form"; }

    @PostMapping("/majors/add")
    public String majorAdd(Major m, RedirectAttributes ra) {
        majorService.save(m);
        ra.addFlashAttribute("msg", "专业添加成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/majors";
    }

    @GetMapping("/majors/edit/{id}")
    public String majorEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("major", majorService.getById(id));
        return "admin/major_form";
    }

    @PostMapping("/majors/edit/{id}")
    public String majorEdit(@PathVariable Integer id, Major m, RedirectAttributes ra) {
        m.setId(id); majorService.updateById(m);
        ra.addFlashAttribute("msg", "专业修改成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/majors";
    }

    @GetMapping("/majors/delete/{id}")
    public String majorDelete(@PathVariable Integer id, RedirectAttributes ra) {
        majorService.removeById(id);
        ra.addFlashAttribute("msg", "专业删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/majors";
    }

    @PostMapping("/majors/batchDelete")
    public String majorBatchDelete(@RequestParam List<Integer> ids, RedirectAttributes ra) {
        majorService.removeByIds(ids);
        ra.addFlashAttribute("msg", "批量删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/majors";
    }

    // ==================== 班级管理 ====================

    @GetMapping("/classes")
    public String classes(@RequestParam(defaultValue = "1") int page,
                          String searchName, String searchMajor, Model model) {
        LambdaQueryWrapper<ClassInfo> q = new LambdaQueryWrapper<>();
        if (searchName != null && !searchName.isEmpty()) q.like(ClassInfo::getName, searchName);
        q.orderByAsc(ClassInfo::getMajorId, ClassInfo::getId);
        Page<ClassInfo> p = classInfoService.page(new Page<>(page, 10), q);
        for (ClassInfo c : p.getRecords()) c.setMajor(majorService.getById(c.getMajorId()));
        model.addAttribute("page", p);
        model.addAttribute("searchName", searchName);
        model.addAttribute("searchMajor", searchMajor);
        return "admin/class_list";
    }

    @GetMapping("/classes/add")
    public String classAddForm(Model model) {
        model.addAttribute("majors", majorService.list());
        return "admin/class_form";
    }

    @PostMapping("/classes/add")
    public String classAdd(ClassInfo c, RedirectAttributes ra) {
        classInfoService.save(c);
        ra.addFlashAttribute("msg", "班级添加成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/classes";
    }

    @GetMapping("/classes/edit/{id}")
    public String classEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("classInfo", classInfoService.getById(id));
        model.addAttribute("majors", majorService.list());
        return "admin/class_form";
    }

    @PostMapping("/classes/edit/{id}")
    public String classEdit(@PathVariable Integer id, ClassInfo c, RedirectAttributes ra) {
        c.setId(id); classInfoService.updateById(c);
        ra.addFlashAttribute("msg", "班级修改成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/classes";
    }

    @GetMapping("/classes/delete/{id}")
    public String classDelete(@PathVariable Integer id, RedirectAttributes ra) {
        classInfoService.removeById(id);
        ra.addFlashAttribute("msg", "班级删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/classes";
    }

    @PostMapping("/classes/batchDelete")
    public String classBatchDelete(@RequestParam List<Integer> ids, RedirectAttributes ra) {
        classInfoService.removeByIds(ids);
        ra.addFlashAttribute("msg", "批量删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/classes";
    }

    // ==================== 新生管理 ====================

    @GetMapping("/students")
    public String students(@RequestParam(defaultValue = "1") int page,
                           String searchName, String searchStudentNo, String searchGender,
                           Integer searchMajorId, Integer searchClassId,
                           Integer searchBuildingId, Integer searchDormitoryId,
                           Model model) {
        LambdaQueryWrapper<Student> q = new LambdaQueryWrapper<>();
        if (searchName != null && !searchName.isEmpty()) q.like(Student::getName, searchName);
        if (searchStudentNo != null && !searchStudentNo.isEmpty()) q.like(Student::getStudentNo, searchStudentNo);
        if (searchGender != null && !searchGender.isEmpty()) q.eq(Student::getGender, searchGender);
        if (searchMajorId != null) q.eq(Student::getMajorId, searchMajorId);
        if (searchClassId != null) q.eq(Student::getClassId, searchClassId);
        if (searchBuildingId != null) q.eq(Student::getBuildingId, searchBuildingId);
        if (searchDormitoryId != null) q.eq(Student::getDormitoryId, searchDormitoryId);
        q.orderByDesc(Student::getCreateTime);

        Page<Student> p = studentService.page(new Page<>(page, 10), q);
        for (Student s : p.getRecords()) fillStudentRefs(s);

        model.addAttribute("page", p);
        model.addAttribute("searchName", searchName);
        model.addAttribute("searchStudentNo", searchStudentNo);
        model.addAttribute("searchGender", searchGender);
        model.addAttribute("searchMajorId", searchMajorId);
        model.addAttribute("searchClassId", searchClassId);
        model.addAttribute("searchBuildingId", searchBuildingId);
        model.addAttribute("searchDormitoryId", searchDormitoryId);
        model.addAttribute("majors", majorService.list());
        model.addAttribute("classes", classInfoService.list());
        model.addAttribute("buildings", buildingService.list());
        model.addAttribute("dormitories", dormitoryService.list());
        return "admin/student_list";
    }

    @GetMapping("/students/add")
    public String studentAddForm(Model model) {
        model.addAttribute("majors", majorService.list());
        model.addAttribute("classes", classInfoService.list());
        model.addAttribute("buildings", buildingService.list());
        model.addAttribute("dormitories", dormitoryService.list());
        return "admin/student_form";
    }

    @PostMapping("/students/add")
    public String studentAdd(Student s, String birthDateStr,
                             @RequestParam(required = false) MultipartFile photo,
                             RedirectAttributes ra) {
        if (birthDateStr != null && !birthDateStr.isEmpty())
            s.setBirthDate(LocalDate.parse(birthDateStr));
        s.setEnrollDate(LocalDateTime.now());
        s.setCreateTime(LocalDateTime.now());
        if (photo != null && !photo.isEmpty()) {
            String f = AuthController.saveFile(photo);
            if (f != null) s.setPhoto(f);
        }
        studentService.save(s);
        ra.addFlashAttribute("msg", "新生信息添加成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/students";
    }

    @GetMapping("/students/edit/{id}")
    public String studentEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("student", studentService.getById(id));
        model.addAttribute("majors", majorService.list());
        model.addAttribute("classes", classInfoService.list());
        model.addAttribute("buildings", buildingService.list());
        model.addAttribute("dormitories", dormitoryService.list());
        return "admin/student_form";
    }

    @PostMapping("/students/edit/{id}")
    public String studentEdit(@PathVariable Integer id, Student s, String birthDateStr,
                              @RequestParam(required = false) MultipartFile photo,
                              RedirectAttributes ra) {
        Student db = studentService.getById(id);
        db.setStudentNo(s.getStudentNo()); db.setName(s.getName());
        db.setGender(s.getGender()); db.setIdCard(s.getIdCard());
        db.setPhone(s.getPhone()); db.setEmail(s.getEmail()); db.setAddress(s.getAddress());
        db.setMajorId(s.getMajorId()); db.setClassId(s.getClassId());
        db.setBuildingId(s.getBuildingId()); db.setDormitoryId(s.getDormitoryId());
        db.setBedNumber(s.getBedNumber());
        if (birthDateStr != null && !birthDateStr.isEmpty())
            db.setBirthDate(LocalDate.parse(birthDateStr));
        if (photo != null && !photo.isEmpty()) {
            String f = AuthController.saveFile(photo);
            if (f != null) {
                if (db.getPhoto() != null) new File("static/uploads/" + db.getPhoto()).delete();
                db.setPhoto(f);
            }
        }
        studentService.updateById(db);
        ra.addFlashAttribute("msg", "新生信息修改成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/students";
    }

    @GetMapping("/students/delete/{id}")
    public String studentDelete(@PathVariable Integer id, RedirectAttributes ra) {
        Student s = studentService.getById(id);
        if (s != null && s.getPhoto() != null) new File("static/uploads/" + s.getPhoto()).delete();
        studentService.removeById(id);
        ra.addFlashAttribute("msg", "新生信息删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/students";
    }

    @PostMapping("/students/batchDelete")
    public String studentBatchDelete(@RequestParam List<Integer> ids, RedirectAttributes ra) {
        for (Integer id : ids) {
            Student s = studentService.getById(id);
            if (s != null && s.getPhoto() != null) new File("static/uploads/" + s.getPhoto()).delete();
            studentService.removeById(id);
        }
        ra.addFlashAttribute("msg", "批量删除成功"); ra.addFlashAttribute("type", "success");
        return "redirect:/admin/students";
    }

    // ==================== 统计查询 ====================

    @GetMapping("/students/stats")
    public String studentStats(Model model) {
        // 按专业统计
        List<Map<String, Object>> majorStats = new ArrayList<>();
        for (Major m : majorService.list()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", m.getId()); row.put("name", m.getName());
            row.put("count", studentService.lambdaQuery().eq(Student::getMajorId, m.getId()).count());
            majorStats.add(row);
        }
        // 按班级统计
        List<Map<String, Object>> classStats = new ArrayList<>();
        for (ClassInfo c : classInfoService.list()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.getId()); row.put("name", c.getName());
            Major m = majorService.getById(c.getMajorId());
            row.put("majorName", m != null ? m.getName() : "");
            row.put("count", studentService.lambdaQuery().eq(Student::getClassId, c.getId()).count());
            classStats.add(row);
        }
        // 按楼宇统计
        List<Map<String, Object>> buildingStats = new ArrayList<>();
        for (Building b : buildingService.list()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", b.getId()); row.put("name", b.getName());
            row.put("count", studentService.lambdaQuery().eq(Student::getBuildingId, b.getId()).count());
            buildingStats.add(row);
        }
        // 按寝室统计
        List<Map<String, Object>> dormStats = new ArrayList<>();
        for (Dormitory d : dormitoryService.list()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", d.getId()); row.put("room", d.getRoomNumber());
            Building b = buildingService.getById(d.getBuildingId());
            row.put("buildingName", b != null ? b.getName() : "");
            row.put("count", studentService.lambdaQuery().eq(Student::getDormitoryId, d.getId()).count());
            dormStats.add(row);
        }
        model.addAttribute("majorStats", majorStats);
        model.addAttribute("classStats", classStats);
        model.addAttribute("buildingStats", buildingStats);
        model.addAttribute("dormitoryStats", dormStats);
        return "admin/student_stats";
    }

    // ==================== 明细查询 ====================

    @GetMapping("/students/queryMajor/{id}")
    public String queryMajor(@PathVariable Integer id, Model model) {
        Major m = majorService.getById(id);
        List<Student> list = studentService.lambdaQuery().eq(Student::getMajorId, id).list();
        list.forEach(this::fillStudentRefs);
        model.addAttribute("title", "专业「" + m.getName() + "」学生列表");
        model.addAttribute("count", list.size());
        model.addAttribute("students", list);
        return "admin/student_query_result";
    }

    @GetMapping("/students/queryClass/{id}")
    public String queryClass(@PathVariable Integer id, Model model) {
        ClassInfo c = classInfoService.getById(id);
        List<Student> list = studentService.lambdaQuery().eq(Student::getClassId, id).list();
        list.forEach(this::fillStudentRefs);
        model.addAttribute("title", "班级「" + c.getName() + "」学生列表");
        model.addAttribute("count", list.size());
        model.addAttribute("students", list);
        return "admin/student_query_result";
    }

    @GetMapping("/students/queryBuilding/{id}")
    public String queryBuilding(@PathVariable Integer id, Model model) {
        Building b = buildingService.getById(id);
        List<Student> list = studentService.lambdaQuery().eq(Student::getBuildingId, id).list();
        list.forEach(this::fillStudentRefs);
        model.addAttribute("title", "楼宇「" + b.getName() + "」学生列表");
        model.addAttribute("count", list.size());
        model.addAttribute("students", list);
        return "admin/student_query_result";
    }

    @GetMapping("/students/queryDormitory/{id}")
    public String queryDormitory(@PathVariable Integer id, Model model) {
        Dormitory d = dormitoryService.getById(id);
        d.setBuilding(buildingService.getById(d.getBuildingId()));
        List<Student> list = studentService.lambdaQuery().eq(Student::getDormitoryId, id).list();
        list.forEach(this::fillStudentRefs);
        model.addAttribute("title",
                d.getBuilding().getName() + " - 寝室「" + d.getRoomNumber() + "」人员信息");
        model.addAttribute("count", list.size());
        model.addAttribute("students", list);
        return "admin/student_query_result";
    }

    // ==================== 辅助 ====================

    private void fillStudentRefs(Student s) {
        if (s.getMajorId() != null) s.setMajor(majorService.getById(s.getMajorId()));
        if (s.getClassId() != null) s.setClassInfo(classInfoService.getById(s.getClassId()));
        if (s.getBuildingId() != null) s.setBuilding(buildingService.getById(s.getBuildingId()));
        if (s.getDormitoryId() != null) s.setDormitory(dormitoryService.getById(s.getDormitoryId()));
    }
}

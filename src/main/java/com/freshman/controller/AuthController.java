package com.freshman.controller;

import com.freshman.entity.User;
import com.freshman.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    private static final String UPLOAD_DIR = "static/uploads/";

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(String username, String password,
                        HttpSession session, RedirectAttributes ra) {
        User user = userService.lambdaQuery()
                .eq(User::getUsername, username).one();

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (user != null && encoder.matches(password, user.getPassword())) {
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setAttribute("realName",
                    user.getRealName() != null ? user.getRealName() : user.getUsername());

            ra.addFlashAttribute("msg", "欢迎回来，" + session.getAttribute("realName") + "！");
            ra.addFlashAttribute("type", "success");

            if ("admin".equals(user.getRole())) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/user/dashboard";
            }
        }

        ra.addFlashAttribute("msg", "用户名或密码错误");
        ra.addFlashAttribute("type", "danger");
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           String realName, String phone, String email,
                           @RequestParam(required = false) MultipartFile photo,
                           RedirectAttributes ra) {
        // 验证
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            ra.addFlashAttribute("msg", "用户名和密码不能为空");
            ra.addFlashAttribute("type", "danger");
            return "redirect:/register";
        }
        if (username.trim().length() < 3) {
            ra.addFlashAttribute("msg", "用户名至少3个字符");
            ra.addFlashAttribute("type", "danger");
            return "redirect:/register";
        }
        if (password.length() < 6) {
            ra.addFlashAttribute("msg", "密码至少6个字符");
            ra.addFlashAttribute("type", "danger");
            return "redirect:/register";
        }
        if (!password.equals(confirmPassword)) {
            ra.addFlashAttribute("msg", "两次密码输入不一致");
            ra.addFlashAttribute("type", "danger");
            return "redirect:/register";
        }
        if (userService.lambdaQuery().eq(User::getUsername, username).count() > 0) {
            ra.addFlashAttribute("msg", "用户名已存在");
            ra.addFlashAttribute("type", "danger");
            return "redirect:/register";
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(new BCryptPasswordEncoder().encode(password));
        user.setRealName(realName);
        user.setRole("user");
        user.setPhone(phone);
        user.setEmail(email);
        user.setCreateTime(LocalDateTime.now());

        // 头像上传
        if (photo != null && !photo.isEmpty()) {
            String filename = saveFile(photo);
            if (filename != null) user.setPhoto(filename);
        }

        userService.save(user);
        ra.addFlashAttribute("msg", "注册成功，请登录");
        ra.addFlashAttribute("type", "success");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes ra) {
        session.invalidate();
        ra.addFlashAttribute("msg", "已退出登录");
        ra.addFlashAttribute("type", "info");
        return "redirect:/login";
    }

    /** 保存上传文件 */
    static String saveFile(MultipartFile file) {
        if (file.isEmpty()) return null;
        String orig = file.getOriginalFilename();
        if (orig == null) return null;
        String ext = orig.substring(orig.lastIndexOf('.'));
        String name = UUID.randomUUID().toString().substring(0, 8) + "_"
                + System.currentTimeMillis() + ext;
        try {
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();
            file.transferTo(new File(dir, name));
            return name;
        } catch (IOException e) {
            return null;
        }
    }
}

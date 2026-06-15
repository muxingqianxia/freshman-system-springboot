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

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        model.addAttribute("user", userService.getById(userId));
        return "user/dashboard";
    }

    @PostMapping("/profile")
    public String updateProfile(String realName, String phone, String email,
                                String password,
                                @RequestParam(required = false) MultipartFile photo,
                                HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        User user = userService.getById(userId);

        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);

        if (password != null && !password.isEmpty()) {
            if (password.length() < 6) {
                ra.addFlashAttribute("msg", "密码至少6个字符");
                ra.addFlashAttribute("type", "danger");
                return "redirect:/user/dashboard";
            }
            user.setPassword(new BCryptPasswordEncoder().encode(password));
        }

        if (photo != null && !photo.isEmpty()) {
            String f = AuthController.saveFile(photo);
            if (f != null) {
                if (user.getPhoto() != null)
                    new File("static/uploads/" + user.getPhoto()).delete();
                user.setPhoto(f);
            }
        }

        userService.updateById(user);
        session.setAttribute("realName",
                user.getRealName() != null ? user.getRealName() : user.getUsername());
        ra.addFlashAttribute("msg", "个人信息修改成功");
        ra.addFlashAttribute("type", "success");
        return "redirect:/user/dashboard";
    }
}

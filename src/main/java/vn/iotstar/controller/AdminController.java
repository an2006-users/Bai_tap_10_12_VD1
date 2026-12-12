package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.iotstar.service.UserService;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    // Chỉ ROLE_ADMIN mới vào được (cấu hình trong SecurityConfig)
    @GetMapping({"", "/", "/users"})
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }
}

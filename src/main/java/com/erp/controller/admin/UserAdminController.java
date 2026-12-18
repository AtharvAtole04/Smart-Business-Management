package com.erp.controller.admin;

import com.erp.dao.jdbc.AccountDAO.Account;
import com.erp.exception.BusinessValidationException;
import com.erp.service.UserAdminService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

@Controller
@RequestMapping("/users")
public class UserAdminController {
    private final UserAdminService users;

    public UserAdminController(UserAdminService users) { this.users = users; }

    @ModelAttribute
    void common(Authentication auth, Model model) {
        model.addAttribute("actor", actor(auth));
        model.addAttribute("roles", UserAdminService.ROLES);
    }

    private int actor(Authentication auth) { return ((Account)auth.getPrincipal()).getId(); }

    @GetMapping
    String list(@RequestParam(value="q", defaultValue="") String q,
                @RequestParam(value="role", defaultValue="") String role,
                @RequestParam(value="state", defaultValue="") String state,
                @RequestParam(value="page", defaultValue="1") int page, Model model) {
        model.addAttribute("result", users.list(q, role, state, page));
        return "users/list";
    }

    @GetMapping("/add")
    String add(Model model) {
        model.addAttribute("account", Map.of("user_id",0,"role_name","EMPLOYEE"));
        return "users/form";
    }

    @GetMapping("/edit")
    String edit(@RequestParam("id") int id, Model model) {
        model.addAttribute("account", users.find(id));
        return "users/form";
    }

    @GetMapping("/reset")
    String resetForm(@RequestParam("id") int id, Model model) {
        model.addAttribute("account", users.find(id));
        return "users/reset";
    }

    @GetMapping("/history")
    String history(@RequestParam("id") int id, Model model) {
        model.addAttribute("account", users.find(id));
        model.addAttribute("events", users.history(id));
        return "users/history";
    }

    @PostMapping("/save")
    String save(Authentication auth, @RequestParam("id") int id, @RequestParam("name") String name,
                @RequestParam("email") String email, @RequestParam(value="phone",defaultValue="") String phone,
                @RequestParam("role") String role, @RequestParam(value="password",defaultValue="") String password,
                @RequestParam(value="confirm",defaultValue="") String confirm, Model model, RedirectAttributes flash) {
        try {
            users.save(actor(auth), id, name, email, phone, role, password, confirm);
            flash.addFlashAttribute("notice", id == 0 ? "Account created." : "Changes saved.");
            return "redirect:/users";
        } catch (BusinessValidationException | DuplicateKeyException ex) {
            model.addAttribute("error", ex instanceof DuplicateKeyException ? "That email is already in use." : ex.getMessage());
            model.addAttribute("account", Map.of("user_id",id,"full_name",name,"email",email,"phone",phone,"role_name",role));
            return "users/form";
        }
    }

    @PostMapping("/status")
    String status(Authentication auth, @RequestParam("id") int id, @RequestParam("active") boolean active,
                  RedirectAttributes flash) {
        users.status(actor(auth), id, active);
        flash.addFlashAttribute("notice", active ? "Account activated." : "Account deactivated.");
        return "redirect:/users";
    }

    @PostMapping("/reset")
    String reset(Authentication auth, @RequestParam("id") int id, @RequestParam("password") String password,
                 @RequestParam("confirm") String confirm, Model model, RedirectAttributes flash) {
        try {
            users.reset(actor(auth), id, password, confirm);
        } catch (BusinessValidationException ex) {
            model.addAttribute("error", ex.getMessage());
            return resetForm(id, model);
        }
        if (actor(auth) == id) return "redirect:/login";
        flash.addFlashAttribute("notice", "Password reset. The user must sign in again.");
        return "redirect:/users";
    }

    @ExceptionHandler(BusinessValidationException.class)
    String invalid(BusinessValidationException ex, RedirectAttributes flash) {
        flash.addFlashAttribute("error", ex.getMessage());
        return "redirect:/users";
    }
}

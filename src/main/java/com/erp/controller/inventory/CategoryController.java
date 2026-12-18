package com.erp.controller.inventory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.erp.entity.Category;
import com.erp.service.CategoryService;
import com.erp.util.SqlConstraintUtil;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Restrict form binding
    @InitBinder("category")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields(
                "categoryId",
                "categoryName",
                "description"
        );
    }

    // Display all categories
    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "inventory/category-list";
    }

    // Display add category form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new Category());
        return "inventory/category-form";
    }

    // Save or update category
    @PostMapping("/save")
    public String saveCategory(
            @ModelAttribute("category") Category category,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("error", "Please enter valid category details.");
            return "inventory/category-form";
        }

        try {
            if (category.getCategoryId() == null) {
                categoryService.saveCategory(category);
                redirectAttributes.addFlashAttribute("success",
                        "Category added successfully!");
            } else {
                categoryService.updateCategory(category);
                redirectAttributes.addFlashAttribute("success",
                        "Category updated successfully!");
            }
            return "redirect:/categories";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "inventory/category-form";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", SqlConstraintUtil.resolveFriendlyMessage(
                    e, "Could not save category due to a database constraint."));
            return "inventory/category-form";
        }
    }

    // Display edit category form
    @GetMapping("/edit")
    public String showEditForm(
            @RequestParam("id") int id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("category", categoryService.getCategoryById(id));
            return "inventory/category-form";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/categories";
        }
    }

    // Deactivate category (soft delete)
    @PostMapping("/deactivate")
    public String deactivateCategory(
            @RequestParam("id") int id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.deactivateCategory(id);
            redirectAttributes.addFlashAttribute("success",
                    "Category deactivated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    SqlConstraintUtil.resolveFriendlyMessage(
                            e, "Could not deactivate category."));
        }

        return "redirect:/categories";
    }

    // Restore inactive category
    @PostMapping("/restore")
    public String restoreCategory(
            @RequestParam("id") int id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.restoreCategory(id);
            redirectAttributes.addFlashAttribute("success",
                    "Category restored successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    SqlConstraintUtil.resolveFriendlyMessage(
                            e, "Could not restore category."));
        }

        return "redirect:/categories";
    }
}

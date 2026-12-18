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

import com.erp.dto.PageResultDTO;
import com.erp.dto.ProductFilterDTO;
import com.erp.entity.Product;
import com.erp.enums.ProductSortField;
import com.erp.enums.SortDirection;
import com.erp.enums.StockFilterType;
import com.erp.service.CategoryService;
import com.erp.service.ProductService;
import com.erp.util.DateTimeUtil;
import com.erp.util.SqlConstraintUtil;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService,
                             CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    // Restrict product form fields that can be submitted by the browser
    @InitBinder("product")
    public void initProductBinder(WebDataBinder binder) {
        binder.setAllowedFields(
                "productId",
                "productName",
                "sku",
                "description",
                "category.categoryId",
                "unit",
                "purchasePrice",
                "sellingPrice",
                "minimumStock",
                "gstRate",
                "hsnCode"
        );
    }

    // Restrict filter/pagination parameters
    @InitBinder("filter")
    public void initFilterBinder(WebDataBinder binder) {
        binder.setAllowedFields(
                "keyword",
                "categoryId",
                "status",
                "stockFilter",
                "sortBy",
                "sortDir",
                "page",
                "size"
        );
    }

    // List products with combined filtering, sorting, pagination, and summary
    @GetMapping
    public String listProducts(
            @ModelAttribute("filter") ProductFilterDTO filter,
            BindingResult filterBinding,
            Model model) {

        if (filterBinding.hasErrors()) {
            model.addAttribute("warning",
                    "Some invalid filter parameters were reset to defaults.");
        }

        populateProductListModel(filter, model);
        return "inventory/product-list";
    }

    // Display detailed product information page
    @GetMapping("/view")
    public String viewProduct(
            @RequestParam("id") int id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Product product = productService.getProductById(id);
            model.addAttribute("product", product);
            model.addAttribute("createdAtFormatted",
                    DateTimeUtil.formatDateTime(product.getCreatedAt()));
            model.addAttribute("updatedAtFormatted",
                    DateTimeUtil.formatDateTime(product.getUpdatedAt()));
            return "inventory/product-view";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/products";
        }
    }

    // Display add product form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        loadActiveCategories(model);
        return "inventory/product-form";
    }

    // Save or update product
    @PostMapping("/save")
    public String saveProduct(
            @ModelAttribute("product") Product product,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("error",
                    "Please correct the invalid values highlighted below.");
            loadActiveCategories(model);
            return "inventory/product-form";
        }

        try {
            if (product.getProductId() == null) {
                productService.saveProduct(product);
                redirectAttributes.addFlashAttribute("success",
                        "Product added successfully!");
            } else {
                productService.updateProduct(product);
                redirectAttributes.addFlashAttribute("success",
                        "Product updated successfully!");
            }
            return "redirect:/products";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            loadActiveCategories(model);
            return "inventory/product-form";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", SqlConstraintUtil.resolveFriendlyMessage(
                    e, "Could not save product due to a database constraint."));
            loadActiveCategories(model);
            return "inventory/product-form";
        }
    }

    // Display edit product form
    @GetMapping("/edit")
    public String showEditForm(
            @RequestParam("id") int id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("product", productService.getProductById(id));
            loadActiveCategories(model);
            return "inventory/product-form";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/products";
        }
    }

    // Deactivate product (soft delete)
    @PostMapping("/deactivate")
    public String deactivateProduct(
            @RequestParam("id") int id,
            RedirectAttributes redirectAttributes) {

        try {
            productService.deactivateProduct(id);
            redirectAttributes.addFlashAttribute("success",
                    "Product deactivated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    SqlConstraintUtil.resolveFriendlyMessage(
                            e, "Could not deactivate product."));
        }

        return "redirect:/products";
    }

    // Restore inactive product
    @PostMapping("/restore")
    public String restoreProduct(
            @RequestParam("id") int id,
            RedirectAttributes redirectAttributes) {

        try {
            productService.restoreProduct(id);
            redirectAttributes.addFlashAttribute("success",
                    "Product restored successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    SqlConstraintUtil.resolveFriendlyMessage(
                            e, "Could not restore product."));
        }

        return "redirect:/products";
    }

    // Backward-compatible quick search route
    @GetMapping("/search")
    public String searchProducts(
            @RequestParam(value = "name", required = false) String name,
            Model model) {

        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setKeyword(name);
        populateProductListModel(filter, model);
        return "inventory/product-list";
    }

    // Backward-compatible low-stock route
    @GetMapping("/low-stock")
    public String lowStockProducts(Model model) {
        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setStatus(Boolean.TRUE);
        filter.setStockFilter(StockFilterType.LOW_STOCK);
        populateProductListModel(filter, model);
        model.addAttribute("pageTitle", "Low Stock Active Products");
        return "inventory/product-list";
    }

    // Backward-compatible category filter route
    @GetMapping("/category")
    public String productsByCategory(
            @RequestParam("id") int categoryId,
            Model model) {

        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setCategoryId(categoryId);
        populateProductListModel(filter, model);
        return "inventory/product-list";
    }

    private void populateProductListModel(ProductFilterDTO filter, Model model) {
        filter.normalize();
        PageResultDTO<Product> pageResult = productService.getProducts(filter);

        model.addAttribute("pageResult", pageResult);
        model.addAttribute("products", pageResult.getContent());
        model.addAttribute("summary", productService.getInventorySummary());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("filter", filter);
        model.addAttribute("stockFilters", StockFilterType.values());
        model.addAttribute("sortFields", ProductSortField.values());
        model.addAttribute("sortDirections", SortDirection.values());
        model.addAttribute("pageSizes", new int[] { 10, 25, 50 });
    }

    private void loadActiveCategories(Model model) {
        model.addAttribute("categories", categoryService.getActiveCategories());
    }
}

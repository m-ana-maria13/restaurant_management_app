package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.service.CustomerService;
import com.example.restaurant_management_app.service.MenuItemService;
import com.example.restaurant_management_app.service.OrderService;
import com.example.restaurant_management_app.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {
    public final OrderService orderService;
    public final MenuItemService menuItemService;
    public final StaffService staffService;
    public final CustomerService customerService;


    @Autowired
    public OrderController(OrderService service, MenuItemService menuItemService, StaffService staffService, CustomerService customerService) {
        this.orderService = service;
        this.menuItemService = menuItemService;
        this.staffService = staffService;
        this.customerService = customerService;
    }

//    @GetMapping
//    public String getAllOrders(Model model) {
//        model.addAttribute("orders", orderService.getAllOrders());
//        return "order/index";
//    }

    @GetMapping("/new")
    public String showForm(Model model) {
        Order order = new Order();
        order.setId(null);
        order.getOrderLines().add(new OrderLine());
        order.getAssignments().add(new OrderAssignment());
        model.addAttribute("order", order);
        model.addAttribute("isEdit", false);
        model.addAttribute("menuItems", menuItemService.getAll());
        model.addAttribute("staffList", staffService.getAllStaff());
        return "order/form";
    }

    @PostMapping
    public String saveOrder(@Valid @ModelAttribute("order") Order order,
                            BindingResult bindingResult,
                            Model model) {
        order.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("menuItems", menuItemService.getAll());
            model.addAttribute("staffList", staffService.getAllStaff());
            return "order/form";
        }
        try {
            boolean isTakeAway = order.getTakeAway() != null && order.getTakeAway();

            if (order.getOrderLines() != null) {
                for (OrderLine line : order.getOrderLines()) {
                    if (line.getMenuItemId() != null && !line.getMenuItemId().isBlank()) {
                        if (line.getQuantity() <= 0) {
                            throw new BusinessValidationException("Quantity must be greater than 0!");
                        }
                    }
                }
            }

            List<String> selectedStaff = new ArrayList<>();
            if (order.getAssignments() != null) {
                for (OrderAssignment assignment : order.getAssignments()) {
                    String sId = assignment.getStaffId();
                    if (sId != null && !sId.isBlank()) {
                        if (selectedStaff.contains(sId)) {
                            throw new BusinessValidationException("Cannot assign the same staff member twice!");
                        }
                        selectedStaff.add(sId);
                    }
                }
            }
            if (selectedStaff.isEmpty()) {
                throw new BusinessValidationException("At least one staff member must be assigned to the order!");
            }

            Order createdOrder = orderService.createOrder(order.getCustomerId(), order.getTableId(), isTakeAway);

            if (order.getOrderLines() != null) {
                for (OrderLine line : order.getOrderLines()) {
                    if (line.getMenuItemId() != null && !line.getMenuItemId().isBlank()) {
                        orderService.addOrderLine(createdOrder.getId(), line.getMenuItemId(), line.getQuantity());
                    }
                }
            }

            if (order.getAssignments() != null) {
                for (OrderAssignment assignment : order.getAssignments()) {
                    if (assignment.getStaffId() != null && !assignment.getStaffId().isBlank()) {
                        orderService.assignStaff(createdOrder.getId(), assignment.getStaffId());
                    }
                }
            }
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.order", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", false);
            model.addAttribute("menuItems", menuItemService.getAll());
            model.addAttribute("staffList", staffService.getAllStaff());
            return "order/form";
        }
        return "redirect:/order";
    }


    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable("id") String id,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/order";
    }

    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Order order = orderService.getOrderById(id);
        Customer customer = customerService.getCustomerById(order.getCustomerId());

        List<String> assignedStaffLabels = new ArrayList<>();
        if (order.getAssignments() != null) {
            for (OrderAssignment assignment : order.getAssignments()) {
                if (assignment.getStaffId() == null || assignment.getStaffId().isBlank()) {
                    assignedStaffLabels.add("UNKNOWN");
                } else {
                    Staff staff = staffService.findById(assignment.getStaffId());
                    if (staff != null) {
                        assignedStaffLabels.add(staff.getName() + " (" + staff.getClass().getSimpleName() + ")");
                    } else {
                        assignedStaffLabels.add("UNKNOWN");
                    }
                }
            }
        }

        model.addAttribute("order", order);
        model.addAttribute("customerName", customer != null ? customer.getName() : "UNKNOWN");
        model.addAttribute("assignedStaffLabels", assignedStaffLabels);
        model.addAttribute("newOrderLine", new OrderLine());
        model.addAttribute("menuItems", menuItemService.getAll());
        return "order/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Order order = orderService.getOrderById(id);
        if (order.getOrderLines() == null) {
            order.setOrderLines(new ArrayList<>());
        }
        if (order.getAssignments() == null) {
            order.setAssignments(new ArrayList<>());
        }
        model.addAttribute("order", order);
        model.addAttribute("isEdit", true);
        model.addAttribute("menuItems", menuItemService.getAll());
        model.addAttribute("staffList", staffService.getAllStaff());
        return "order/form";
    }

    @PostMapping("/edit")
    public String updateOrder(@Valid @ModelAttribute("order") Order order,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("menuItems", menuItemService.getAll());
            model.addAttribute("staffList", staffService.getAllStaff());
            return "order/form";
        }
        try {
            Order existingOrder = orderService.getOrderById(order.getId());
            List<String> alreadyAssignedIds = new ArrayList<>();
            if (existingOrder != null && existingOrder.getAssignments() != null) {
                for (OrderAssignment oldAssign : existingOrder.getAssignments()) {
                    if (oldAssign.getStaffId() != null) {
                        alreadyAssignedIds.add(oldAssign.getStaffId());
                    }
                }
            }

            List<OrderLine> updatedLines = new ArrayList<>();
            if (order.getOrderLines() != null) {
                for (OrderLine line : order.getOrderLines()) {
                    if (line.getMenuItemId() != null && !line.getMenuItemId().isBlank()) {
                        if (line.getQuantity() <= 0) {
                            throw new BusinessValidationException("Quantity must be greater than 0!");
                        }
                        if (line.getId() == null || line.getId().isBlank()) {
                            updatedLines.add(new OrderLine(line.getMenuItemId(), line.getQuantity(), order.getId()));
                        } else {
                            line.setOrderId(order.getId());
                            updatedLines.add(line);
                        }
                    }
                }
            }
            order.setOrderLines(updatedLines);

            List<OrderAssignment> updatedAssignments = new ArrayList<>();
            List<String> selectedStaff = new ArrayList<>();
            if (order.getAssignments() != null) {
                for (OrderAssignment assignment : order.getAssignments()) {
                    String sId = assignment.getStaffId();
                    if (sId != null && !sId.isBlank()) {
                        if (selectedStaff.contains(sId)) {
                            throw new BusinessValidationException("Cannot assign the same staff member twice!");
                        }
                        selectedStaff.add(sId);

                        if (assignment.getId() == null || assignment.getId().isBlank()) {
                            updatedAssignments.add(new OrderAssignment(order.getId(), sId));
                        } else {
                            assignment.setOrderId(order.getId());
                            updatedAssignments.add(assignment);
                        }
                    }
                }
            }
            if (updatedAssignments.isEmpty()) {
                throw new BusinessValidationException("At least one staff member must be assigned to the order!");
            }
            order.setAssignments(updatedAssignments);

            orderService.update(order);
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.order", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", true);
            model.addAttribute("menuItems", menuItemService.getAll());
            model.addAttribute("staffList", staffService.getAllStaff());
            return "order/form";
        }
        return "redirect:/order";
    }


    @GetMapping
    public String getAllOrders(@RequestParam(required = false) String customerId,
                               @RequestParam(required = false) Order.Status status,
                               @RequestParam(required = false) Boolean takeAway,
                               @RequestParam(defaultValue = "id") String sortBy,
                               @RequestParam(defaultValue = "asc") String sortDir,
                               Model model) {

        List<Order> orders = orderService.getFilteredAndSortedOrders(customerId, status, takeAway, sortBy, sortDir);

        model.addAttribute("orders", orders);
        model.addAttribute("customerId", customerId);
        model.addAttribute("status", status);
        model.addAttribute("takeAway", takeAway);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "order/index";
    }
}

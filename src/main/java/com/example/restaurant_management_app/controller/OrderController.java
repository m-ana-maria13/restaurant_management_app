package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.model.OrderAssignment;
import com.example.restaurant_management_app.model.OrderLine;
import com.example.restaurant_management_app.model.Staff;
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

    @Autowired
    public OrderController(OrderService service, MenuItemService menuItemService, StaffService staffService) {
        this.orderService = service;
        this.menuItemService = menuItemService;
        this.staffService = staffService;
    }

    @GetMapping
    public String getAllOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/index";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        Order order = new Order();
        order.getOrderLines().add(new OrderLine());
        order.getAssignments().add(new OrderAssignment());
        model.addAttribute("order", order);
        model.addAttribute("menuItems", menuItemService.getAll());
        model.addAttribute("staffList", staffService.getAllStaff());
        return "order/form";
    }

    @PostMapping
    public String saveOrder(@Valid @ModelAttribute("order") Order order,
                            BindingResult bindingResult,
                            Model model) {
        if (bindingResult.hasErrors()) {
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

            if (order.getAssignments() != null) {
                List<String> selectedStaff = new ArrayList<>();
                for (OrderAssignment assignment : order.getAssignments()) {
                    String sId = assignment.getStaffId();
                    if (sId != null && !sId.isBlank()) {
                        if (selectedStaff.contains(sId)) {
                            throw new BusinessValidationException("Cannot assign the same staff member twice!");
                        }
                        selectedStaff.add(sId);

                        Staff st = staffService.findById(sId);
                        boolean isBusy = (st != null && st.getStatus() == Staff.Status.BUSY)
                                || orderService.isStaffBusyOnAnotherOrder(sId, null);
                        if (isBusy) {
                            String name = (st != null) ? st.getName() : sId;
                            throw new BusinessValidationException("Staff member " + name + " is already BUSY!");
                        }
                    }
                }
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
        model.addAttribute("order", order);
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
        model.addAttribute("menuItems", menuItemService.getAll());
        model.addAttribute("staffList", staffService.getAllStaff());
        return "order/form";
    }

    @PostMapping("/edit")
    public String updateOrder(@Valid @ModelAttribute("order") Order order,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("menuItems", menuItemService.getAll());
            model.addAttribute("staffList", staffService.getAllStaff());
            return "order/form";
        }
        try {
            List<OrderLine> updatedLines = new ArrayList<>();
            if (order.getOrderLines() != null) {
                for (OrderLine line : order.getOrderLines()) {
                    if (line.getMenuItemId() != null && !line.getMenuItemId().isBlank()) {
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
            if (order.getAssignments() != null) {
                for (OrderAssignment assignment : order.getAssignments()) {
                    if (assignment.getStaffId() != null && !assignment.getStaffId().isBlank()) {
                        if (assignment.getId() == null || assignment.getId().isBlank()) {
                            updatedAssignments.add(new OrderAssignment(order.getId(), assignment.getStaffId()));
                        } else {
                            assignment.setOrderId(order.getId());
                            updatedAssignments.add(assignment);
                        }
                    }
                }
            }
            order.setAssignments(updatedAssignments);

            orderService.update(order);
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.order", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("menuItems", menuItemService.getAll());
            model.addAttribute("staffList", staffService.getAllStaff());
            return "order/form";
        }
        return "redirect:/order";
    }
}
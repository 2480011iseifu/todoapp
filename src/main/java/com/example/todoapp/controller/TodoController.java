package com.example.todoapp.controller;

import com.example.todoapp.model.Todo;
import com.example.todoapp.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TodoController {

    @Autowired
    private TodoService todoService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("todoItems", todoService.getTodosByStatus(Todo.Status.TODO));
        model.addAttribute("workingItems", todoService.getTodosByStatus(Todo.Status.WORKING));
        model.addAttribute("doneItems", todoService.getTodosByStatus(Todo.Status.DONE));
        model.addAttribute("newTodo", new Todo());
        return "index";
    }

    @PostMapping("/todo/add")
    public String addTodo(@ModelAttribute Todo todo,
                          @RequestParam("status") String status,
                          RedirectAttributes redirectAttributes) {
        try {
            todo.setStatus(Todo.Status.valueOf(status.toUpperCase()));
            todoService.saveTodo(todo);
            redirectAttributes.addFlashAttribute("success", "Todo added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding todo: " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/todo/{id}/move/{status}")
    @ResponseBody
    public String moveTodo(@PathVariable Long id, @PathVariable String status) {
        try {
            Todo.Status newStatus = Todo.Status.valueOf(status.toUpperCase());
            todoService.updateTodoStatus(id, newStatus);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    @PostMapping("/todo/{id}/delete")
    @ResponseBody
    public String deleteTodo(@PathVariable Long id) {
        try {
            todoService.deleteTodoById(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    @PostMapping("/todo/{id}/priority")
    @ResponseBody
    public String updatePriority(@PathVariable Long id, @RequestParam String priority) {
        try {
            Todo todo = todoService.getTodoById(id).orElse(null);
            if (todo != null) {
                todo.setPriority(Todo.Priority.valueOf(priority.toUpperCase()));
                todoService.saveTodo(todo);
                return "success";
            }
            return "error";
        } catch (Exception e) {
            return "error";
        }
    }
}
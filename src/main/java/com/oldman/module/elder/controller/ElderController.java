package com.oldman.module.elder.controller;

import com.oldman.common.Result;
import com.oldman.module.elder.entity.Elder;
import com.oldman.module.elder.service.ElderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/elders")
public class ElderController {

    private final ElderService elderService;

    public ElderController(ElderService elderService) {
        this.elderService = elderService;
    }

    @GetMapping
    public Result<Page<Elder>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long caregiverId,
            @RequestParam(required = false) String healthStatus,
            @RequestParam(required = false) Integer status,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return Result.ok(elderService.page(keyword, caregiverId, healthStatus, status, pageable));
    }

    @GetMapping("/caregiver/{caregiverId}")
    public Result<List<Elder>> listByCaregiver(@PathVariable Long caregiverId) {
        return Result.ok(elderService.listByCaregiver(caregiverId));
    }

    @GetMapping("/{id}")
    public Result<Elder> getById(@PathVariable Long id) {
        return Result.ok(elderService.getById(id));
    }

    @PostMapping
    public Result<Elder> create(@Valid @RequestBody Elder elder) {
        return Result.ok(elderService.create(elder));
    }

    @PutMapping("/{id}")
    public Result<Elder> update(@PathVariable Long id, @Valid @RequestBody Elder elder) {
        return Result.ok(elderService.update(id, elder));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        elderService.delete(id);
        return Result.ok();
    }
}

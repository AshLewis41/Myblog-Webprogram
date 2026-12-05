package com.myblog.controller;

import com.myblog.dto.Result;
import com.myblog.model.Experience;
import com.myblog.service.ExperienceService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 经历前台:收参数 → 喊 Service → 套 Result 送客。
 * 一行 SQL 不出现,一处裸对象不返回 —— 和 ArticleController 同一套规矩。
 */
@RestController
@RequestMapping("/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    /** 新增:POST /experiences  body {"year":2025,"title":"...","category":"项目","description":"..."} */
    @PostMapping
    public Result<Experience> create(@RequestBody Experience experience) {
        return Result.ok(experienceService.create(experience));
    }

    /** 时间轴:GET /experiences —— 已按"年份降序 + 同年内新的在前"排好 */
    @GetMapping
    public Result<List<Experience>> list() {
        return Result.ok(experienceService.listAll());
    }

    /** 读单条:GET /experiences/{id}(找不到由 advice 统一变 404 JSON) */
    @GetMapping("/{id}")
    public Result<Experience> getOne(@PathVariable Long id) {
        return Result.ok(experienceService.getById(id));
    }

    /** 修改:PUT /experiences/{id} */
    @PutMapping("/{id}")
    public Result<Experience> update(@PathVariable Long id, @RequestBody Experience patch) {
        return Result.ok(experienceService.update(id, patch));
    }

    /** 删除:DELETE /experiences/{id},成功返回 code=0、data=null */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        experienceService.delete(id);
        return Result.ok(null);
    }
}
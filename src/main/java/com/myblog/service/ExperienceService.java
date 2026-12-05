
package com.myblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.myblog.mapper.ExperienceMapper;
import com.myblog.model.Experience;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * 经历业务员(Mapper 直达,与 MessageService / ArticleService 同一门派)
 *
 * 职责:校验、排序、找不到怎么办。
 * 不写 SQL,不碰 HTTP —— 找不到只负责"喊一声",翻译成 404 是门口的事。
 */
@Service
public class ExperienceService {

    private final ExperienceMapper experienceMapper;

    public ExperienceService(ExperienceMapper experienceMapper) {
        this.experienceMapper = experienceMapper;
    }

    /** 新增:POST /experiences */
    public Experience create(Experience experience) {
        check(experience);
        if (experience.getCreatedAt() == null) {
            experience.setCreatedAt(LocalDateTime.now());
        }
        experienceMapper.insert(experience);   // 自增 id 由 MySQL 回填
        return experience;
    }

    /** 读单条:GET /experiences/{id} */
    public Experience getById(Long id) {
        return Optional.ofNullable(experienceMapper.selectById(id))
                .orElseThrow(() -> new NoSuchElementException("experience not found"));
    }

    /**
     * 时间轴全量:GET /experiences
     * ★ 本作业的核心三行 —— 年份降序,同年内新的在前,id 兜底保证顺序稳定。
     * 排序发生在 MySQL 里,前端只负责"把相邻的同一年归成一组"。
     */
    public List<Experience> listAll() {
        LambdaQueryWrapper<Experience> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(Experience::getYear)
                .orderByDesc(Experience::getCreatedAt)
                .orderByDesc(Experience::getId);
        return experienceMapper.selectList(qw);
    }

    /** 修改:PUT /experiences/{id} —— 只覆盖前端传过来的字段 */
    public Experience update(Long id, Experience patch) {
        Experience existing = getById(id);          // 顺便复用"找不到就抛"的逻辑
        if (patch.getYear() != null) {
            existing.setYear(patch.getYear());
        }
        if (patch.getTitle() != null) {
            existing.setTitle(patch.getTitle());
        }
        if (patch.getCategory() != null) {
            existing.setCategory(patch.getCategory());
        }
        if (patch.getDescription() != null) {
            existing.setDescription(patch.getDescription());
        }
        check(existing);                            // 改完之后也得是合法的
        experienceMapper.updateById(existing);
        return existing;
    }

    /** 删除:DELETE /experiences/{id};删不到(0 行)也视为找不到 */
    public void delete(Long id) {
        if (experienceMapper.deleteById(id) == 0) {
            throw new NoSuchElementException("experience not found");
        }
    }

    /** 三个必填字段的校验,集中一处,新增和修改共用 */
    private void check(Experience e) {
        if (e.getYear() == null || e.getYear() < 1900 || e.getYear() > 2100) {
            throw new IllegalArgumentException("year 必须是 1900 到 2100 之间的年份");
        }
        if (e.getTitle() == null || e.getTitle().isBlank()) {
            throw new IllegalArgumentException("title 不能为空");
        }
        if (e.getCategory() == null || e.getCategory().isBlank()) {
            throw new IllegalArgumentException("category 不能为空");
        }
    }
}
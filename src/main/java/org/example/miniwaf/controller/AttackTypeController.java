package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.AttackType;
import org.example.miniwaf.service.impl.AttackTypeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attacktype")
public class AttackTypeController {

    private final AttackTypeService attackTypeService;

    public AttackTypeController(AttackTypeService attackTypeService) {
        this.attackTypeService = attackTypeService;
    }

    /** 查询列表 */
    @GetMapping("/lists")
    public ApiResponse<List<AttackType>> list() {
        return ApiResponse.success(attackTypeService.getAttackTypeLists());
    }

    /** 查询单个 */
    @GetMapping("/get")
    public ApiResponse<AttackType> get(@RequestParam int id) {
        return ApiResponse.success(attackTypeService.getAttackTypeById(id));
    }

    /** 新增 */
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody AttackType attackType) {
        attackTypeService.addAttackType(attackType);
        return ApiResponse.success();
    }

    /** 更新 */
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody AttackType attackType) {
        attackTypeService.updateAttackType(attackType);
        return ApiResponse.success();
    }

    /** 删除 */
    @GetMapping("/delete")
    public ApiResponse<Void> delete(@RequestParam int id) {
        attackTypeService.deleteAttackType(id);
        return ApiResponse.success();
    }
}

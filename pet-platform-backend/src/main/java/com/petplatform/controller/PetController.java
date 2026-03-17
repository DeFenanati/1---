package com.petplatform.controller;

import com.petplatform.common.result.Result;
import com.petplatform.dto.PetDTO;
import com.petplatform.service.PetInfoService;
import com.petplatform.vo.PetVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物档案控制器
 */
@Tag(name = "宠物管理", description = "宠物档案CRUD")
@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {

    private final PetInfoService petInfoService;

    @Operation(summary = "添加宠物")
    @PostMapping
    public Result<Void> addPet(@Valid @RequestBody PetDTO dto) {
        petInfoService.addPet(dto);
        return Result.success();
    }

    @Operation(summary = "更新宠物信息")
    @PutMapping("/{id}")
    public Result<Void> updatePet(@PathVariable Long id, @Valid @RequestBody PetDTO dto) {
        petInfoService.updatePet(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除宠物")
    @DeleteMapping("/{id}")
    public Result<Void> deletePet(@PathVariable Long id) {
        petInfoService.deletePet(id);
        return Result.success();
    }

    @Operation(summary = "获取宠物详情")
    @GetMapping("/{id}")
    public Result<PetVO> getPetDetail(@PathVariable Long id) {
        return Result.success(petInfoService.getPetDetail(id));
    }

    @Operation(summary = "获取我的宠物列表")
    @GetMapping("/my")
    public Result<List<PetVO>> getMyPets() {
        return Result.success(petInfoService.getMyPets());
    }
}

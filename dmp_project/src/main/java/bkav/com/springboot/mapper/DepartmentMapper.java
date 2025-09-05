package bkav.com.springboot.mapper;

import bkav.com.springboot.models.Dto.DeptInsertDto;
import bkav.com.springboot.models.Entities.Departments;

public class DepartmentMapper {

    public static DeptInsertDto toDto(Departments entity) {
        if (entity == null) return null;

        DeptInsertDto dto = new DeptInsertDto();

        dto.setId(entity.getId());
        dto.setCode(entity.getCode());
        dto.setDomain(entity.getDomain());
        dto.setName(entity.getName());
        dto.setUnit_Level(entity.getUnit_Level());
        dto.setParent_Id(entity.getParent_Id());
        dto.setDepartmenTextId(entity.getDepartmenTextId());
        dto.setDepartmentPath(entity.getDepartmentPath());
        dto.setShortName(entity.getShortName());
        dto.setStatus(entity.getStatus());
        dto.setCreate_Time(entity.getCreate_Time());
        dto.setModify_Time(entity.getModify_Time());
        dto.setCreateBy(entity.getCreateBy());
        dto.setUpdateBy(entity.getUpdateBy());
        dto.setLevel(entity.getLevel());
        dto.setDicstrinstCode(entity.getDicstrinstCode());
        dto.setObjectGuid(entity.getObjectGuid());
        dto.setUserManager(entity.getUserManager());
        dto.setProvinceCode(entity.getProvinceCode());
        dto.setIsDelete(entity.getIsDelete());
        dto.setDeptFullName(entity.getDeptFullName());

        return dto;
    }

    public static Departments toEntity(DeptInsertDto dto) {
        if (dto == null) return null;

        Departments entity = new Departments();

        entity.setId(dto.getId());
        entity.setCode(dto.getCode());
        entity.setDomain(dto.getDomain());
        entity.setName(dto.getName());
        entity.setUnit_Level(dto.getUnit_Level());
        entity.setParent_Id(dto.getParent_Id());
        entity.setDepartmenTextId(dto.getDepartmenTextId());
        entity.setDepartmentPath(dto.getDepartmentPath());
        entity.setShortName(dto.getShortName());
        entity.setStatus(dto.getStatus());
        entity.setCreate_Time(dto.getCreate_Time());
        entity.setModify_Time(dto.getModify_Time());
        entity.setCreateBy(dto.getCreateBy());
        entity.setUpdateBy(dto.getUpdateBy());
        entity.setLevel(dto.getLevel());
        entity.setDicstrinstCode(dto.getDicstrinstCode());
        entity.setObjectGuid(dto.getObjectGuid());
        entity.setUserManager(dto.getUserManager());
        entity.setProvinceCode(dto.getProvinceCode());
        entity.setIsDelete(dto.getIsDelete());
        entity.setDeptFullName(dto.getDeptFullName());

        return entity;
    }
}

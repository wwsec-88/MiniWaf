package org.example.miniwaf.mapper;

import org.example.miniwaf.model.entity.CertInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CertInfoMapper {
    int insert(CertInfo cert);
    int delete(@Param("certId") Integer certId);
    List<CertInfo> listAll();
}



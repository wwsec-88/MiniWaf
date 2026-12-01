package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.CertInfoMapper;
import org.example.miniwaf.model.entity.CertInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertService {
    private final CertInfoMapper certInfoMapper;

    public CertService(CertInfoMapper certInfoMapper) {
        this.certInfoMapper = certInfoMapper;
    }

    public List<CertInfo> listAll(){ return certInfoMapper.listAll(); }

    public int insert(CertInfo cert){ return certInfoMapper.insert(cert); }

    public int delete(Integer certId){ return certInfoMapper.delete(certId); }
}



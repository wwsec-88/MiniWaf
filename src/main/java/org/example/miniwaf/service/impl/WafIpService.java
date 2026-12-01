package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.WafIpMapper;
import org.example.miniwaf.model.entity.WafIp;

import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.example.miniwaf.util.IpUtil;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class WafIpService {
    private final WafIpMapper wafIpMapper;
//    @Autowired
//    private RedisService redisService;

    // 黑名单内存缓存：siteId -> List<WafIpList>
    private Map<Integer, List<WafIp>> ipListBlockCache = new ConcurrentHashMap<>();
    // 白名单内存缓存：siteId -> List<WafIpList>
    private Map<Integer, List<WafIp>> ipListWhiteCache = new ConcurrentHashMap<>();
    private final WafSiteStatusManager wafSiteStatusManager;

    public WafIpService(WafIpMapper wafIpMapper, WafSiteStatusManager wafSiteStatusManager) {
        this.wafIpMapper = wafIpMapper;
        this.wafSiteStatusManager = wafSiteStatusManager;
    }

    public int addIpRule(WafIp wafIp){

        int result=wafIpMapper.insertWafIp(wafIp);
        // 更新缓存
        reloadWafIp();

        return result;
    }

    public int updateIpRule(WafIp wafIp){
        int result=wafIpMapper.updateWafIp(wafIp);
        // 更新缓存
        reloadWafIp();
        return result;
    }

    public int deleteIpRule(int id){
        int result=wafIpMapper.deleteWafIpById(id);
        // 更新缓存
        reloadWafIp();

        return result;
    }

    public List<WafIp> getIpAllList(Map<String,Object> params){
        return wafIpMapper.findAll(params);
    }

    public List<WafIp> getIpEnableList(int siteId,int type){
        return wafIpMapper.findEnabledByListType(siteId,type);
    }

    public boolean isIpBlocked(String ip, String siteId) {
        return isIpMatchInCache(ip, siteId, ipListBlockCache);
    }

    public boolean isIpWhited(String ip, String siteId) {
        return isIpMatchInCache(ip, siteId, ipListWhiteCache);
    }

    /**
     * 在内存缓存中匹配 IP：合并全局(0)与站点名单。
     * 使用新 List 合并，不修改缓存对象本身（缓存列表并发共享，原地 addAll 会重复膨胀）。
     */
    private boolean isIpMatchInCache(String ip, String siteId, Map<Integer, List<WafIp>> cache) {
        Integer sid = null;
        try {
            sid = Integer.valueOf(String.valueOf(siteId));
        } catch (Exception ignore) {
        }

        List<WafIp> merged = new java.util.ArrayList<>();
        List<WafIp> global = cache.get(0);
        if (global != null) {
            merged.addAll(global);
        }
        if (sid != null) {
            List<WafIp> site = cache.get(sid);
            if (site != null) {
                merged.addAll(site);
            }
        }
        for (WafIp wafIp : merged) {
            if (wafIp != null && IpUtil.isIpMatch(ip, wafIp.getIpAddress())) {
                return true;
            }
        }
        return false;
    }

    public void reloadWafIp(){
        Map<Integer, List<WafIp>> newIpListBlockCache = new ConcurrentHashMap<>();
        Map<Integer, List<WafIp>> newIpListWhiteCache = new ConcurrentHashMap<>();
        List<WafIp> ipList = wafIpMapper.findEnabledByListType(0,1); //获取全局白名单
        newIpListWhiteCache.put(0,ipList);
        List<WafIp> ipList1 = wafIpMapper.findEnabledByListType(0,2); //获取全局黑名单
        newIpListBlockCache.put(0,ipList1);
        Integer[] siteIds = wafSiteStatusManager.getRunningSiteIds();
        for (Integer siteId : siteIds) {
            List<WafIp> ipListWhite = wafIpMapper.findEnabledByListType(siteId,1); //获取站点白名单
            newIpListWhiteCache.put(siteId,ipListWhite);
            List<WafIp> ipListBlock = wafIpMapper.findEnabledByListType(siteId,2); //获取站点黑名单
            newIpListBlockCache.put(siteId,ipListBlock);
        }
        ipListBlockCache=newIpListBlockCache;
        ipListWhiteCache=newIpListWhiteCache;
    }

}

package org.example.miniwaf;

import org.example.miniwaf.mapper.WafSiteMapper;
import org.example.miniwaf.service.inf.WafRuleServiceInf;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest
class MiniWafApplicationTests {

//    @Autowired
//    WafSiteMapper wafSiteMapper;
//    @Autowired
//    WafRuleServiceInf ruleService1;
//    @Autowired
//    WafRuleServiceInf ruleService2;

//    @Test
//    void contextLoads() {
//    }
//
//    @Test
//    public void test() {
////
////        WafSite wafSiteBySiteId = wafSiteMapper.getWafSiteBySiteId(1);
////        System.out.println(wafSiteBySiteId);
////        List<WafSite> wafSites = wafSiteMapper.getWafSites();
////        System.out.println(wafSites);
////        System.out.println(ruleService1);
////        System.out.println(ruleService2);
//
//        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//        String password = "123456";
//        System.out.println(passwordEncoder.encode(password));
//        System.out.println(System.getProperty("user.dir"));
//
//    }


}

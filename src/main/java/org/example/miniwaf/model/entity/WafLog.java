package org.example.miniwaf.model.entity;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.util.CharsetUtil;
import lombok.Data;
import org.example.miniwaf.util.SmartDecoder;

@Data
public class WafLog {
    private String logId;           //日志id UUID格式
    private Integer siteId;             //站点id
    private String sourceIp;        //请求源ip
    private String sourcePort;        //请求源端口
    private String requestMethod;   //请求模式
    private String host;            //Host
    private String uri;             //请求uri
    private String requestHeaders;  //请求头
    private String requestBody;     //请求体
    private String responseHeader;  //响应头
    private String responseBody;    //响应体
    private Integer responseStatus;     //响应状态码
    private Integer attackType;         //攻击类型
    private Integer dangerLevel;        //危险等级
    private String sourceCity;      // 源IP所在城市（如 北京市）
    private Long logTime;           //攻击时间 时间戳
    private Integer ruleId;             //击中规则id
    private String action;          //响应动作

    public WafLog(){}
    public WafLog(FullHttpRequest request,String sourceIp,String sourcePort){
        this.logId=java.util.UUID.randomUUID().toString();
        this.sourceIp=sourceIp;
        this.sourcePort=sourcePort;
        this.requestMethod=request.method().name();
        this.host=request.headers().get("Host");
        this.uri=request.uri();
        this.requestHeaders= SmartDecoder.getRawHeaders(request.headers());
        // 获取请求体内容（防止过长）
        String body = request.content().toString(CharsetUtil.UTF_8);
        int maxLen = 1024;  // 最多记录 1024 字符
        if (body.length() > maxLen) {
            body = body.substring(0, maxLen) + "...(truncated)";
        }
        this.requestBody=body;
    }
    @Override
    public String toString(){
        return "logId:"+logId + " siteId:"+siteId + " sourceIp:"+sourceIp + " requestMethod:"+requestMethod + " host:"+host + " uri:"+uri + " requestHeaders:"+requestHeaders + " requestBody:"+requestBody + " responseHeader:"+responseHeader + " responseBody:"+responseBody + " attackType:"+attackType + " dangerLevel:"+dangerLevel + " logTime:"+logTime + " ruleId:"+ruleId + " action:"+action;
    }
}

package com.yzy.hitch.stroke.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yzy.hitch.commons.domin.bo.RoutePlanResultBO;
import com.yzy.hitch.commons.utils.HttpClientUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.yzy.hitch.commons.domin.bo.TextValue;
@Component
public class BaiduMapClient {
    @Value("${baidu.map.api}")
    private String api;
    @Value("${baidu.map.ak}")
    private String ak;

    private final static Logger logger = LoggerFactory.getLogger(BaiduMapClient.class);

    //TODO:任务3.2-调百度路径计算两点间的距离，和预估抵达时长
    public RoutePlanResultBO pathPlanning(String origins, String destinations) {
        RoutePlanResultBO resultBO = new RoutePlanResultBO();
        try {
            // 构建请求参数
            Map<String, String> params = new HashMap<>();
            params.put("origins", origins);
            params.put("destinations", destinations);
            params.put("ak", ak);
            params.put("coord_type", "bd09ll");

            // 发送HTTP请求
            String response = HttpClientUtils.doGet(api, params);

            // 解析响应结果
            JSONObject jsonResponse = JSON.parseObject(response);

            if (jsonResponse.getInteger("status") == 0) {
                JSONArray resultArray = jsonResponse.getJSONArray("result");
                if (resultArray != null && resultArray.size() > 0) {
                    JSONObject firstResult = resultArray.getJSONObject(0);

                    // 获取距离（米）
                    JSONObject distanceObj = firstResult.getJSONObject("distance");
                    if (distanceObj != null) {
                        // 创建TextValue对象
                        TextValue distance = new TextValue();
                        distance.setText(distanceObj.getString("text"));
                        distance.setValue(distanceObj.getInteger("value"));
                        resultBO.setDistance(distance);
                    }

                    // 获取时间（秒）
                    JSONObject durationObj = firstResult.getJSONObject("duration");
                    if (durationObj != null) {
                        // 创建TextValue对象
                        TextValue duration = new TextValue();
                        duration.setText(durationObj.getString("text"));
                        duration.setValue(durationObj.getInteger("value"));
                        resultBO.setDuration(duration);
                    }
                }
            } else {
                logger.error("百度地图API调用失败: {}", jsonResponse.getString("message"));
                throw new RuntimeException("路径规划失败: " + jsonResponse.getString("message"));
            }

        } catch (Exception e) {
            logger.error("调用百度地图路径规划接口异常", e);
            throw new RuntimeException("路径规划服务异常", e);
        }
        return resultBO;
    }

}

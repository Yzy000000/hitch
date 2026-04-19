package com.yzy.hitch.modules.po;

import com.yzy.hitch.commons.domin.po.PO;
import com.yzy.hitch.modules.vo.LocationVO;

import java.io.Serializable;
import java.util.Date;

/**
 * 位置PO
 */
public class LocationPO implements Serializable, PO {
    /**
     * 行程ID
     */
    private String trapId;
    /**
     * 经度
     */
    private String lng;
    /**
     * 维度
     */
    private String lat;

    /**
     * 时间
     */
    private Date time;


    public String getTrapId() {
        return trapId;
    }

    public void setTrapId(String trapId) {
        this.trapId = trapId;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    @Override
    public Class getVO() {
        return LocationVO.class;
    }
}

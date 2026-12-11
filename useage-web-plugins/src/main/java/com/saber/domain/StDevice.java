package com.saber.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 设备表 st_device
 *
 * <p>一台设备 = 一个浏览器实例（Chrome on Windows / Chrome on Mac）。</p>
 *
 * @author saber
 */
@Data
@TableName("st_device")
public class StDevice {

    /** 主键，自增 */
    @TableId(value = "device_id", type = IdType.AUTO)
    private Long deviceId;

    /** 所属用户 */
    private Long userId;

    /** 设备名称 **/
    private String name;

    /** 逻辑删除：0 正常 1 删除 */
    @TableLogic
    private Integer deleted;
}

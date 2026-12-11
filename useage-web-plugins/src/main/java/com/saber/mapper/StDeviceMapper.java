package com.saber.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saber.domain.StDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备 Mapper
 *
 * <p>用显式 SQL 查询，不依赖 lambda 缓存。</p>
 *
 * @author saber
 */
@Mapper
public interface StDeviceMapper extends BaseMapper<StDevice> {

    /**
     * 查某用户的设备列表
     *
     * @param userId 用户ID
     * @return 设备列表；没有返回空集合
     */
    @Select("""
            SELECT device_id, user_id, name
            FROM st_device
            WHERE user_id = #{userId}
              AND deleted = 0
            ORDER BY device_id
            """)
    List<StDevice> selectByUserId(@Param("userId") Long userId);
}

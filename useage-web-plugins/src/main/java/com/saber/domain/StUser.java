package com.saber.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表 st_user
 *
 * @author saber
 */
@Data
@TableName("st_user")
public class StUser {

    /** 主键，自增 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 账号（登录用） */
    private String account;

    /** 密码 */
    private String password;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 逻辑删除：0 正常 1 删除 */
    @TableLogic
    private Integer deleted;

    /** 登录令牌 */
    private String token;
}

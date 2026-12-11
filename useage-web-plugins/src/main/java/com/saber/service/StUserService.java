package com.saber.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.saber.domain.StUser;

/**
 * 用户 Service
 * @author saber
 */
public interface StUserService extends IService<StUser> {

    /**
     * 用 token 换用户ID
     *
     * @return 用户ID；token 为空或不存在返回 null
     */
    Long getUserIdByToken(String token);

}

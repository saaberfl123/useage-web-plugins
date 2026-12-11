package com.saber.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.saber.domain.StUser;
import com.saber.exception.UnUsefulTokenException;
import com.saber.mapper.StUserMapper;
import com.saber.service.StUserService;
import org.springframework.stereotype.Service;

/**
 * 用户 Service 实现
 *
 * @author saber
 */
@Service
public class StUserServiceImpl extends ServiceImpl<StUserMapper, StUser> implements StUserService {

    private final StUserMapper mapper;

    public StUserServiceImpl(StUserMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Long getUserIdByToken(String token) {
        if (token == null || token.isBlank()) {throw new UnUsefulTokenException();}
        StUser user=mapper.selectOne(new QueryWrapper<StUser>().eq("token",token).select("id"));
        if(user==null||user.getId()==null)throw new UnUsefulTokenException();
        return user.getId();
    }
}

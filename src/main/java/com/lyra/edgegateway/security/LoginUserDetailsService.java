package com.lyra.edgegateway.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lyra.edgegateway.entity.SysUser;
import com.lyra.edgegateway.mapper.SysRoleMapper;
import com.lyra.edgegateway.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoginUserDetailsService implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Spring Security 登录认证会调用这里，根据用户名加载用户和 BCrypt 密码。
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("limit 1"));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在：" + username);
        }
        // RBAC 简化模型：用户通过 sys_user_role 关联多个角色。
        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        return new LoginUser(user, roles);
    }
}

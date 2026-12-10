package com.devsuperior.demo.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsuperior.demo.dto.UserDto;
import com.devsuperior.demo.entities.Role;
import com.devsuperior.demo.entities.User;
import com.devsuperior.demo.projections.UserDetailsProjection;
import com.devsuperior.demo.repositories.UserRepository;

@Service 
public class UserService implements UserDetailsService{

    @Autowired 
    UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        List<UserDetailsProjection> usuarioComRoles = repository.searchUserAndRolesByEmail(username);

        if (usuarioComRoles.size() == 0)    {
                throw new UsernameNotFoundException("Usuário Inexistente");
        }

        User user = new User();
        user.setEmail(username);
        user.setPassword(usuarioComRoles.get(0).getPassword());
        for (UserDetailsProjection projection : usuarioComRoles)    {
            user.addRole(new Role(projection.getRoleId(), projection.getAuthority()));
        }

        return user;
    }

    protected User autenticado()    {

        try {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwtPrincipal = (Jwt) authentication.getPrincipal();
        String username = jwtPrincipal.getClaim("username");

        return repository.findByEmail(username).get();
        }
        catch (Exception e) {
            throw new UsernameNotFoundException("Usuário não encontrado");
        }
    }

    @Transactional(readOnly = true)
    public UserDto getMe()  {
        User user = autenticado();
        return new UserDto(user);
    }
}

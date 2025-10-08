package com.epam.edp.demo.security;

import com.epam.edp.demo.aws_dynamodb_s3.UserServiceAWS;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService
{
    @Autowired
    private UserServiceAWS userServiceAWS;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userServiceAWS.findByEmail(username).orElseThrow(()-> new UsernameNotFoundException("User Not Found"));
    }
}

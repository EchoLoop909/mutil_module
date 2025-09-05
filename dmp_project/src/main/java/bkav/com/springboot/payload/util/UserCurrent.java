package bkav.com.springboot.payload.util;

import bkav.com.springboot.models.Entities.User;
import bkav.com.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class UserCurrent {
    @Autowired
    private UserRepository userRepository;

    public User getUser(){
//        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        User user = userRepository.findUserByName(userDetails.getUsername());
//        Long id = user.getId();
        User results = userRepository.findUserById(45L);
        System.out.printf("results: "+ results);
        return results;
    }
}

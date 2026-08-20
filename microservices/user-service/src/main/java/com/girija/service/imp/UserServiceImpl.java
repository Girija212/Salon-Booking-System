package com.girija.service.imp;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import com.girija.exception.UserException;
import com.girija.model.User;
import com.girija.repository.UserRepository;
import com.girija.service.UserService;



@Service

public class UserServiceImpl implements UserService{
    
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(User user) {
        return userRepository.save(user);
        
    }

    @Override
    public User getUserById(Long id) throws UserException {
            Optional<User> otp = userRepository.findById(id);
            if (otp.isPresent()) {
                return otp.get();
            }
                throw new UserException("User not found");            
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) throws UserException {
        Optional<User> otp = userRepository.findById(id);
        if (otp.isEmpty()) {
                throw new UserException("User not found");
            }
        userRepository.deleteById(otp.get().getId());

    }

    @Override
    public User updateUser(Long id, User user) throws UserException {
        Optional<User> otp = userRepository.findById(id);
        if (otp.isEmpty()) {
                throw new  UserException("User not found");
        }
        User existingUser = otp.get();

        existingUser.setFullname(user.getFullname());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());

        return userRepository.save(existingUser);
    }

   
}

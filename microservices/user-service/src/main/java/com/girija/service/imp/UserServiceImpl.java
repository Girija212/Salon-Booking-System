package com.girija.service.imp;

import java.util.List;

import org.springframework.stereotype.Service;
import com.girija.exception.UserException;
import com.girija.model.User;
import com.girija.payload.dto.KeycloakUserinfo;
import com.girija.repository.UserRepository;
import com.girija.service.KeycloakService;
import com.girija.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final KeycloakService keycloakService;

    public UserServiceImpl(UserRepository userRepository, KeycloakService keycloakService) {
        this.userRepository = userRepository;
        this.keycloakService = keycloakService;
    }

    @Override
    public User createUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public User getUserById(Long id) throws UserException {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserException("User not found"));
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) throws UserException {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserException("User not found"));
        userRepository.deleteById(existingUser.getId());
    }

    @Override
    public User updateUser(Long id, User user) throws UserException {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserException("User not found"));

        existingUser.setFullname(user.getFullname());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());

        return userRepository.save(existingUser);
    }

    @Override
    public User getUserFromJwt(String jwt) throws Exception {

        KeycloakUserinfo userinfo = keycloakService.fetchUserProfileByJwt(jwt);
        return userRepository.findByEmail(userinfo.getEmail())
                .orElseThrow(() -> new UserException("User not found"));
    }
}
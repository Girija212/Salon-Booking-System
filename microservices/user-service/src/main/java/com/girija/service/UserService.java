package com.girija.service;

import java.util.List;

import com.girija.exception.UserException;
import com.girija.model.User;

public interface UserService {
    User createUser(User user);
    User getUserById(Long id) throws UserException;
    List <User> getAllUser();
    void deleteUser(Long id) throws UserException;
    User updateUser(Long id, User user) throws UserException;
    User getUserFromJwt(String jwt) throws Exception;
}

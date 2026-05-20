package com.itk.onlinestore.service;

import com.itk.onlinestore.dto.UserRequest;
import com.itk.onlinestore.entity.User;
import com.itk.onlinestore.exception.DuplicateResourceException;
import com.itk.onlinestore.exception.ResourceNotFoundException;
import com.itk.onlinestore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findWithOrdersById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    @Transactional
    public User createUser(UserRequest request) {
        validateUniqueFields(request.getEmail(), request.getIdentifier(), null);
        User user = new User();
        applyRequest(user, request);
        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        validateUniqueFields(request.getEmail(), request.getIdentifier(), id);
        applyRequest(user, request);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        userRepository.delete(user);
    }

    private void applyRequest(User user, UserRequest request) {
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setIdentifier(request.getIdentifier());
    }

    private void validateUniqueFields(String email, String identifier, Long userId) {
        boolean emailExists = userId == null
                ? userRepository.existsByEmail(email)
                : userRepository.existsByEmailAndIdNot(email, userId);
        if (emailExists) {
            throw new DuplicateResourceException("Email already exists");
        }

        boolean identifierExists = userId == null
                ? userRepository.existsByIdentifier(identifier)
                : userRepository.existsByIdentifierAndIdNot(identifier, userId);
        if (identifierExists) {
            throw new DuplicateResourceException("Identifier already exists");
        }
    }
}

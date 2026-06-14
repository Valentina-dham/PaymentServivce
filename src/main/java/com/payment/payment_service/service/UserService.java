package com.payment.payment_service.service;
import com.payment.payment_service.model.dto.UserRequest;
import com.payment.payment_service.model.entity.User;
import com.payment.payment_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class UserService {
    @Autowired private UserRepository userRepository;
    public User createUser(UserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) throw new RuntimeException("User exists: " + req.getEmail());
        User u = new User();
        u.setFirstName(req.getFirstName()); u.setLastName(req.getLastName());
        u.setEmail(req.getEmail()); u.setPhone(req.getPhone()); u.setAddress(req.getAddress());
        return userRepository.save(u);
    }
    public User getUserById(Long id) { return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found: " + id)); }
    public User getUserByEmail(String email) { return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found: " + email)); }
    public List<User> getAllUsers() { return userRepository.findAll(); }
}
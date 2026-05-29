package ua.opnu.labwork2.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.User;
import ua.opnu.labwork2.exceptions.ConflictOperationException;
import ua.opnu.labwork2.exceptions.DuplicateResourceException;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.repositories.UserRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User saveUser(User user) {
        // перше бізнес правило: унікальність email
        if (user.getEmail() != null) {
            if (user.getId() == null) {
                if (userRepository.existsByEmail(user.getEmail())) {
                    throw new DuplicateResourceException("User with email " + user.getEmail() + " already exists");
                }
            } else {
                User existingUser = userRepository.findById(user.getId()).orElse(null);
                if (existingUser != null && !existingUser.getEmail().equals(user.getEmail())) {
                    if (userRepository.existsByEmail(user.getEmail())) {
                        throw new DuplicateResourceException("Email " + user.getEmail() + " is already taken by another user");
                    }
                }
            }
        }
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with ID " + id + " not found"));

        // третє бізнес правило: неможна видалити юзера с задачами
        if (user.getTasks() != null && !user.getTasks().isEmpty()) {
            throw new ConflictOperationException("Cannot delete user because they are assigned to active tasks");
        }

        userRepository.deleteById(id);
    }
}
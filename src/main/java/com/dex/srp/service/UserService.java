package com.dex.srp.service;

import com.dex.srp.annotation.AuditAction;
import com.dex.srp.domain.EntityStatus;
import com.dex.srp.domain.ErrorCode;
import com.dex.srp.domain.User;
import com.dex.srp.exception.ApiException;
import com.dex.srp.exception.EntityCollisionException;
import com.dex.srp.exception.UserNotFoundException;
import com.dex.srp.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;


    private User getUserOrThrow(long id)
    {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    /**
     * Saves user.
     *
     * @param email user email
     * @param username user username
     * @param age user age
     * @return created user
     */
    @Transactional
    @AuditAction(value = "CREATE_USER", showArguments = false, showResult = false)
    public User save(String email, String username, Integer age) {
        User user = User.builder()
                .email(email)
                .username(username)
                .age(age).build();
        if (userRepository.findUserByUsername(username).isPresent()) {
            throw new ApiException(ErrorCode.RESOURCE_ALREADY_EXISTS, Map.of("username", username));
        }

        if (userRepository.findUserByEmail(email).isPresent()) {
            throw new ApiException(ErrorCode.RESOURCE_ALREADY_EXISTS, Map.of("email", email));
        }

        return userRepository.save(user);
    }

    /**
     * Returns all users.
     *
     * @return list of all users
     */
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Returns user by given identifier.
     *
     * @param id user identifier.
     * @return existing user
     * @throws UserNotFoundException when user with given id does not exist
     */
    @Transactional(readOnly = true)
    public User findById(long id) {
        return getUserOrThrow(id);
    }

    /**
     * Updates mutable user fields.
     *
     * @param id user identifier
     * @param username new username
     * @param age new age
     * @return updated user
     * @throws UserNotFoundException when user with given id does not exist
     */
    @Transactional
    @AuditAction(value = "UPDATE_USER", showResult = false)
    public User update(long id, String username, Integer age) {
        try {
            User user = getUserOrThrow(id);
            if (username != null && !username.equals(user.getUsername())) {
                if (userRepository.findUserByUsername(username).isEmpty()) {
                    user.setUsername(username);
                } else {
                    throw new EntityCollisionException();
                }
            }
            if (age != null && !age.equals(user.getAge())) {
                user.setAge(age);
            }
            return user;
        } catch (OptimisticLockingFailureException e) {
            throw new EntityCollisionException();
        }
    }

    /**
     * Deletes user by identifier.
     *
     * @param id user identifier
     */
    @Transactional
    @AuditAction("DELETE_USER")
    public void delete(long id) {
        User user = getUserOrThrow(id);
        userRepository.delete(user);
    }


    /**
     * Returns user status
     *
     * @param id user identifier
     * @return user status
     */
    @Transactional(readOnly = true)
    public EntityStatus getStatus(long id) {
        return getUserOrThrow(id).getStatus();
    }

    /**
     * Changes user status
     *
     * @param id     user identifier
     * @param status new user status
     */
    @Transactional
    @PreAuthorize("#id == authentication.principal.id || hasRole('ADMIN')")
    @AuditAction("SET_USER_STATUS")
    public void setStatus(long id, EntityStatus status) {

        User user = getUserOrThrow(id);
        user.setStatus(status);
    }

    @Transactional
    public User addYear(long id) {
        User user = getUserOrThrow(id);
        user.setAge(user.getAge() + 1);
        return user;

    }
}

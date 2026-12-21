package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.User;
import java.util.List;

// Repository(Data Tier) -> Data Access Logic and Data Persistence
public interface UserRepository {

    List<User> findAllActive();
    List<User> findAllArchived();
    boolean save(User user);
    boolean update(User user);
    boolean deleteById(int id);
    boolean archiveById(int id);
    boolean restoreById(int id);
    List<User> searchByUsername(String keyword);
    User findById(int id);
    User findByUsername(String username);
    User findByEmail(String email);
    User findByUsernameIncludingArchived(String username);
    User findByEmailIncludingArchived(String email);
}

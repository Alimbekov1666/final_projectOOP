package com.alatoo.lms.service;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.model.StudyGroup;
import com.alatoo.lms.repository.AppUserRepository;
import com.alatoo.lms.repository.StudyGroupRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
public class UserService {
    public static final String ADMIN = "ADMIN";
    public static final String STUDENT = "STUDENT";

    private final AppUserRepository users;
    private final StudyGroupRepository groups;

    public UserService(AppUserRepository users, StudyGroupRepository groups) {
        this.users = users;
        this.groups = groups;
    }

    public static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public AppUser authenticate(String username, String password) {
        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password;
        return users.findByUsername(u)
                .filter(user -> user.getPassword().equals(hash(p)))
                .orElseThrow(() -> new BusinessException("Wrong username or password."));
    }

    public AppUser get(Long id) {
        return users.findById(id).orElseThrow(() -> new BusinessException("User not found."));
    }

    public List<AppUser> students() { return users.findByRoleOrderByFullNameAsc(STUDENT); }

    public List<AppUser> studentsOfGroup(Long groupId) { return users.findByStudyGroupIdOrderByFullNameAsc(groupId); }

    public long studentCount() { return users.countByRole(STUDENT); }

    public List<StudyGroup> groups() { return groups.findAllByOrderByNameAsc(); }

    public StudyGroup group(Long id) {
        return groups.findById(id).orElseThrow(() -> new BusinessException("Group not found."));
    }
}

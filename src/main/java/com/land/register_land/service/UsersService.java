package com.land.register_land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.land.register_land.dto.UsersDTO;
import com.land.register_land.model.AuditLog;
import com.land.register_land.model.Users;
import com.land.register_land.repository.AuditLogRepository;
import com.land.register_land.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UsersService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsersDTO> getAllUsers() {
        return usersRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<UsersDTO> getUserById(Integer id) {
        return usersRepository.findById(id).map(this::toDTO);
    }

    public UsersDTO createUser(UsersDTO userDTO, Integer performedByUserId) {
        Users user = userDTO.toEntity(); // Use DTO's toEntity method
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        Users savedUser = usersRepository.save(user);
        logAudit("users", savedUser.getUserid(), AuditLog.Action.insert, performedByUserId, null, savedUser);
        return toDTO(savedUser);
    }

    public Optional<UsersDTO> updateUser(Integer id, UsersDTO userDTO, Integer performedByUserId) {
        Optional<Users> userOpt = usersRepository.findById(id);
        if (userOpt.isPresent()) {
            Users user = userOpt.get();
            String oldData = toJson(user);
            user.setUsername(userDTO.getUsername());
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            user.setRole(userDTO.getRole());
            Users updatedUser = usersRepository.save(user);
            logAudit("users", id, AuditLog.Action.update, performedByUserId, oldData, updatedUser);
            return Optional.of(toDTO(updatedUser));
        }
        return Optional.empty();
    }

    public boolean deleteUser(Integer id, Integer performedByUserId) {
        Optional<Users> userOpt = usersRepository.findById(id);
        if (userOpt.isPresent()) {
            String oldData = toJson(userOpt.get());
            usersRepository.deleteById(id);
            logAudit("users", id, AuditLog.Action.delete, performedByUserId, oldData, null);
            return true;
        }
        return false;
    }

    public Optional<UsersDTO> getUserByUsername(String username) {
        return Optional.ofNullable(usersRepository.findByUsername(username)).map(this::toDTO);
    }

    private UsersDTO toDTO(Users user) {
        UsersDTO dto = new UsersDTO();
        dto.setUserid(user.getUserid());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        return dto;
    }

    private void logAudit(String tableName, Integer recordId, AuditLog.Action action, Integer performedByUserId, String oldData, Object newData) {
        AuditLog auditLog = new AuditLog();
        auditLog.setTableName(tableName);
        auditLog.setRecordId(recordId);
        auditLog.setAction(action);
        auditLog.setPerformedBy(usersRepository.findById(performedByUserId)
                .orElseThrow(() -> new AccessDeniedException("Invalid user ID: " + performedByUserId)));
        auditLog.setActionDate(LocalDateTime.now());
        auditLog.setOldData(oldData);
        auditLog.setNewData(newData != null ? toJson(newData) : null);
        auditLogRepository.save(auditLog);
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
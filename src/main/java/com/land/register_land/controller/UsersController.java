package com.land.register_land.controller;

import com.land.register_land.dto.UsersDTO;
import com.land.register_land.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UsersController {
    @Autowired
    private UsersService usersService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsersDTO> getAllUsers() {
        return usersService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('STAFF') and #id == authentication.principal.userid) or (hasRole('OWNER') and #id == authentication.principal.userid)")
    public ResponseEntity<UsersDTO> getUserById(@PathVariable Integer id) {
        Optional<UsersDTO> user = usersService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsersDTO> createUser(@RequestBody UsersDTO userDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            return ResponseEntity.ok(usersService.createUser(userDTO, performedByUserId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsersDTO> updateUser(@PathVariable Integer id, @RequestBody UsersDTO userDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            Optional<UsersDTO> updatedUser = usersService.updateUser(id, userDTO, performedByUserId);
            return updatedUser.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id, Authentication authentication) {
        Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
        if (usersService.deleteUser(id, performedByUserId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('STAFF') and #username == authentication.principal.username) or (hasRole('OWNER') and #username == authentication.principal.username)")
    public ResponseEntity<UsersDTO> getUserByUsername(@PathVariable String username) {
        Optional<UsersDTO> user = usersService.getUserByUsername(username);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
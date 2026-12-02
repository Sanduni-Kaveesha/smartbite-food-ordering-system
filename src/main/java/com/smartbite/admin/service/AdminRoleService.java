package com.smartbite.admin.service;

import com.smartbite.auth.entity.Permission;
import com.smartbite.auth.entity.Role;
import com.smartbite.auth.repository.PermissionRepository;
import com.smartbite.auth.repository.RoleRepository;
import com.smartbite.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class AdminRoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public AdminRoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Transactional
    public Role createRole(String name, String description) {
        String normalized = name.toUpperCase().startsWith("ROLE_") ? name.toUpperCase() : "ROLE_" + name.toUpperCase();
        Role role = new Role(normalized, description);
        return roleRepository.save(role);
    }

    @Transactional
    public Role updateRole(Long id, String name, String description) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with ID: " + id));
        if (name != null && !name.isBlank()) {
            role.setName(name);
        }
        if (description != null) {
            role.setDescription(description);
        }
        return roleRepository.save(role);
    }

    @Transactional
    public Role assignPermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with ID: " + roleId));
        List<Permission> perms = permissionRepository.findAllById(permissionIds);
        role.setPermissions(new HashSet<>(perms));
        return roleRepository.save(role);
    }

    @Transactional
    public void deleteRole(Long roleId) {
        roleRepository.deleteById(roleId);
    }
}

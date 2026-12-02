package com.smartbite.admin.controller;

import com.smartbite.admin.service.AdminRoleService;
import com.smartbite.auth.entity.Permission;
import com.smartbite.auth.entity.Role;
import com.smartbite.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminRoleRestController {

    private final AdminRoleService roleService;

    public AdminRoleRestController(AdminRoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<Role>>> getAllRoles() {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getAllRoles()));
    }

    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<List<Permission>>> getAllPermissions() {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getAllPermissions()));
    }

    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<Role>> createRole(
            @RequestBody(required = false) Map<String, String> body,
            @RequestParam(value = "name", required = false) String paramName,
            @RequestParam(value = "description", required = false) String paramDesc) {
        String name = (body != null && body.containsKey("name")) ? body.get("name") : paramName;
        String desc = (body != null && body.containsKey("description")) ? body.get("description") : paramDesc;
        return ResponseEntity.ok(ApiResponse.ok("Role created", roleService.createRole(name, desc != null ? desc : "")));
    }

    @PutMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<Role>> updateRole(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String name = body != null ? body.get("name") : null;
        String desc = body != null ? body.get("description") : null;
        return ResponseEntity.ok(ApiResponse.ok("Role updated", roleService.updateRole(id, name, desc)));
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<String>> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.ok(ApiResponse.ok("Role deleted", "OK"));
    }

    @RequestMapping(value = "/roles/{id}/permissions", method = {RequestMethod.POST, RequestMethod.PUT})
    public ResponseEntity<ApiResponse<Role>> assignPermissions(
            @PathVariable Long id,
            @RequestBody List<Long> permissionIds) {
        return ResponseEntity.ok(ApiResponse.ok("Permissions assigned", roleService.assignPermissions(id, permissionIds)));
    }
}

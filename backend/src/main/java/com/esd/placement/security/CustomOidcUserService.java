package com.esd.placement.security;

import com.esd.placement.entity.Employee;
import com.esd.placement.repository.EmployeeRepository;
import com.esd.placement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {
    private final EmployeeRepository employeeRepository;
    private final StudentRepository studentRepository;

    @Value("${app.admin-department:Outreach}")
    private String adminDepartment;

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser google = super.loadUser(request);
        String email = google.getEmail();
        if (email == null || !Boolean.TRUE.equals(google.getEmailVerified())) {
            throw reject("email_not_verified", "Your Google account email is missing or not verified.");
        }

        Role role = resolveRole(email);
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority(role.authority())),
                google.getIdToken(), google.getUserInfo());
    }

    private Role resolveRole(String email) {
        var employee = employeeRepository.findByEmailIgnoreCase(email);
        if (employee.isPresent()) {
            Employee person = employee.get();
            if (person.getDepartment().getName().equalsIgnoreCase(adminDepartment)) return Role.ADMIN;
            throw reject("not_authorized", "Only Outreach employees and registered students may use this application.");
        }
        if (studentRepository.findByEmailIgnoreCase(email).isPresent()) return Role.USER;
        throw reject("account_not_registered", "This Google account is not registered for placement selection.");
    }

    private static OAuth2AuthenticationException reject(String code, String message) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, message, null), message);
    }
}

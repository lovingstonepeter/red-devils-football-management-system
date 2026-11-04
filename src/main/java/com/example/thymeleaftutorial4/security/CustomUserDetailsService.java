package com.example.thymeleaftutorial4.security;

import com.example.thymeleaftutorial4.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final CoachRepository coachRepository;
    private final TeamDoctorRepository teamDoctorRepository;
    private final TreasurerRepository treasurerRepository;
    private final SecretaryRepository secretaryRepository;
    private final TeamManagerRepository teamManagerRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String trimmed = username.trim();

        // 1. Check Core Users / Admins / Spectators
        var user = userRepository.findByUsername(trimmed);
        if (user.isPresent()) {
            var u = user.get();
            return new User(u.getUsername(), u.getPassword(), u.isActive(), true, true, true,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())));
        }

        // 2. Check Players (Default Role: USER)
        var player = playerRepository.findByUsername(trimmed);
        if (player.isPresent()) {
            var p = player.get();
            return new User(p.getUsername(), p.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + p.getRole().name())));
        }

        // 3. Check Coaches
        var coach = coachRepository.findByUsername(trimmed);
        if (coach.isPresent()) {
            var c = coach.get();
            return new User(c.getUsername(), c.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + c.getRole().name())));
        }

        // 4. Check Team Doctors
        var doctor = teamDoctorRepository.findByUsername(trimmed);
        if (doctor.isPresent()) {
            var d = doctor.get();
            return new User(d.getUsername(), d.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + d.getRole().name())));
        }

        // 5. Check Treasurers
        var treasurer = treasurerRepository.findByUsername(trimmed);
        if (treasurer.isPresent()) {
            var t = treasurer.get();
            return new User(t.getUsername(), t.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + t.getRole().name())));
        }

        // 6. Check Secretaries
        var secretary = secretaryRepository.findByUsername(trimmed);
        if (secretary.isPresent()) {
            var s = secretary.get();
            return new User(s.getUsername(), s.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + s.getRole().name())));
        }

        // 7. Check Team Managers
        var manager = teamManagerRepository.findByUsername(trimmed);
        if (manager.isPresent()) {
            var m = manager.get();
            return new User(m.getUsername(), m.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + m.getRole().name())));
        }

        throw new UsernameNotFoundException("Invalid credentials for username: " + username);
    }
}
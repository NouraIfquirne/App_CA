package ma.damanecash.dashboard.controller;

import ma.damanecash.dashboard.dto.ChangePasswordRequestDTO;
import ma.damanecash.dashboard.dto.LoginRequestDTO;
import ma.damanecash.dashboard.dto.LoginResponseDTO;
import ma.damanecash.dashboard.dto.UserInfoDTO;
import ma.damanecash.dashboard.entity.Utilisateur;
import ma.damanecash.dashboard.repository.UtilisateurRepository;
import ma.damanecash.dashboard.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
                           UtilisateurRepository utilisateurRepository,
                           PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO requete) {
        if (requete.getNomUtilisateur() == null || requete.getNomUtilisateur().isBlank()
                || requete.getMotDePasse() == null || requete.getMotDePasse().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Nom d'utilisateur et mot de passe requis."));
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            requete.getNomUtilisateur().trim(),
                            requete.getMotDePasse())
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Identifiants incorrects"));
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByNomUtilisateurAndActifTrue(requete.getNomUtilisateur().trim())
                .orElseThrow();

        String token = jwtUtil.genererToken(utilisateur.getNomUtilisateur());

        return ResponseEntity.ok(new LoginResponseDTO(
                token, utilisateur.getNomUtilisateur(), utilisateur.getNomComplet()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<UserInfoDTO> me(@AuthenticationPrincipal UserDetails userDetails) {
        Utilisateur utilisateur = utilisateurRepository
                .findByNomUtilisateurAndActifTrue(userDetails.getUsername())
                .orElseThrow();

        return ResponseEntity.ok(new UserInfoDTO(
                utilisateur.getNomUtilisateur(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail()
        ));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ChangePasswordRequestDTO requete) {

        String ancien = requete.getAncienMotDePasse();
        String nouveau = requete.getNouveauMotDePasse();

        if (ancien == null || ancien.isBlank() || nouveau == null || nouveau.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Ancien et nouveau mot de passe requis."));
        }

        if (nouveau.length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Le nouveau mot de passe doit contenir au moins 8 caractères."));
        }

        if (ancien.equals(nouveau)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Le nouveau mot de passe doit être différent de l'ancien."));
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByNomUtilisateurAndActifTrue(userDetails.getUsername())
                .orElseThrow();

        if (!passwordEncoder.matches(ancien, utilisateur.getMotDePasse())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Ancien mot de passe incorrect."));
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(nouveau));
        utilisateurRepository.save(utilisateur);

        return ResponseEntity.ok(Map.of("message", "Mot de passe modifié avec succès."));
    }
}

package ma.damanecash.dashboard.dto;

public class LoginResponseDTO {
    private String token;
    private String nomUtilisateur;
    private String nomComplet;

    public LoginResponseDTO(String token, String nomUtilisateur, String nomComplet) {
        this.token = token;
        this.nomUtilisateur = nomUtilisateur;
        this.nomComplet = nomComplet;
    }

    public String getToken() { return token; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public String getNomComplet() { return nomComplet; }
}
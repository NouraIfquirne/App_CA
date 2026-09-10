package ma.damanecash.dashboard.dto;

public class UserInfoDTO {
    private String nomUtilisateur;
    private String nomComplet;
    private String email;

    public UserInfoDTO(String nomUtilisateur, String nomComplet, String email) {
        this.nomUtilisateur = nomUtilisateur;
        this.nomComplet = nomComplet;
        this.email = email;
    }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public String getNomComplet() { return nomComplet; }
    public String getEmail() { return email; }
}

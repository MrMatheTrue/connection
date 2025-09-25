package org.sambold.tg.tgmodeloBeans;

public class Aluno {
    private String ra;
    private String nome;
    private String email;
    private String curso;
    private String turno;
    private String senha; // guarde HASH aqui, não senha crua

    public Aluno(String ra, String nome, String email, String curso, String turno, String senha) {
        this.ra = ra;
        this.nome = nome;
        this.email = email;
        this.curso = curso;
        this.turno = turno;
        this.senha = senha;
    }

    public String getRa()    { return ra; }
    public String getNome()  { return nome; }
    public String getEmail() { return email; }
    public String getCurso() { return curso; }
    public String getTurno() { return turno; }
    public String getSenha() { return senha; }
}

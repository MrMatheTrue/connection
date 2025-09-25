package org.sambold.tg.modeloDAO;

import org.sambold.tg.conexao.Conexao;
import java.sql.*;

public class AuthDAO {

    // Ligue/desligue debug aqui
    private static final boolean DEBUG = true;

    public static class LoginResult {
        public final boolean autenticado;
        public final String mensagem;
        public final String perfil;     // "ALUNO" ou "PROFESSOR"
        public final String email;
        public final String ra;         // só aluno
        public final String nome;       // ambos
        public final String materias;   // só professor

        private LoginResult(boolean ok, String msg, String perfil,
                            String email, String ra, String nome, String materias) {
            this.autenticado = ok;
            this.mensagem = msg;
            this.perfil = perfil;
            this.email = email;
            this.ra = ra;
            this.nome = nome;
            this.materias = materias;
        }

        public static LoginResult okAluno(String email, String ra, String nome) {
            return new LoginResult(true, "OK", "ALUNO", email, ra, nome, null);
        }
        public static LoginResult okProfessor(String email, String nome, String materias) {
            return new LoginResult(true, "OK", "PROFESSOR", email, null, nome, materias);
        }
        public static LoginResult fail(String msg) {
            return new LoginResult(false, msg, null, null, null, null, null);
        }
    }

    public LoginResult autenticar(String emailIn, String senhaPlain) {
        String email = emailIn == null ? "" : emailIn.trim();

        try (Connection conn = Conexao.conectar()) {

            if (DEBUG) {
                try (Statement st = conn.createStatement()) {
                    try (ResultSet rdb = st.executeQuery("SELECT DATABASE()")) {
                        if (rdb.next()) System.out.println("[DEBUG] DATABASE(): " + rdb.getString(1));
                    }
                }
            }

            boolean encontrado = false;
            boolean senhaErrada = false;

            // 1) ALUNO
            String qAluno = "SELECT ra, nome, senha FROM aluno WHERE TRIM(email) = TRIM(?) LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(qAluno)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (DEBUG) System.out.println("[DEBUG] Consultou ALUNO para '" + email + "'. Tem linha? " + rs.isBeforeFirst());
                    if (rs.next()) {
                        encontrado = true;
                        String senhaDb = rs.getString("senha");
                        if (senhaDb != null && senhaDb.equals(senhaPlain)) {
                            return LoginResult.okAluno(email, rs.getString("ra"), rs.getString("nome"));
                        } else {
                            senhaErrada = true;
                        }
                    }
                }
            }

            // 2) PROFESSOR
            String qProf = "SELECT nome, materias, senha FROM professor WHERE TRIM(email) = TRIM(?) LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(qProf)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (DEBUG) System.out.println("[DEBUG] Consultou PROFESSOR para '" + email + "'. Tem linha? " + rs.isBeforeFirst());
                    if (rs.next()) {
                        encontrado = true;
                        String senhaDb = rs.getString("senha");
                        if (senhaDb != null && senhaDb.equals(senhaPlain)) {
                            return LoginResult.okProfessor(email, rs.getString("nome"), rs.getString("materias"));
                        } else {
                            senhaErrada = true;
                        }
                    }
                }
            }

            if (senhaErrada) return LoginResult.fail("Senha inválida.");
            if (!encontrado)  return LoginResult.fail("Usuário não encontrado.");
            return LoginResult.fail("Falha de autenticação.");

        } catch (SQLException e) {
            e.printStackTrace();
            return LoginResult.fail("Erro de banco: " + e.getMessage());
        }
    }
}

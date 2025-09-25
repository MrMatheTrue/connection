package org.sambold.tg;

import java.util.Scanner;
import org.sambold.tg.tgmodeloBeans.Aluno;
import org.sambold.tg.modeloDAO.AlunoDAO;
import org.sambold.tg.modeloDAO.AuthDAO;
import org.sambold.tg.modeloDAO.AuthDAO.LoginResult;

public class Main {

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Menu ===");
            System.out.println("1) Cadastrar aluno");
            System.out.println("2) Fazer login (aluno ou professor)");
            System.out.println("0) Sair");
            System.out.print("Escolha: ");

            String opcao = scan.nextLine().trim();

            switch (opcao) {
                case "1":
                    cadastrarAluno(scan);
                    break;
                case "2":
                    fazerLogin(scan);
                    break;
                case "0":
                    System.out.println("Encerrando.");
                    scan.close();
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void cadastrarAluno(Scanner scan) {
        System.out.println("\n=== Cadastro de Aluno ===");

        System.out.print("RA: ");
        String ra = scan.nextLine().trim();

        System.out.print("Nome: ");
        String nome = scan.nextLine().trim();

        System.out.print("Email: ");
        String email = scan.nextLine().trim();

        System.out.print("Curso (ex.: ADS-2): ");
        String curso = scan.nextLine().trim();

        System.out.print("Turno (ex.: NOITE): ");
        String turno = scan.nextLine().trim();

        System.out.print("Senha: ");
        String senha = scan.nextLine(); // em produção, salve hash

        Aluno aluno = new Aluno(ra, nome, email, curso, turno, senha);

        AlunoDAO dao = new AlunoDAO();
        boolean sucesso = dao.inserirAluno(aluno);

        System.out.println(sucesso ? "Aluno inserido com sucesso na tabela ALUNO."
        : "Erro ao inserir aluno.");
    }

    private static void fazerLogin(Scanner scan) {
        System.out.println("\n=== Login ===");

        System.out.print("Email: ");
        String email = scan.nextLine().trim();

        System.out.print("Senha: ");
        String senha = scan.nextLine();

        AuthDAO auth = new AuthDAO();
        LoginResult res = auth.autenticar(email, senha);

        if (res.autenticado) {
            if ("ALUNO".equals(res.perfil)) {
                System.out.println("Login OK (ALUNO). RA: " + res.ra +
                    (res.nome != null ? (", Nome: " + res.nome) : ""));
            } else if ("PROFESSOR".equals(res.perfil)) {
                System.out.println("Login OK (PROFESSOR). Nome: " + res.nome +
                    (res.materias != null ? (", Matérias: " + res.materias) : ""));
            } else {
                System.out.println("Login OK.");
            }
        } else {
            System.out.println("Falha no login: " + res.mensagem);
        }
    }
}

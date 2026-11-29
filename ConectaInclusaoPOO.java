import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Projeto Integrador - Equipe 8 (Conecta Inclusão & Mochila Inteligente)
 * Backend Java POO com Servidor HTTP integrado para Web e Mobile
 * Integrantes: Arthur Luiz, Ádyla Rafelle, Ayrlla Mikaelle, Gabriel Costa,
 * José Elias, Leandro Miguel e Luan Felipe
 */

class RecursoAcessibilidade {
    private int id;
    private String nome;
    private String categoria;
    private boolean disponivel;

    public RecursoAcessibilidade(int id, String nome, String categoria) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.disponivel = true;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
}

class ServicoApoi {
    private int id;
    private String nome;
    private String local;
    private String horario;

    public ServicoApoi(int id, String nome, String local, String horario) {
        this.id = id;
        this.nome = nome;
        this.local = local;
        this.horario = horario;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getLocal() { return local; }
    public String getHorario() { return horario; }
}

class Solicitacao {
    private int protocolo;
    private String nomeAluno;
    private RecursoAcessibilidade recurso;
    private String status;

    public Solicitacao(int protocolo, String nomeAluno, RecursoAcessibilidade recurso) {
        this.protocolo = protocolo;
        this.nomeAluno = nomeAluno;
        this.recurso = recurso;
        this.status = "Aguardando";
    }

    // Regra de negócio: só empresta se o recurso estiver disponível
    public boolean aprovarEmprestimo() {
        if (recurso != null && recurso.isDisponivel()) {
            recurso.setDisponivel(false);
            this.status = "Emprestado";
            return true;
        }
        return false;
    }

    public boolean registrarDevolucao() {
        if (recurso != null && this.status.equals("Emprestado")) {
            recurso.setDisponivel(true);
            this.status = "Devolvido";
            return true;
        }
        return false;
    }

    public int getProtocolo() { return protocolo; }
    public String getNomeAluno() { return nomeAluno; }
    public RecursoAcessibilidade getRecurso() { return recurso; }
    public String getStatus() { return status; }
}

class MaterialEscolar {
    private String nome;
    private boolean guardado;

    public MaterialEscolar(String nome, boolean guardado) {
        this.nome = nome;
        this.guardado = guardado;
    }

    public String getNome() { return nome; }
    public boolean isGuardado() { return guardado; }
    public void alternarCheck() { this.guardado = !this.guardado; }
    public void setGuardado(boolean guardado) { this.guardado = guardado; }
}

class Aula {
    private long id;
    private String turma;
    private String professor;
    private String disciplina;
    private String data;
    private List<MaterialEscolar> materiais;

    public Aula(long id, String turma, String professor, String disciplina, String data) {
        this.id = id;
        this.turma = turma;
        this.professor = professor;
        this.disciplina = disciplina;
        this.data = data;
        this.materiais = new ArrayList<>();
    }

    public void adicionarMaterial(String nome, boolean guardado) {
        this.materiais.add(new MaterialEscolar(nome, guardado));
    }

    public long getId() { return id; }
    public String getTurma() { return turma; }
    public String getProfessor() { return professor; }
    public String getDisciplina() { return disciplina; }
    public String getData() { return data; }
    public List<MaterialEscolar> getMateriais() { return materiais; }
}

public class ConectaInclusaoPOO {

    static List<Aula> aulas = new ArrayList<>();
    static List<RecursoAcessibilidade> recursos = new ArrayList<>();
    static List<ServicoApoi> servicos = new ArrayList<>();
    static List<Solicitacao> solicitacoes = new ArrayList<>();
    static int contadorProtocolo = 100;

    public static void main(String[] args) {
        try {
            carregarDadosIniciais();

            int porta = 8080;
            HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", porta), 0);

            // Rotas das páginas HTML (Web e Mobile)
            server.createContext("/", ex -> servirArquivoHTML(ex, "PainelProfessorWeb.html"));
            server.createContext("/web", ex -> servirArquivoHTML(ex, "PainelProfessorWeb.html"));
            server.createContext("/mobile", ex -> servirArquivoHTML(ex, "AppAlunoMobile.html"));

            // Rotas da API REST conectando Java <-> Web/Mobile
            server.createContext("/api/dados", ConectaInclusaoPOO::handleGetDados);
            server.createContext("/api/reset", ConectaInclusaoPOO::handleReset);
            server.createContext("/api/aulas/criar", ConectaInclusaoPOO::handleCriarAula);
            server.createContext("/api/aulas/excluir", ConectaInclusaoPOO::handleExcluirAula);
            server.createContext("/api/aulas/check", ConectaInclusaoPOO::handleToggleCheck);
            server.createContext("/api/aulas/limpar", ConectaInclusaoPOO::handleLimparChecks);
            server.createContext("/api/recursos/criar", ConectaInclusaoPOO::handleCriarRecurso);
            server.createContext("/api/pedidos/criar", ConectaInclusaoPOO::handleCriarPedido);
            server.createContext("/api/pedidos/aprovar", ConectaInclusaoPOO::handleAprovarPedido);
            server.createContext("/api/pedidos/devolver", ConectaInclusaoPOO::handleDevolverPedido);

            server.setExecutor(null);
            server.start();

            System.out.println("==========================================================");
            System.out.println("  SERVIDOR JAVA POO CONECTADO E RODANDO COM SUCESSO!      ");
            System.out.println("==========================================================");
            System.out.println("-> Portal Web (Professor): http://localhost:8080/web");
            System.out.println("-> App Mobile (Estudante): http://localhost:8080/mobile");
            System.out.println("-> Dica Wi-Fi: Use o IPv4 do PC para abrir no celular!");
            System.out.println("==========================================================");
            System.out.println("Aguardando interações da Web e do Mobile...\n");
        } catch (IOException e) {
            System.err.println("Erro ao iniciar o servidor HTTP na porta 8080: " + e.getMessage());
        }
    }

    // Regra de negócio de compatibilidade Curso x Disciplina
    static boolean materiaCompativelComTurma(String materia, String turma) {
        if (materia == null || turma == null) return false;
        String m = materia.trim().toLowerCase();
        String t = turma.trim().toUpperCase();

        if (m.contains("program")) return t.contains("TDS");
        if (m.contains("logíst") || m.contains("logist")) return t.contains("LOG");
        if (m.contains("administra")) return t.contains("ADM");
        return true; // Base comum (Matemática, Português, Geografia, História) vale para todas as turmas
    }

    static synchronized void carregarDadosIniciais() {
        aulas.clear();
        recursos.clear();
        servicos.clear();
        solicitacoes.clear();
        contadorProtocolo = 100;

        Aula a1 = new Aula(1, "1 A - TDS", "Prof. Evandro", "Matemática", "2026-11-30");
        a1.adicionarMaterial("Livro de Matemática", true);
        a1.adicionarMaterial("Calculadora", false);
        a1.adicionarMaterial("Régua 30cm", false);
        aulas.add(a1);

        Aula a2 = new Aula(2, "2 A - LOG", "Prof. Marcos", "Logística", "2026-11-30");
        a2.adicionarMaterial("Planilha de Estoque Impressa", false);
        a2.adicionarMaterial("Caderno de Anotações", false);
        aulas.add(a2);

        Aula a3 = new Aula(3, "1 A - TDS", "Prof. Reginald", "Programação", "2026-11-30");
        a3.adicionarMaterial("Notebook ou Caderno de Algoritmos", false);
        a3.adicionarMaterial("Lista de Exercícios Java", false);
        aulas.add(a3);

        Aula a4 = new Aula(4, "1 A - ADM", "Prof. Fabrício", "Administração", "2026-11-30");
        a4.adicionarMaterial("Estudo de Caso Empresarial", false);
        a4.adicionarMaterial("Calculadora Financeira", false);
        aulas.add(a4);

        recursos.add(new RecursoAcessibilidade(1, "Calculadora Sonora", "Deficiência Visual"));
        recursos.add(new RecursoAcessibilidade(2, "Apostila Fonte Ampliada", "Baixa Visão"));
        recursos.add(new RecursoAcessibilidade(3, "Fone Abafador de Ruído", "TEA / Sensibilidade"));

        servicos.add(new ServicoApoi(1, "Sala de Atendimento (AEE)", "Sala 04 - Bloco B", "08h às 17h"));
        servicos.add(new ServicoApoi(2, "Monitoria Escolar", "Biblioteca", "14h às 16h"));
    }

    static void handleGetDados(HttpExchange ex) throws IOException {
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static void handleReset(HttpExchange ex) throws IOException {
        carregarDadosIniciais();
        System.out.println("[JAVA POO] Banco em memória restaurado para o padrão.");
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleCriarAula(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        String turma = p.getOrDefault("turma", "1 A - TDS");
        String prof = p.getOrDefault("professor", "Prof. Evandro");
        String mat = p.getOrDefault("materia", "Matemática");
        String data = p.getOrDefault("data", "2026-11-30");
        String itensRaw = p.getOrDefault("itens", "");

        if (!materiaCompativelComTurma(mat, turma)) {
            enviarJSON(ex, 400, "{\"erro\":\"A disciplina " + esc(mat) + " não pertence ao curso da turma " + esc(turma) + "!\"}");
            return;
        }

        Aula nova = new Aula(System.currentTimeMillis(), turma, prof, mat, data);
        for (String item : itensRaw.split(",")) {
            if (!item.trim().isEmpty()) {
                nova.adicionarMaterial(item.trim(), false);
            }
        }
        aulas.add(nova);
        System.out.println("[JAVA POO] Nova Aula cadastrada por " + prof + " (" + mat + " - " + turma + ")");
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleExcluirAula(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        long id = Long.parseLong(p.getOrDefault("id", "0"));
        aulas.removeIf(a -> a.getId() == id);
        System.out.println("[JAVA POO] Aula #" + id + " removida.");
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleToggleCheck(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        long aulaId = Long.parseLong(p.getOrDefault("aulaId", "0"));
        int itemIdx = Integer.parseInt(p.getOrDefault("itemIdx", "-1"));

        for (Aula a : aulas) {
            if (a.getId() == aulaId && itemIdx >= 0 && itemIdx < a.getMateriais().size()) {
                MaterialEscolar m = a.getMateriais().get(itemIdx);
                m.alternarCheck();
                System.out.println("[JAVA POO] Checklist atualizado: " + m.getNome() + " -> " + (m.isGuardado() ? "GUARDADO" : "PENDENTE"));
                break;
            }
        }
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleLimparChecks(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        String turma = p.getOrDefault("turma", "");
        for (Aula a : aulas) {
            if (a.getTurma().equals(turma)) {
                for (MaterialEscolar m : a.getMateriais()) {
                    m.setGuardado(false);
                }
            }
        }
        System.out.println("[JAVA POO] Checklist limpo para a turma " + turma);
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleCriarRecurso(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        String nome = p.getOrDefault("nome", "");
        String tipo = p.getOrDefault("tipo", "");
        if (!nome.isEmpty()) {
            recursos.add(new RecursoAcessibilidade(recursos.size() + 1, nome, tipo));
            System.out.println("[JAVA POO] Novo RecursoAcessibilidade cadastrado: " + nome);
        }
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleCriarPedido(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        String aluno = p.getOrDefault("aluno", "Estudante");
        int recId = Integer.parseInt(p.getOrDefault("recursoId", "0"));

        RecursoAcessibilidade escolhido = null;
        for (RecursoAcessibilidade r : recursos) {
            if (r.getId() == recId) {
                escolhido = r;
                break;
            }
        }

        if (escolhido == null || !escolhido.isDisponivel()) {
            enviarJSON(ex, 400, "{\"erro\":\"Recurso indisponível\"}");
            return;
        }

        contadorProtocolo++;
        Solicitacao sol = new Solicitacao(contadorProtocolo, aluno, escolhido);
        solicitacoes.add(sol);
        System.out.println("[JAVA POO] Nova Solicitacao #" + contadorProtocolo + " de " + aluno + " para " + escolhido.getNome());
        enviarJSON(ex, 200, gerarJSONEstado());
    }

    static synchronized void handleAprovarPedido(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        int id = Integer.parseInt(p.getOrDefault("id", "0"));
        for (Solicitacao s : solicitacoes) {
            if (s.getProtocolo() == id) {
                if (s.aprovarEmprestimo()) {
                    System.out.println("[JAVA POO] Solicitacao #" + id + " APROVADA (Recurso agora EM USO).");
                    enviarJSON(ex, 200, gerarJSONEstado());
                } else {
                    enviarJSON(ex, 400, "{\"erro\":\"Equipamento já está emprestado\"}");
                }
                return;
            }
        }
        enviarJSON(ex, 404, "{\"erro\":\"Pedido não encontrado\"}");
    }

    static synchronized void handleDevolverPedido(HttpExchange ex) throws IOException {
        Map<String, String> p = lerParametros(ex);
        int id = Integer.parseInt(p.getOrDefault("id", "0"));
        for (Solicitacao s : solicitacoes) {
            if (s.getProtocolo() == id) {
                if (s.registrarDevolucao()) {
                    System.out.println("[JAVA POO] Solicitacao #" + id + " DEVOLVIDA (Recurso DISPONÍVEL novamente).");
                    enviarJSON(ex, 200, gerarJSONEstado());
                } else {
                    enviarJSON(ex, 400, "{\"erro\":\"Este pedido não está emprestado no momento\"}");
                }
                return;
            }
        }
        enviarJSON(ex, 404, "{\"erro\":\"Pedido não encontrado\"}");
    }

    static void servirArquivoHTML(HttpExchange ex, String nomeArquivo) throws IOException {
        if (!Files.exists(Paths.get(nomeArquivo))) {
            String erro = "Arquivo " + nomeArquivo + " não encontrado na pasta raiz do projeto Java.";
            byte[] bytes = erro.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            ex.sendResponseHeaders(404, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
            return;
        }
        byte[] bytes = Files.readAllBytes(Paths.get(nomeArquivo));
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    static void enviarJSON(HttpExchange ex, int status, String json) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    static Map<String, String> lerParametros(HttpExchange ex) throws IOException {
        Map<String, String> map = new HashMap<>();
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (body.isEmpty()) return map;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                String v = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }

    static synchronized String gerarJSONEstado() {
        StringBuilder sb = new StringBuilder("{");

        sb.append("\"aulas\":[");
        for (int i = 0; i < aulas.size(); i++) {
            Aula a = aulas.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"id\":").append(a.getId()).append(",")
              .append("\"turma\":\"").append(esc(a.getTurma())).append("\",")
              .append("\"professor\":\"").append(esc(a.getProfessor())).append("\",")
              .append("\"materia\":\"").append(esc(a.getDisciplina())).append("\",")
              .append("\"data\":\"").append(esc(a.getData())).append("\",")
              .append("\"itens\":[");
            for (int j = 0; j < a.getMateriais().size(); j++) {
                MaterialEscolar m = a.getMateriais().get(j);
                if (j > 0) sb.append(",");
                sb.append("{\"nome\":\"").append(esc(m.getNome())).append("\",\"ok\":").append(m.isGuardado()).append("}");
            }
            sb.append("]}");
        }
        sb.append("],");

        sb.append("\"recursos\":[");
        for (int i = 0; i < recursos.size(); i++) {
            RecursoAcessibilidade r = recursos.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"id\":").append(r.getId()).append(",")
              .append("\"nome\":\"").append(esc(r.getNome())).append("\",")
              .append("\"tipo\":\"").append(esc(r.getCategoria())).append("\",")
              .append("\"livre\":").append(r.isDisponivel())
              .append("}");
        }
        sb.append("],");

        sb.append("\"servicos\":[");
        for (int i = 0; i < servicos.size(); i++) {
            ServicoApoi s = servicos.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"nome\":\"").append(esc(s.getNome())).append("\",")
              .append("\"local\":\"").append(esc(s.getLocal())).append("\",")
              .append("\"horario\":\"").append(esc(s.getHorario())).append("\"")
              .append("}");
        }
        sb.append("],");

        sb.append("\"pedidos\":[");
        for (int i = 0; i < solicitacoes.size(); i++) {
            Solicitacao p = solicitacoes.get(i);
            if (i > 0) sb.append(",");
            sb.append("{")
              .append("\"id\":").append(p.getProtocolo()).append(",")
              .append("\"aluno\":\"").append(esc(p.getNomeAluno())).append("\",")
              .append("\"recursoId\":").append(p.getRecurso().getId()).append(",")
              .append("\"recursoNome\":\"").append(esc(p.getRecurso().getNome())).append("\",")
              .append("\"status\":\"").append(esc(p.getStatus())).append("\"")
              .append("}");
        }
        sb.append("]}");

        return sb.toString();
    }
}
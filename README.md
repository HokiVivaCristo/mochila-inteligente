# Conecta Inclusão & Mochila Inteligente (Equipe 8)

Projeto Integrador de Engenharia de Software que integra um **Servidor Backend em Java POO** com duas interfaces executáveis em tempo real: o **Portal Web do Professor** e o **Aplicativo Mobile do Estudante**.

## Integrantes da Equipe 8

* **José Elias & Gabriel Costa:** Modelagem e desenvolvimento do núcleo em Java e Orientação a Objetos (Sprint 2 e Sprint 3).
* **Ádyla Rafelle & Ayrlla Mikaelle:** Engenharia de Software, levantamento de requisitos, histórias de usuário, testes (QA) e documentação das sprints.
* **Luan Felipe & Leandro Miguel:** Desenvolvimento da interface Web (Portal Docente/Gestão) e lógica de sincronização de dados.
* **Arthur Luiz:** Prototipagem UX/UI e desenvolvimento da interface Mobile (Aplicativo do Estudante).

## Como Executar o Projeto Completo (Java + Web + Mobile)

1. Coloque os 3 arquivos principais na **mesma pasta**:
   * `ConectaInclusaoPOO.java`
   * `PainelProfessorWeb.html`
   * `AppAlunoMobile.html`

2. Compile e execute o servidor Java (pelo VS Code, NetBeans, Eclipse ou terminal):
   ```bash
   javac ConectaInclusaoPOO.java
   java ConectaInclusaoPOO
   ```

3. Com o Java rodando, abra no navegador (Google Chrome ou Microsoft Edge):
   * **Portal Web (Professor):** `http://localhost:8080/web`
   * **App Mobile (Estudante):** `http://localhost:8080/mobile`

Tudo o que for cadastrado ou alterado na **Web** ou no **Mobile** será processado e sincronizado diretamente nas classes Orientadas a Objetos do **Java** (`RecursoAcessibilidade`, `ServicoApoi`, `Solicitacao`, `Aula` e `MaterialEscolar`).
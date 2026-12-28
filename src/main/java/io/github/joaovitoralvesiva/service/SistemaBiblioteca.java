package io.github.joaovitoralvesiva.service;

import java.util.*;
import java.util.stream.Collectors;
import io.github.joaovitoralvesiva.dto.ResumoEmprestimoDTO;

import io.github.joaovitoralvesiva.model.Emprestimo;
import io.github.joaovitoralvesiva.model.Livro;
import io.github.joaovitoralvesiva.model.Usuario;
import io.github.joaovitoralvesiva.exception.BuscaException;
import io.github.joaovitoralvesiva.exception.LimiteEmprestimosException;
import io.github.joaovitoralvesiva.exception.ValidacaoException;

public class SistemaBiblioteca {
	private static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;
	private Map<Integer, Livro> livros = new LinkedHashMap<>();
	private Map<Integer, Usuario> usuarios = new LinkedHashMap<>();
	private ArrayList<Emprestimo> emprestimos = new ArrayList<>();

	private static SistemaBiblioteca instancia;

	private SistemaBiblioteca() throws ValidacaoException {
		inicializarUsuarios();
		inicializarLivros();
		inicializarEmprestimos();
	}

	public static SistemaBiblioteca getInstance() throws ValidacaoException {
		if (instancia == null) {
			instancia = new SistemaBiblioteca();
		}
		return instancia;
	}

	private int contarEmprestimoAtivos(int idUsuario){
		int total = 0;
		for (Emprestimo emprestimo : emprestimos) {
			if (emprestimo.getUsuario().getId() == idUsuario && emprestimo.estaAtivo()) {
				total++;
			}
		}
		return total;
	}

	// ============================================================
	// USUÁRIO - CRUDL
	// ============================================================

	public void cadastrarUsuario(String nome, String email) throws ValidacaoException {
		Usuario novoUsuario = Usuario.getInstance(nome, email);
		usuarios.put(novoUsuario.getId(), novoUsuario);
	}

	public ArrayList<Usuario> listarUsuarios() {
		return new ArrayList<>(usuarios.values());
	}

	public Usuario buscaUsuario(String nome) throws BuscaException, ValidacaoException {
		if (nome != null && nome.trim().length() >= 3) {
			for (Usuario usuario : usuarios.values()) {
				if (usuario.getNome().trim().equalsIgnoreCase(nome.trim())) {
					return usuario;
				}
			}
			throw new BuscaException("Usuário não encontrado");
		} else
			throw new ValidacaoException("Nome inválido");
	}


	public void alterarNomeUsuario(int id, String novoNome) throws ValidacaoException {

		buscarUsuarioPorId(id).orElseThrow(() -> new ValidacaoException("Não existe nenhum usuário com esse Id"));

		if (novoNome == null || novoNome.trim().length() < 3) {
			throw new ValidacaoException("Nome do usuário deve ter ao menos 3 caracteres");
		}
		if (verificarNomeDuplicado(novoNome, id)) {
			throw new ValidacaoException("Já existe um usuário com esse nome");
		}
		if (verificarNomeDuplicado(id, novoNome)) {
			throw new ValidacaoException("Nome do usuário deve ser diferente do atual");
		}
		usuarios.get(id).setNome(novoNome.trim());
	}

	public void alterarEmailUsuario(int id, String novoEmail) throws ValidacaoException {
		buscarUsuarioPorId(id).orElseThrow(() -> new ValidacaoException("Não existe nenhum usuário com esse Id"));
		if (!Usuario.verificarEmail(novoEmail)) {
			throw new ValidacaoException("Email inválido: " + novoEmail);
		}
		if (verificarEmailDuplicado(novoEmail, id)) {
			throw new ValidacaoException("Já existe um usuário com esse email");
		}
		if (verificarEmailDuplicado(id, novoEmail)) {
			throw new ValidacaoException("Email tem que ser diferente do atual");
		}
		usuarios.get(id).setEmail(novoEmail.trim());
	}

	public void excluirUsuario(int id) throws ValidacaoException {
		if (id <= 0) {
			throw new ValidacaoException("Id inválido");
		}

		buscarUsuarioPorId(id).orElseThrow(() -> new ValidacaoException("Não existe nenhum usuário com esse Id"));

		if (verificarExistenciaEmprestimoUsuario(id)) {
			throw new ValidacaoException("Usuário possui empréstimo ativo");
		}
		usuarios.remove(id);
	}

	public boolean verificarNomeDuplicado(String novoNome, int idIgnorado) {
		for (Usuario usuario : usuarios.values()) {
			if (usuario.getId() != idIgnorado && usuario.getNome().equalsIgnoreCase(novoNome.trim())) {
				return true;
			}
		}
		return false;
	}

	public boolean verificarNomeDuplicado(int id, String novoNome) {
		return usuarios.get(id).getNome().equalsIgnoreCase(novoNome.trim());
	}


	private boolean verificarEmailDuplicado(String email, int idIgnorado) {
		if (email == null) {
			return false;
		}
		for (Usuario usuario : usuarios.values()) {
			if (usuario.getId() != idIgnorado && usuario.getEmail().equalsIgnoreCase(email.trim())) {
				return true;
			}
		}
		return false;
	}

	public boolean verificarEmailDuplicado(int id, String novoEmail) {
		if (novoEmail == null) {
			return false;
		}
		return usuarios.get(id).getEmail().equalsIgnoreCase(novoEmail.trim());
	}
	
	private boolean verificarExistenciaEmprestimoUsuario(int id){
		for(Emprestimo emprestimo : emprestimos) {
			if(emprestimo.getUsuario().getId() == id && emprestimo.estaAtivo()) {
				return true;
			}
		}
		return false;
	}

	public Optional<Usuario> buscarUsuarioPorId(int id){
		return Optional.ofNullable(usuarios.get(id));
	}

	// ============================================================
	// LIVRO- CRUDL
	// ============================================================

	public void cadastrarLivro(String titulo, String autor, int ano) throws ValidacaoException {
		Livro novoLivro = Livro.getInstance(titulo, autor, ano);
		livros.put(novoLivro.getId(), novoLivro);
	}

	public ArrayList<Livro> listarLivros() {
		return new ArrayList<>(livros.values());
	}

	public List<Livro> buscarLivro(String termo) throws ValidacaoException, BuscaException {

        List<Livro> encontrados = null;
        if (termo == null || termo.trim().length() < 3) {
			throw new ValidacaoException("Título inválido");
		}
            encontrados = livros.values().stream()
                    .filter(l -> l.getTitulo().toLowerCase(Locale.ROOT).contains(termo.toLowerCase(Locale.ROOT).trim()))
                    .toList();
        if (encontrados.isEmpty()) {
			throw new BuscaException("Livro não encontrado");
		}

		return encontrados;
    }


	public void alterarTituloLivro(int id, String novoTitulo) throws ValidacaoException,BuscaException {

		buscarPorIdLivro(id).orElseThrow(() -> new BuscaException("Não existe nenhum livro com esse ID"));

		if (novoTitulo == null || novoTitulo.trim().length() < 3) {
			throw new ValidacaoException("Título deve ter ao menos 3 caracteres");
		}
		if (verificarTituloDuplicado(id, novoTitulo)) {
			throw new ValidacaoException("Novo título do livro tem que ser diferente do atual");
		}
		livros.get(id).setTitulo(novoTitulo.trim());
	}

	public void alterarAutorLivro(int id, String novoAutor) throws ValidacaoException,BuscaException {

		buscarPorIdLivro(id).orElseThrow(() -> new BuscaException("Não existe nenhum livro com esse ID"));

		if (novoAutor == null || novoAutor.trim().length() < 3) {
			throw new ValidacaoException("Nome do novo autor deve ter ao menos 3 caracteres");
		}
		if (verificarAutorDuplicado(id, novoAutor)) {
			throw new ValidacaoException("Nome do novo autor do livro tem que ser diferente do atual");
		}
		livros.get(id).setAutor(novoAutor.trim());
	}

	public void alterarAnoLivro(int id, int novoAno) throws ValidacaoException,BuscaException {

		buscarPorIdLivro(id).orElseThrow(() -> new BuscaException("Não existe nenhum livro com esse ID"));

		if (novoAno <= 0) {
			throw new ValidacaoException("Ano tem que ser maior que 0");
		}
		if (verificarAnoDuplicado(id, novoAno)) {
			throw new ValidacaoException("Ano tem que ser diferente do atual");
		}
		livros.get(id).setAno(novoAno);
	}

	public void excluirlivro(int id) throws ValidacaoException,BuscaException {
		if (id <= 0) {
			throw new ValidacaoException("Id inválido");
		}

		buscarPorIdLivro(id).orElseThrow(() -> new BuscaException("Não existe nenhum livro com esse ID"));

		if (verificarExistenciaEmprestimoLivro(id)) {
			throw new ValidacaoException("Livro possui empréstimo ativo");
		}
		livros.remove(id);
	}

	public boolean verificarAnoDuplicado(int id, int novoAno) {
		return livros.get(id).getAno() == novoAno;
	}

	public boolean verificarAutorDuplicado(int id, String novoAutor) {
		return livros.get(id).getAutor().equalsIgnoreCase(novoAutor.trim());
	}

	public boolean verificarTituloDuplicado(int id, String novoTitulo) {
		return livros.get(id).getTitulo().equalsIgnoreCase(novoTitulo.trim());
	}

	
	private boolean verificarExistenciaEmprestimoLivro(int id){
		for(Emprestimo emprestimo : emprestimos) {
			if(emprestimo.getLivro().getId() == id && emprestimo.estaAtivo()) {
				return true;
			}
		}
		return false;
	}

	public Optional<Livro> buscarPorIdLivro(int id) {
		return Optional.ofNullable(livros.get(id));
	}

	// ============================================================
	// EMPRÉSTIMOS
	// ============================================================

	public void fazerEmprestimo(int idLivro, int idUsuario, int diasEmprestimo)
			throws ValidacaoException, BuscaException, LimiteEmprestimosException {

		buscarPorIdLivro(idLivro).orElseThrow(() -> new BuscaException("Não existe nenhum livro com esse ID"));

		buscarUsuarioPorId(idUsuario).orElseThrow(() -> new ValidacaoException("Não existe nenhum usuário com esse Id"));

		if (!livros.get(idLivro).isDisponivel()) {
			throw new ValidacaoException("Livro indisponível");
		}
		if (contarEmprestimoAtivos(idUsuario) >= LIMITE_EMPRESTIMOS_ATIVOS) {
			throw new LimiteEmprestimosException(
					"Usuário atingiu o limite de " + LIMITE_EMPRESTIMOS_ATIVOS + " empréstimos ativos");
		}

		Usuario usuario = usuarios.get(idUsuario);
		Livro livro = livros.get(idLivro);

		Emprestimo emprestimo = Emprestimo.getInstance(usuario, livro, diasEmprestimo);
		livro.emprestar();
		emprestimos.add(emprestimo);
	}

	public ArrayList<Emprestimo> listarEmprestimo() {
		return new ArrayList<>(emprestimos);
	}



	public double devolverLivro(int idEmprestimo) throws  ValidacaoException{
		if(idEmprestimo <= 0){
			throw new ValidacaoException("Id inválido");
		}
		for(Emprestimo emprestimo : emprestimos){
			if(emprestimo.getId() == idEmprestimo){
				emprestimo.devolver();
				return emprestimo.getMulta();
			}
		}
		throw new ValidacaoException("Não existe nenhum empréstimo com esse ID");
	}


	public  ArrayList<Emprestimo> listarEmprestimoUsuario(int idUsuario) throws ValidacaoException{
		if (usuarios.isEmpty()) {
			throw new ValidacaoException("Não existe nenhum usuário cadastrado");
		}

		buscarUsuarioPorId(idUsuario).orElseThrow(() -> new ValidacaoException("Não existe nenhum usuário com esse Id"));

		 ArrayList<Emprestimo> emprestimosUsuario = new ArrayList<>();
		 for(Emprestimo emprestimo : emprestimos) {
			 if(emprestimo.getUsuario().getId() == idUsuario) {
				 emprestimosUsuario.add(emprestimo);
			 }
		 }
		 if (emprestimosUsuario.isEmpty()) {
			    throw new ValidacaoException(
			        "Esse usuário não possui nenhum empréstimo"
			    );
			}
		 return emprestimosUsuario;
	}

	// ============================================================
	// Relatorio Emprestimos
	// ============================================================

	public List<Livro> livrosDisponiveis(){
		return livros.values().stream()
				.filter(Livro::isDisponivel)
				.toList();
	}

	public Map<String,List<Livro>> livroPorAutor(){
		return livros.values().stream()
				.collect(Collectors.groupingBy(Livro::getAutor));
	}

	public List<Usuario> usuariosEmprestimosAtivos(){
		return emprestimos.stream()
				.filter(Emprestimo::estaAtivo)
				.map(Emprestimo::getUsuario)
				.distinct()
				.toList();
	}

	public List<Livro> livrosMaisEmprestados(){
		Map<Livro,Long> contagemPorLivro = emprestimos.stream()
				.collect(Collectors.groupingBy(Emprestimo::getLivro, Collectors.counting()));

		return contagemPorLivro.entrySet().stream()
				.sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
				.limit(3)
				.map(Map.Entry::getKey)
				.toList();
	}

	public List<ResumoEmprestimoDTO> relatorioEmprestimosAbertos(){
		return emprestimos.stream()
				.filter(Emprestimo::estaAtivo)
				.map(e ->new ResumoEmprestimoDTO(e.getUsuario().getNome(),e.getLivro().getTitulo(),e.getDataPrevista()))
				.toList();
	}

	public List<ResumoEmprestimoDTO> relatorioEmprestimosEncerrados(){
		return emprestimos.stream()
				.filter(e -> !e.estaAtivo())
				.map(e ->new ResumoEmprestimoDTO(e.getUsuario().getNome(),e.getLivro().getTitulo(),e.getDataPrevista()))
				.toList();
	}

	// ============================================================
	// INICIALIZAÇÃO
	// ============================================================

	private void inicializarUsuarios() throws ValidacaoException {
		cadastrarUsuario("João", "joao@gmail.com");
		cadastrarUsuario("Maria", "maria@gmail.com");
		cadastrarUsuario("Carlos", "carlos@gmail.com");
		cadastrarUsuario("Ana", "ana@gmail.com");
	}

	private void inicializarLivros() throws ValidacaoException {
		cadastrarLivro("Dom Casmurro", "Machado de Assis", 1899);
		cadastrarLivro("O Cortiço", "Aluísio Azevedo", 1890);
		cadastrarLivro("Memórias Póstumas de Brás Cubas", "Machado de Assis", 1881);
		cadastrarLivro("Vidas Secas", "Graciliano Ramos", 1938);
		cadastrarLivro("O Hobbit", "J. R. R. Tolkien", 1937);
		cadastrarLivro("1984", "George Orwell", 1949);
		cadastrarLivro("Harry Potter e a Pedra Filosofal", "J. K. Rowling", 1997);
		cadastrarLivro("O Senhor dos Anéis", "J. R. R. Tolkien", 1954);
	}

	private void inicializarEmprestimos() throws ValidacaoException {
		List<Usuario> u = listarUsuarios();
		List<Livro> l = listarLivros();

		registrarEmprestimoInicial(u.get(0), l.get(0), 7);
		registrarEmprestimoInicial(u.get(0), l.get(1), 14);
		registrarEmprestimoInicial(u.get(2), l.get(2), 10);
		registrarEmprestimoInicial(u.get(3), l.get(3), 7);
	}

	private void registrarEmprestimoInicial(Usuario usuario, Livro livro, int dias) throws ValidacaoException {
		Emprestimo emprestimo = Emprestimo.getInstance(usuario, livro, dias);
		livro.emprestar();
		emprestimos.add(emprestimo);
	}

}

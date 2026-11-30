package br.edu.cs.poo.ac.seguro.mediators;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;

public class SinistroMediator {

	// Singleton: única instância, criada uma vez e obtida por getInstancia()
	private static SinistroMediator instancia = new SinistroMediator();

	private VeiculoDAO daoVeiculo = new VeiculoDAO();
	private ApoliceDAO daoApolice = new ApoliceDAO();
	private SinistroDAO daoSinistro = new SinistroDAO();

	private SinistroMediator() {
	}

	public static SinistroMediator getInstancia() {
		return instancia;
	}

	/* - esta classe deve ser um Singleton.
	 * - o método recebe como um dos parâmetros o tipo DadosSinistro, que deve ser criado no
	 *   pacote br.edu.cs.poo.ac.seguro.mediators, e ter os seguintes atributos, com set e
	 *   get e construtor que inicializa os atributos, todos públicos:
	 *    	private String placa;
	 * 		private LocalDateTime dataHoraSinistro;
	 * 		private String usuarioRegistro;
	 * 		private double valorSinistro;
	 * 		private int codigoTipoSinistro;
	 * - as mensagens de erros de validação devem ser acumuladas em uma lista, que é atributo da classe
	 *   ExcecaoValidacaoDados. Este atributo deve se chamar mensagens, ter um get público, e
	 *   ser inicializado no construtor da classe. Esta classe deve ser criada no pacote
	 *   br.edu.cs.poo.ac.seguro.excecoes.
	 *   - a exceção será lançada se o sinistro não for gerado e incluído no DAO.
	 * - dados não pode ser null
	 * - data/hora do sinistro não pode ser null
	 * - data/hora do sinistro deve ser menor que a data/hora atual
	 * - placa do veículo não pode ser null nem branco
	 * - placa, se informada, deve ser de um veículo cadastrado
	 * - usuário do registro não pode ser null nem branco
	 * - valor do sinistro deve ser maior que zero
	 * - o código do tipo de sinistro deve ser um correspondente aos tipos de sinistro
	 *   especificados no enum TipoSinistro
	 * - um sinistro só deve ser registrado se houver apólice vigente em relação à data e hora do sinistro
	 *   (a apólice tem vigência de 1 ano, a contar da sua data de início de vigência), que cubra o veículo em questão
	 * - para saber isso, deve-se buscar todas as apólices, e procurar a que esteja vigente e que
	 *   tenha veículo associado cuja placa é igual à placa informada nos dados do sinistro.
	 * - uma vez encontrada a apólice, deve-se validar o valor do sinistro, que não pode ser maior
	 *   do que o valor máximo segurado constante na apólice encontrada.
	 * - após estas validações, deve-se formar o número do sinistro, que é:
	 *   "S" + numeroDaApoliceDeCobertura + sequencial
	 * - o sequencial deve formar o número do sinistro sempre com 3 dígitos, completando-se com zeros à
	 *   esquerda números que são menores do que 100.
	 * - o sequencial deve ser inferido da seguinte forma:
	 * - se não existir gravado sinistro com mesmo número de apólice do sinsitro a ser incluído, sequencial = 1
	 * - se existir gravado sinistro com mesmo número de apólice do sinsitro a ser incluído, sequencial =
	 *   maior sequencial entre os sinistros encontrados mais um.
	 * - uma forma de encontrar o maior sequencial dentre os sinistros é ordená-los por sequencial. para isso,
	 *   deve-se usar o esquema de ordenação do JAVA (Collections.sort) e um Comparator específico,
	 *   que deve ficar no pacote dos mediators, e se chamar ComparadorSinistroSequencial.
	 * - por fim, deve-se instanciar o sinistro com os dados recebidos, e o veículo lido, setar nele o número da
	 *   apólice e o sequencial.
	 */
	public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual) throws ExcecaoValidacaoDados {
		ExcecaoValidacaoDados excecao = new ExcecaoValidacaoDados();
		List<String> msgs = excecao.getMensagens();

		if (dados == null) {
			msgs.add("Dados do sinistro devem ser informados");
			throw excecao;
		}

		// 1) Validações básicas (acumuladas na lista)
		LocalDateTime dataHoraSinistro = dados.getDataHoraSinistro();
		if (dataHoraSinistro == null) {
			msgs.add("Data/hora do sinistro deve ser informada");
		} else if (!dataHoraSinistro.isBefore(dataHoraAtual)) {
			msgs.add("Data/hora do sinistro deve ser menor que a data/hora atual");
		}

		Veiculo veiculo = null;
		if (StringUtils.ehNuloOuBranco(dados.getPlaca())) {
			msgs.add("Placa do Veículo deve ser informada");
		} else {
			veiculo = (Veiculo) daoVeiculo.buscar(dados.getPlaca());
			if (veiculo == null) {
				msgs.add("Veículo não cadastrado");
			}
		}

		if (StringUtils.ehNuloOuBranco(dados.getUsuarioRegistro())) {
			msgs.add("Usuário do registro de sinistro deve ser informado");
		}

		if (dados.getValorSinistro() <= 0) {
			msgs.add("Valor do sinistro deve ser maior que zero");
		}

		TipoSinistro tipo = TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro());
		if (tipo == null) {
			msgs.add("Código do tipo de sinistro inválido");
		}

		if (!msgs.isEmpty()) {
			throw excecao;
		}

		// 2) Procura apólice vigente que cubra o veículo
		Apolice apolice = buscarApoliceVigente(dados.getPlaca(), dataHoraSinistro);
		if (apolice == null) {
			msgs.add("Não existe apólice vigente para o veículo");
			throw excecao;
		}

		// 3) Valor do sinistro não pode ultrapassar o valor máximo segurado
		BigDecimal valorSinistro = new BigDecimal(dados.getValorSinistro());
		if (apolice.getValorMaximoSegurado() != null
				&& valorSinistro.compareTo(apolice.getValorMaximoSegurado()) > 0) {
			msgs.add("Valor do sinistro não pode ultrapassar o valor máximo segurado constante na apólice");
			throw excecao;
		}

		// 4) Sequencial e número do sinistro
		int sequencial = obterProximoSequencial(apolice.getNumero());
		String numeroSinistro = "S" + apolice.getNumero() + String.format("%03d", sequencial);

		// 5) Instancia, completa e grava o sinistro
		Sinistro sinistro = new Sinistro(numeroSinistro, veiculo, dataHoraSinistro, dataHoraAtual,
				dados.getUsuarioRegistro(), valorSinistro, tipo);
		sinistro.setNumeroApolice(apolice.getNumero());
		sinistro.setSequencial(sequencial);

		if (!daoSinistro.incluir(sinistro)) {
			msgs.add("Sinistro já existente");
			throw excecao;
		}

		return numeroSinistro;
	}

	private Apolice buscarApoliceVigente(String placa, LocalDateTime dataHoraSinistro) {
		for (Registro reg : daoApolice.buscarTodos()) {
			Apolice apolice = (Apolice) reg;
			Veiculo vei = apolice.getVeiculo();
			if (vei == null || apolice.getDataInicioVigencia() == null || !placa.equals(vei.getPlaca())) {
				continue;
			}
			LocalDateTime inicio = apolice.getDataInicioVigencia().atStartOfDay();
			LocalDateTime fim = inicio.plusYears(1);
			if (!dataHoraSinistro.isBefore(inicio) && dataHoraSinistro.isBefore(fim)) {
				return apolice;
			}
		}
		return null;
	}

	private int obterProximoSequencial(String numeroApolice) {
		List<Sinistro> sinistrosDaApolice = new ArrayList<>();
		for (Registro reg : daoSinistro.buscarTodos()) {
			Sinistro sin = (Sinistro) reg;
			if (numeroApolice.equals(sin.getNumeroApolice())) {
				sinistrosDaApolice.add(sin);
			}
		}
		if (sinistrosDaApolice.isEmpty()) {
			return 1;
		}
		Collections.sort(sinistrosDaApolice, new ComparadorSinistroSequencial());
		return sinistrosDaApolice.get(sinistrosDaApolice.size() - 1).getSequencial() + 1;
	}
}

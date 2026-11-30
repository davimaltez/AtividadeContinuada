# Alterações – 2ª unidade (polimorfismo + SinistroMediator)

Este documento lista o que foi alterado ou criado para atender às melhorias pedidas pelo professor.
O caminho base dos arquivos é `src/br/edu/cs/poo/ac/seguro/`.

**Resultado dos testes:** 113 de 113 passando, incluindo `TesteDAOGenerico2`, `TesteSinistroMediator` e `TestesEntidades`.

---

## 1ª melhoria – Polimorfismo entre Veiculo e Segurado

| Item do enunciado | Situação | Onde |
|---|---|---|
| 1. `Segurado` abstrata | já estava feito | `entidades/Segurado.java` |
| 2. `public abstract boolean isEmpresa()` | já estava feito | `entidades/Segurado.java` |
| 3a. Remover os atributos `SeguradoEmpresa`/`SeguradoPessoa` de `Veiculo` | já estava feito | `entidades/Veiculo.java` |
| 3b. Atributo `proprietario` do tipo `Segurado` | **CORRIGIDO** | `entidades/Veiculo.java` |
| 4. Empresa retorna `true` e pessoa retorna `false` | já estava feito | `entidades/SeguradoEmpresa.java`, `entidades/SeguradoPessoa.java` |
| 5. Ajustes nas classes | **CORRIGIDO** | `testes/TesteVeiculoDAO.java` |

Correções feitas:
- **`Veiculo.java`**: o atributo estava escrito `propietario` e foi renomeado para **`proprietario`**. Com o Lombok, o getter agora é `getProprietario()`.
- **`Veiculo.java`**: a ordem dos atributos mudou para que o construtor fique `Veiculo(placa, ano, proprietario, categoria)`, como os testes do professor esperam (`new Veiculo(placa, 2022, sp, CategoriaVeiculo.BASICO)`). Antes, `categoria` vinha antes do proprietário.
- **`Veiculo.java`**: foi adicionado o `serialVersionUID`.
- **`TesteVeiculoDAO.java`**: `new Veiculo(placa, ano, null, null, categoria)`, com 5 argumentos, passou a ser `new Veiculo(placa, ano, null, categoria)`, com 4.

---

## 2ª melhoria – DAO genérico com a interface Registro

| Item do enunciado | Situação | Onde |
|---|---|---|
| 1. Interface `Registro` com `getIdUnico()`, herdando de `Serializable` | já estava feito | `entidades/Registro.java` |
| 2. `Segurado`, `Apolice`, `Sinistro` e `Veiculo` implementam `Registro` | já estava feito | pacote `entidades` |
| 3. `DAOGenerico` abstrata com `getClasseEntidade()` abstrato | já estava feito | `daos/DAOGenerico.java` |
| 4. `cadastro` privado | já estava feito | `daos/DAOGenerico.java` |
| 5. `buscarTodos()` retorna `Registro[]`; `buscar(String)`, `incluir(Registro)` e `alterar(Registro)` | já estava feito | `daos/DAOGenerico.java` |
| 6. CRUD público com a mesma lógica dos DAOs antigos | **CORRIGIDO** (`excluir`) | `daos/DAOGenerico.java` |
| 7. Um único construtor, sem parâmetros | já estava feito | `daos/DAOGenerico.java` |
| 8. DAOs herdam de `DAOGenerico` e implementam `getClasseEntidade()` | já estava feito | pacote `daos` |

Correções feitas:
- **`DAOGenerico.java`**: `excluir(Registro registro)` passou a ser **`excluir(String id)`**. Os DAOs antigos recebiam o id, e os mediators (`excluir(cnpj)`, `excluir(cpf)`) e o `TesteDAOGenerico2` (test06 e test07) chamam o método com uma String.
- **`ApoliceDAO`, `SinistroDAO`, `VeiculoDAO`, `SeguradoPessoaDAO`, `SeguradoEmpresaDAO`**: foram removidos imports que não eram usados (`CadastroObjetos`, `Apolice`, `Registro`).
- **`TesteApoliceDAO.java`, `TesteSinistroDAO.java`, `TesteVeiculoDAO.java`**: foi adicionado um cast no `dao.buscar(...)`, por exemplo `(Apolice) dao.buscar(numero)`, porque agora o método retorna `Registro`.

---

## 3ª melhoria – SeguradoDAO único

| Item do enunciado | Situação | Onde |
|---|---|---|
| 1. `SeguradoDAO` abstrata, estendendo `DAOGenerico` | já estava feito | `daos/SeguradoDAO.java` |
| 2. `SeguradoEmpresaDAO`/`SeguradoPessoaDAO` herdam de `SeguradoDAO`, com `buscar` específico que usa o `buscar` da superclasse | já estava feito | `daos/SeguradoEmpresaDAO.java`, `daos/SeguradoPessoaDAO.java` |
| 3. Ajustes | sem mudança necessária | – |

---

## 4ª melhoria – Sinistro: `sequencial` e `numeroApolice`

| Item do enunciado | Situação | Onde |
|---|---|---|
| Atributos privados `int sequencial` e `String numeroApolice`, com get/set públicos | já estava feito | `entidades/Sinistro.java` |
| **Esses atributos NÃO devem estar no construtor** | **CORRIGIDO** | `entidades/Sinistro.java` |

Correção feita:
- **`Sinistro.java`**: o `@AllArgsConstructor` do Lombok foi removido, porque colocava `sequencial` e `numeroApolice` no construtor. No lugar dele há um construtor escrito à mão, com os 7 parâmetros originais: `Sinistro(numero, veiculo, dataHoraSinistro, dataHoraRegistro, usuarioRegistro, valorSinistro, tipo)`. Os atributos novos são preenchidos só por `setSequencial(...)` e `setNumeroApolice(...)`.

---

## SinistroMediator (esqueleto do professor, implementado)

### Arquivos novos
| Arquivo | O que é |
|---|---|
| `mediators/DadosSinistro.java` | DTO com `placa`, `dataHoraSinistro`, `usuarioRegistro`, `valorSinistro`, `codigoTipoSinistro`, com get/set e construtor completo |
| `excecoes/ExcecaoValidacaoDados.java` | pacote novo; estende `Exception` e tem `List<String> mensagens`, criada no construtor, com `getMensagens()` |
| `mediators/ComparadorSinistroSequencial.java` | `Comparator<Sinistro>` que ordena pelo `sequencial`; é usado com `Collections.sort` |

### Arquivo alterado: `mediators/SinistroMediator.java`
- **Singleton**: construtor `private`, atributo `static instancia` e `public static SinistroMediator getInstancia()`.
- **`incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual)`**:
  1. Se `dados` for null, lança a exceção com "Dados do sinistro devem ser informados".
  2. Faz as validações acumulando as mensagens na lista, nesta ordem: data/hora nula ou não anterior à atual; placa nula ou em branco, ou veículo não cadastrado; usuário nulo ou em branco; valor ≤ 0; código de tipo inválido. Se houver qualquer erro, lança a exceção.
  3. Busca, entre todas as apólices (`daoApolice.buscarTodos()`), uma que esteja **vigente** e cubra a placa. Vigente significa que a data do sinistro está entre `dataInicioVigencia` e `dataInicioVigencia + 1 ano`. Se não encontrar, a mensagem é "Não existe apólice vigente para o veículo".
  4. Se o valor do sinistro for maior que `valorMaximoSegurado` da apólice, lança a exceção com a mensagem correspondente.
  5. Calcula o **sequencial**: se não houver sinistros com o mesmo `numeroApolice`, é 1; se houver, ordena com `Collections.sort` e `ComparadorSinistroSequencial` e usa o maior sequencial mais 1.
  6. Monta o número: `"S" + numeroApolice + sequencial com 3 dígitos` (`String.format("%03d", ...)`), por exemplo `S123456001`.
  7. Cria o `Sinistro` com o veículo lido do DAO e `dataHoraRegistro = dataHoraAtual`, preenche `numeroApolice` e `sequencial`, grava no `SinistroDAO` e retorna o número.
- O valor é convertido com `new BigDecimal(double)`, o mesmo construtor que o `TesteSinistroMediator` usa no objeto de referência. Com `BigDecimal.valueOf(...)` a comparação do teste falharia.
- As mensagens com acento usam escapes Unicode (`\u00e3`, `\u00ed`, ...) para funcionar em qualquer codificação de arquivo.

### Requisito descoberto pelos testes: `entidades/Apolice.java`
- Foi adicionado o atributo **`LocalDate dataInicioVigencia`**, como último campo. Os testes do professor criam `new Apolice(numero, veiculo, franquia, premio, valorMaximo, dataInicioVigencia)`, com 6 argumentos, e o mediator precisa desse campo para saber se a apólice está vigente.
- **`TesteApoliceDAO.java`**: foi adicionado `null` como 6º argumento nas chamadas `new Apolice(...)`.

---

## Observações
- Os arquivos `.dat` nas pastas `Apolice/`, `Sinistro/`, `Veiculo/` etc. são gerados pelos testes. Vale colocá-los no `.gitignore` para evitar novos problemas no `git pull`.
- `entidades/TipoSinistro.java` está em UTF-8, enquanto o resto do projeto está em windows-1252. Os nomes "Colisão" e "Incêndio" podem aparecer com caracteres estranhos no IntelliJ. Os testes atuais não dependem disso.

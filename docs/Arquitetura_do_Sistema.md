# Arquitetura e Modelagem do Sistema eSports Manager

## 1. Camadas, módulos e pacotes

**Camada de Dados**
- `br.edu.ifba.esports.datastructures`: estruturas encadeadas genéricas (`No`, `ListaEncadeada`, `PilhaEncadeada`, `FilaEncadeada`).
- `br.edu.ifba.esports.model`: entidades do domínio (`Jogador`, `Equipe`, `Estatistica`, `RegistroHistorico`).
- `br.edu.ifba.esports.repository`: persistência. `RepositorioDados` é o contrato; `RepositorioArquivo` grava/lê CSV em `data/`
  (`equipes.csv`, `jogadores.csv`, `reservas.csv`, `historico.csv`).

**Camada de Regras de Negócio**
- `br.edu.ifba.esports.service`: `GerenciadorCampeonato` valida e executa todas as operações, ordena com MergeSort e
  persiste após cada alteração. Devolve `Resultado` (sucesso/erro + mensagem) e vetores; não imprime nem conhece a tela.

**Camada de Interface com o Usuário**
- `br.edu.ifba.esports.ui`: uma aba JavaFX por funcionalidade (`AbaEquipes`, `AbaJogadores`, `AbaEscalacao`,
  `AbaEstatisticas`, `AbaRanking`, `AbaHistorico`) e utilitários (`Ui`, `AbaBase`).
- `br.edu.ifba.esports.app`: `MainApp` (aplicação JavaFX) e `Launcher` (classe `main` do JAR executável).

Dependência entre camadas: `ui/app` → `service` → `repository`/`model`/`datastructures`. A camada de dados nunca depende das camadas acima.

## 2. Requisitos funcionais vs estruturas utilizadas

| Requisito | Estrutura / Algoritmo | Complexidade |
|-----------|------------------------|--------------|
| Histórico de alterações | `PilhaEncadeada<T>` | O(1) inserção / consulta ao mais recente |
| Fila de reservas e substituição | `FilaEncadeada<T>` | O(1) enfileirar / desenfileirar |
| Lista de equipes e jogadores | `ListaEncadeada<T>` | O(1) adicionar, O(n) buscar |
| Ranking por estatística | MergeSort (estável) | O(n log n) |

## 3. Persistência

Cada operação bem-sucedida regrava os quatro arquivos CSV (separador `;`). Ao iniciar, o sistema reconstrói as
listas, a ordem da fila de reservas e as pilhas de histórico (gravadas em ordem cronológica e reempilhadas na mesma ordem).
Linhas corrompidas são ignoradas; falhas de leitura/gravação são informadas ao usuário sem derrubar o sistema.

## 4. Observação sobre Java Collections

As camadas de dados e de negócio não usam `ArrayList`, `LinkedList`, `HashMap`, `Queue` ou `Stack`. Apenas na interface,
o JavaFX exige `ObservableList` para alimentar tabelas e combos; esses objetos são preenchidos a partir de vetores
devolvidos pelo serviço e não armazenam o estado do sistema.

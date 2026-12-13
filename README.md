# eSports Manager – Gerenciamento de Campeonato de e-Sports

Trabalho acadêmico de **Estrutura de Dados (ED)**. O sistema implementa manualmente todas as estruturas
de dados (lista, pilha e fila encadeadas e MergeSort), **sem usar Java Collections** (`ArrayList`,
`LinkedList`, `HashMap`, `Queue`, `Stack`) nas camadas de dados e de negócio. A interface gráfica usa
**JavaFX**.

## Autores e docente

**Autores**

- Nícolas Prado de Oliveira
- Fernanda Oliveira Campos
- Samuel Bernardo Silva
- Fabio Alves dos Santos
- Helder Felipe Farias Silva

**Docente:** Cláudio Rodolfo S. de Oliveira

## Arquitetura em camadas

```text
esports-manager/
├── data/                         # Arquivos CSV gerados pela persistência
├── docs/                         # Documentação técnica
├── src/main/java/br/edu/ifba/esports/
│   ├── datastructures/           # CAMADA DE DADOS: ListaEncadeada, PilhaEncadeada, FilaEncadeada, No
│   ├── repository/               # CAMADA DE DADOS: RepositorioDados (interface) e RepositorioArquivo (CSV)
│   ├── model/                    # Domínio: Jogador, Equipe, Estatistica, RegistroHistorico
│   ├── service/                  # REGRAS DE NEGÓCIO: GerenciadorCampeonato, Resultado (+ MergeSort)
│   ├── ui/                       # INTERFACE (JavaFX): abas e utilitários de tela
│   └── app/                      # MainApp (JavaFX) e Launcher (entrada do JAR)
└── pom.xml
```

| Camada | Pacotes | Responsabilidade |
|--------|---------|------------------|
| Dados | `datastructures`, `repository`, `model` | Estruturas encadeadas, entidades e gravação/leitura em arquivos |
| Regras de negócio | `service` | Validações, escalação, substituição, estatísticas, ranking, histórico |
| Interface com o usuário | `ui`, `app` | Telas JavaFX (nenhuma regra de negócio aqui) |

## Funcionalidades (telas)

- **Equipes**: cadastro e listagem (vagas ocupadas e tamanho da fila de reservas).
- **Jogadores**: cadastro, listagem e pesquisa por nome/nickname (ou ID na tela de escalação).
- **Escalação**: associar jogador a equipe como titular/reserva, remover, alternar titular/reserva e
  substituir um titular pelo primeiro da **fila de reservas**.
- **Estatísticas**: registrar partida (abates, assistências, MVP). Pontuação = abates×2 + assistências + MVPs×5.
- **Ranking**: ordenação decrescente por **MergeSort** (pontuação, abates, assistências, MVPs ou partidas).
- **Histórico**: pilha de alterações global, por equipe ou por jogador (mais recente primeiro).

Os dados são salvos automaticamente a cada operação na pasta `data/` (relativa ao diretório de execução).
O botão **Carregar dados de exemplo** popula o sistema para demonstração.

## Como executar

Requisitos: **JDK 17+** e **Maven**.

```bash
# executar direto (sem gerar o JAR)
mvn clean javafx:run

# gerar o JAR executável (JavaFX embutido)
mvn clean package
java -jar target/esports-manager-1.0-SNAPSHOT.jar
```

> O JAR embute as bibliotecas nativas do JavaFX do **sistema operacional em que o `mvn package` foi executado**.
> Gere o JAR na mesma plataforma (Windows/Linux/macOS) em que ele será apresentado.

### Eclipse
`File > Import > Maven > Existing Maven Projects`, selecione a pasta do projeto e execute a classe
`br.edu.ifba.esports.app.Launcher`. Para gerar o JAR: `Run As > Maven build...` com o goal `clean package`.

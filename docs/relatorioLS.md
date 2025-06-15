## Introdução

O projeto desenvolvido no contexto de Laboratório de Software consiste na implementação de um sistema para controlar 
registos e interações associadas a clubs e os seus campos de padel.

Na primeira fase do projeto, o foco  esteve na conceção, modelação e desenvolvimento da lógica de backend, com ênfase na 
disponibilização de endpoints HTTP destinados a aplicações frontend.

Posteriormente, o projeto evoluiu para a implementação de um modelo Single Page Application (SPA), permitindo ao 
utilizador aceder a uma interface web dedicada às operações de consulta (GET). A evolução incluiu também a extensão da 
API com funcionalidades para eliminar (delete rental) e atualizar (update rental) reservas, possibilitando ao utilizador 
remover ou alterar a reserva do seu court conforme necessário.

Seguidamente, o projeto foi complementado com refatorações de código, melhorias visuais com CSS, e implementação de um sistema de autenticação por token, que garante que apenas utilizadores autenticados possam aceder a funcionalidades restritas como agendar ou cancelar reservas.


## Design da Base de Dados
### Modelo Conceptual:

Os diagramas abaixo ilustram o modelo Entidade-Relacionamento que representa os dados tratados pelo sistema.

<p align="center">
    <img src="./DiagramaEntidadeRelacao.png" alt="Fig1" width="600" />
</p>
<p align="center">
  <em>Figura 1- Entity-Relationship Diagram</em>
</p>

Nós destacamos os seguintes aspectos:
* Um club tem apenas um owner;
* Um user pode ser owner de vários clubs;
* Um club pode ter vários courts;
* Um court pertence exclusivamente a um club;
* Uma rental está associada a apenas um user e um court de um certo club.

O modelo conceitual possui as seguintes restrições:
* O _email_ tem de ter um `@` obrigatóriamente;
* O _email_ do utilizador tem de ser único;
* Na criação de um _rental_ a data tem de ser superior à data atual e não pode estar sobreposta às datas das reservas 
* para o mesmo _court_;

### Modelo Físico:
O modelo físico corresponde à tradução do modelo conceptual para uma estrutura de tabelas, colunas, chaves primárias 
e estrangeiras.  

A implementação do modelo físico foi realizada em _PostgreSQL_.


## Organização do Software
### Open-API Specification:

A API foi especificada utilizando o formato OpenAPI 3.0, que possibilita uma descrição detalhada dos endpoints, métodos 
HTTP, parâmetros, respostas e códigos de erro.

A especificação completa da API pode ser encontrada no ficheiro sessions-api.yaml e pode ser encontrado na seguinte 
localização: 
_src/main/resources/public/padel.yaml_


### Request Details:

Quando um cliente faz um pedido para o servidor, este deve enviar uma resposta de acordo com o pedido efetuado. 
Para que tal seja possível, o pedido irá passar por 3 camadas: a _WebAPI_, os _Services_ e a _Data_.

#### WebAPI

Esta camada é resposável por receber os pedidos dos clientes e através dos dados enviados converte-los num objeto que 
seja perceptível pela camada \textit{services} e por fim devolver a resposta ao cliente, esta resposta deve ser 
convertida em formato Json de modo a que o cliente a consiga entender.

Para isso, chamam métodos auxiliares da camada de dados (Data), que realizam as operações na base de dados.

Caso algo não esteja conforme o esperado, a camada Services é responsável por lançar exceções.

Por fim, os Services enviam a resposta de volta à WebAPI.

#### Services

Os Services encapsulam a lógica de negócio: validações, autenticação, restrições, deteção de conflitos, etc. É aqui que são lançadas exceções do tipo ServiceException, consoante o tipo de erro detetado (parâmetro em falta, token inválido, conflito de horários, etc.)

#### Data

A classe Data é formada por duas subclasses: _DataMem_ e _PostgresData_.

* PostgresData é responsável por realizar as operações na base de dados. Por exemplo, inserir, atualizar, e/ou selecionar.
Para isso, a cada operação feita é estabelecida uma conexão com a base de dados e após ser executada a operação 
pretendida, é fechada essa mesma conexão.
* DataMem  tem um papel importante, especialmente para a realização de testes unitários, tanto dos Services quanto da 
WebAPI, permitindo que esses testes sejam realizados sem a necessidade de uma base de dados real.

##### _newRental()_

A função _newRental()_,implementa toda a lógica relacionada com o agendamento de arrendamentos dos campos. No nosso 
projeto, os utilizadores podem efetuar reservas, mas existem algumas restrições quanto à data de início e à duração do 
arrendamento.
A data de início tem obrigatoriamente de ser posterior à data e hora atual, ou seja, apenas se permitem reservas 
futuras. Quanto à duração, esta está limitada a valores entre 1 e 5 horas.
Relativamente à gestão de conflitos com reservas já existentes, adotámos a medida de que os clubes nunca encerram, o que 
implica que os campos podem ser arrendados a qualquer hora do dia. Além disso, uma reserva pode prolongar-se para o dia 
seguinte, dependendo da sua duração.
A nossa lógica para evitar sobreposição de reservas consiste em verificar se o intervalo da nova reserva (início + 
duração) não colide com o horário de qualquer outra reserva já registada para o mesmo campo.

#### _updateRental()_

A funcionalidade de atualização de reservas (updateRental) permite que um utilizador autenticado altere a data e/ou 
duração de uma reserva existente de um court de padel. Esta operação começa pela validação do token de autorização e 
pela verificação da existência do utilizador. O sistema aceita novos valores para a data e duração, garantindo que a 
nova reserva não se sobrepõe a outras já existentes para o mesmo court. Caso o pedido seja válido, o registo da reserva 
é atualizado na base de dados através de uma operação SQL, ou na memória. A API responde adequadamente a diferentes 
situações de erro, como formato inválido de data, duração fora dos limites permitidos ou tentativa de alteração de uma 
reserva que não pertence ao utilizador.

#### _deleteRental()_
A funcionalidade de remoção de reservas (deleteRental) permite a um utilizador autenticado eliminar uma reserva 
previamente realizada num court de padel. O processo começa pela extração e validação do token de autenticação e pela 
verificação da existência do utilizador. Em seguida, é feita a tentativa de remoção da reserva identificada pelo seu ID 
na base de dados. A operação assegura que apenas reservas válidas podem ser eliminadas, respondendo com mensagens de 
erro adequadas em casos como ausência da reserva ou token inválido. Em caso de sucesso, é devolvida uma confirmação da 
eliminação da reserva.


### Connection Management:

A classe ConnectionDB é encarregue de estabelecer conexões com a base de dados. Para isso, define um companion object 
com uma propriedade lazy, baseada em PGSimpleDataSource, que só é inicializada quando for realmente necessária. 
A função getCon() recorre a essa propriedade dataSource e invoca o método getConnection() para obter uma instância de 
ligação ativa à base de dados.

### ConnectionDB:
A classe ConnectionDB é responsável por criar as instâncias de conexão com a base de dados. Esta classe define um companion object que utiliza a classe PGSimpleDataSource numa propriedade lazy, o que garante que a instância só é inicializada quando necessária.

A função getCon() usa essa propriedade para invocar o método getConnection(), obtendo assim uma ligação ativa à base de dados PostgreSQL com as credenciais e endereço definidos internamente.

### PostgresData:
A classe PostgresData é responsável por executar todas as operações na base de dados real. Em cada método, é invocada a função getCon() para obter uma ligação. Após a execução da operação pretendida, a ligação é sempre encerrada no bloco finally, assegurando a sua libertação.

Esta classe implementa várias interfaces, o que permite reutilização da mesma lógica de acesso a dados para múltiplas entidades.

### Acesso de Dados:

### Classes de Dados:
Foi criada uma data class de domínio para cada entidade principal do sistema: User, Club, Court e Rental. Estas classes residem na pasta model e incluem validações no construtor. Por exemplo, a classe Rental verifica que a duração está entre 1 e 5 horas e que a data da reserva é futura.

Além disso, são utilizadas data classes auxiliares na camada WebAPI, os chamados DTOs (Request e Response), definidos em ficheiros como UsersDTOs.kt, ClubsDTOs.kt, etc. Estes DTOs ajudam a separar os modelos internos dos modelos expostos na API, simplificando a serialização e desserialização em JSON.

### SQL Queries:
As operações de base de dados são realizadas com recurso a instruções SQL escritas diretamente no código, usando PreparedStatements. As queries são executadas na função executeQuery, definida em PostgresData.kt.

As operações incluem SELECT, INSERT, UPDATE, DELETE com cláusulas de verificação como OFFSET, LIMIT, ILIKE, RETURNING, entre outras. Por exemplo, na criação de uma nova reserva (newRental), é usada a cláusula RETURNING rid para obter o ID da reserva recém-criada. A função getAvailableHours usa EXTRACT(HOUR FROM date) para obter as horas ocupadas num certo dia.

### Error Handling/Processing:

Com o objetivo de tratar adequadamente os erros no sistema, foi criada a sealed class ServiceException, que permite 
lançar exceções personalizadas, associando status codes HTTP a mensagens de erro específicas conforme o tipo de falha 
detetada.

### Frontend:
Para uma melhor organização foi criada a diretoria static-content, onde se encontra toda a lógica associada à SPA (Single Page Application).
Esta diretoria contém o ficheiro index.html com dois botões iniciais: um para aceder à aplicação e outro para aceder aos testes.

## Design da Single Page Application (SPA)

Para a implementação da SPA, recorremos ao seguinte esquema que nos foi fornecido:

<p align="center">
    <img src="./DiagramaSPA.png" alt="Fig1" width="600" />
</p>
<p align="center">
  <em>Figura 1- SPA Diagram</em>
</p>

A interface web do sistema foi desenvolvida com base no modelo Single Page Application (SPA), estando organizada numa 
pasta spa. O ficheiro index.html define a estrutura base da página web, enquanto vários módulos JavaScript asseguram a 
lógica e interação da aplicação.

O ficheiro index.js é responsável por inicializar a aplicação, carregando o router e configurando os elementos principais 
do layout. O módulo router.js gere a navegação entre diferentes páginas da aplicação, atualizando dinamicamente o 
conteúdo exibido com base nas alterações da hash na URL. Para facilitar a criação dinâmica de componentes HTML, foi 
desenvolvido o módulo DSL.js, que disponibiliza funções reutilizáveis para a construção eficiente de elementos HTML.

O ficheiro layout.css define o estilo visual da aplicação, abrangendo o design dos menus, das listas e das áreas de conteúdo.

### Handlers:
A pasta handlers contém ficheiros divididos por entidade, responsáveis por, recolher os dados dos formulários, preparar os pedidos a enviar para a API, processar as respostas recebidas, invocar as funções das views para atualizar a interface.

### Routes:
As rotas são configuradas no ficheiro index.js e geridas por router.js, que vê as alterações na hash da URL e chama o handler correspondente através do método addRouteHandler.

### Views:
A pasta views contém a lógica de construção dinâmica dos elementos HTML da SPA (e.g. formulários, tabelas, mensagens de erro).
Estas funções são chamadas pelos handlers para atualizar a interface com base nas ações do utilizador.

### Login: FAZER
FAZER

### Testes unitários:

No projeto, foram igualmente implementados testes de unitários para validar se as funções invocadas, os fluxos de 
execução e os caminhos lógicos estão corretamente definidos e coerentes.

## Critical Evaluation

Após a conclusão da primeira fase do nosso projeto, concluimos que esta etapa foi fundamental para a boa organização do 
nosso código, seguida de boas práticas na separação de responsabilidades e documentação. 

A abordagem de testes unitários e a flexibilidade na camada de dados são pontos positivos para um melhor funcionamento 
do nosso código. No entanto, há sempre espaço para melhorias, principalmente na gestão eficiente das conexões à base de 
dados, no tratamento de erros e na segurança da API.

A segunda fase do projeto permitiu uma evolução significativa da aplicação, ao introduzir uma interface web interativa 
baseada num modelo Single Page Application (SPA) e ao expandir as funcionalidades da API com operações de atualização e 
remoção de reservas. A estrutura modular adotada para o frontend, com separação clara de responsabilidades entre os 
diferentes ficheiros, facilita a manutenção e a escalabilidade futura da aplicação. A integração entre frontend e 
backend mostrou-se eficaz, proporcionando uma experiência de utilização fluída para as operações de consulta e gestão 
de reservas. No entanto, a aplicação poderia ser ainda melhorada através de uma validação de dados mais robusta no 
frontend e de uma gestão de erros mais detalhada na interface de utilizador, de forma a tornar o sistema mais resiliente 
e informativo em caso de falhas.







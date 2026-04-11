# Revisão para Prova 01 - Aplicativos Móveis

**Instituição:** Universidade Franciscana (UFN)   

**Data** 11/04/2026

**Professor:** André F. dos Santos 

**Aluno:** Matheus Nogueira Albuquerque

---

## Questões de Múltipla Escolha

### 1. Sobre o Android Jetpack e a biblioteca Room, assinale a alternativa correta:
* a) O Room é um banco de dados novo que substitui completamente o SQLite no Android.
* ```b) O Jetpack é um conjunto de bibliotecas que ajuda a manter o código compatível entre diferentes versões do sistema.```
* c) A anotação @Entity é usada dentro do DAO para definir os comandos SQL de inserção.
* d) O Room permite realizar consultas pesadas na Thread principal (UI Thread) por padrão.
* e) O uso do Room aumenta a quantidade de código manual (boilerplate) comparado ao SQLite puro.

### 2. No desenvolvimento Android, para que um objeto da 'classe Aluno' possa ser passado entre duas Activities através de uma Intent utilizando putExtra(), é obrigatório que a classe:
* a) Estenda a classe SQLiteOpenHelper.
* b) Implemente a interface View.OnClickListener.
* ```c) Implemente a interface Serializable.```
* d) Seja anotada com @PrimaryKey.
* e) Possua apenas atributos do tipo String.

### 3. Durante o desenvolvimento do CRUD, utilizamos o método 'onResume()' na 'ListarAlunosActivity'. Por que esse método é preferível ao 'onCreate()' para recarregar a lista de alunos?
* a) Porque o onResume() é o único método que tem acesso ao AlunoDao.
* b) Porque o onCreate() só é executado quando o app é instalado no celular.
* ```c) Porque o onResume() é executado toda vez que a tela volta a ter o foco, garantindo que dados editados em outra tela apareçam atualizados.```
* d) Porque o onCreate() consome muita memória RAM ao carregar listas.
* e) Porque o ciclo de vida do Android exige que o banco de dados seja fechado no onCreate().

### 4. Ao trabalhar com a câmera, recebemos um Bitmap no onActivityResult. Para salvar essa imagem no banco de dados SQLite (tipo BLOB), qual o procedimento necessário?
* a) Salvar o objeto Bitmap diretamente, pois o SQLite aceita objetos Java.
* b) Converter o Bitmap em uma String usando o método toString().
* ```c) Usar o método compress() do Bitmap para transformá-lo em um array de bytes (byte[]).```
* d) Salvar apenas o ID da imagem que está na pasta res/drawable.
* e) O Android não permite salvar fotos no SQLite, apenas no Firebase.

### 5. Na arquitetura do Room, qual componente é responsável por definir as assinaturas dos métodos de acesso aos dados (Insert, Delete, Query) utilizando interfaces?
* a) Entity
* b) Database
* c) SQLiteOpenHelper
* ```d) DAO (Data Access Object)```
* e) ViewModel

---

## Questões Dissertativas

### 6. Explique a diferença prática entre o uso do SQLite puro (com SQLiteOpenHelper) e o uso da biblioteca Room. Cite pelo menos duas vantagens do Room.
**Resposta:** A utilização do SQLite puro demanda que o programador escreva consultas SQL manualmente e gerencie cursores de forma trabalhosa, o que abre margem para falhas. O Room surge como uma camada de abstração que utiliza anotações para automatizar esse processo. Suas principais vantagens incluem a detecção de erros de SQL durante a compilação e uma redução drástica na necessidade de escrever códigos repetitivos (boilerplate).

### 7. No método de exclusão de um aluno, você utilizou três comandos: alunosFiltrados.remove(aluno), alunos.remove(aluno) e dao.excluir(aluno). Por que é necessário remover o objeto tanto das listas em memória quanto do banco de dados?
**Resposta:** O comando do DAO é responsável por apagar o registro fisicamente do armazenamento do celular. Já a exclusão nas listas (em memória) é o que garante que o usuário pare de ver o item na tela imediatamente; sem isso, o dado continuaria aparecendo na interface até que uma atualização completa da lista fosse disparada, mesmo já tendo sido removido do banco.

### 8. Analise o comando: db.execSQL("create table aluno(id integer primary key autoincrement, nome varchar(50), fotoBytes BLOB)");. Qual a função do tipo de dado BLOB e o que aconteceria se tentássemos salvar uma foto em um campo varchar?
**Resposta:** O tipo BLOB é projetado para guardar objetos binários de grande porte, como fotografias transformadas em sequências de bytes. Se tentássemos usar um campo varchar, o banco de dados tentaria ler esses bytes como caracteres de texto, resultando em dados corrompidos que tornariam impossível reconstruir a imagem original para exibição.

### 9. Descreva o papel do arquivo AndroidManifest.xml no contexto de permissões de hardware, como o uso da câmera.
**Resposta:** O arquivo Manifest funciona como um registro central que define as permissões e recursos que o aplicativo exige para operar. No caso da câmera, é vital declarar as tags de permissão e de funcionalidade; caso contrário, o sistema Android bloqueia o acesso ao componente por questões de privacidade, levando o aplicativo a fechar inesperadamente ao tentar usar o hardware. É tipo um contrato do app com o sistema operacional do celular.

### 10. O que é o Android Jetpack e como as bibliotecas contidas nele (como o Room) facilitam a vida do desenvolvedor em relação às diferentes versões de Android no mercado?
**Resposta:** O Jetpack é um ecossistema de bibliotecas desenvolvidas para oferecer estabilidade e padronização. Ele facilita o cotidiano do desenvolvedor por ser retrocompatível, o que significa que funcionalidades modernas podem ser implementadas e funcionar corretamente mesmo em dispositivos com versões bem mais antigas do sistema, sem a necessidade de criar códigos específicos para cada versão.

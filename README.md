# Lista de Exercícios: Revisão de Desenvolvimento Android CRUD

---

## 1. Em qual diretório (pasta) do projeto ficam armazenados os arquivos de layout XML?

> Os arquivos de layout ficam armazenados no diretório `res/layout/`.

---

## 2. Qual é o comando em Java utilizado para vincular um componente do XML (como um EditText ou Button) a uma variável no código Java?

> Nós utilizamos o comando `findViewById(R.id.id_do_componente_no_xml)`.

---

## 3. Onde (em qual arquivo) definimos qual será a primeira Activity a ser aberta quando o app inicia? Explique qual tag é responsável por isso.

> A Activity principal é definida no arquivo `AndroidManifest.xml`.

> A tag responsável por isso é a `<intent-filter>` que fica dentro da declaração da tag `<activity>`.

> Para que ela seja a primeira a abrir, essa intent-filter precisa ter a `action` definida como `android.intent.action.MAIN` e a `category` como `android.intent.category.LAUNCHER`.

---

## 4. Se o seu aplicativo precisasse de permissão para acessar a internet ou o GPS, em qual arquivo essa permissão deveria ser declarada?

> Toda permissão precisa ser declarada também no arquivo `AndroidManifest.xml`, utilizando a tag `<uses-permission>`.

---

## 5. Em qual arquivo de configuração do Gradle definimos as versões mínima (minSdk) e alvo (targetSdk) do Android?

> Nós definimos essas versões no arquivo `build.gradle` (ou `build.gradle.kts`) em nível de Módulo (geralmente chamado de `build.gradle (Module: app)`).

---

## 6. Qual a diferença prática entre uma Intent Explícita e uma Intent Implícita? Dê um exemplo de uso para cada uma.

> **Intent Explícita:**  
> É quando eu sei exatamente para qual tela (classe) do meu próprio aplicativo eu quero ir. Eu digo o nome exato.
>
> *Exemplo:*  
> `Intent intent = new Intent(this, CadastroAlunoActivity.class); startActivity(intent);` (Ir da tela principal para a tela de cadastro).

<br>

> **Intent Implícita:**  
> É quando eu não digo a tela exata, mas digo qual ação eu quero fazer (como abrir um site, tirar uma foto) e o sistema Android escolhe ou pergunta ao usuário qual aplicativo do celular pode resolver isso.
>
> *Exemplo:*  
> `Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")); startActivity(intent);` (Abrir o navegador de internet).

---

## 7. No método obterTodos() da classe AlunoDao, utilizamos um objeto chamado Cursor. Qual é a função desse objeto e o que o método moveToNext() faz?

> O `Cursor` funciona como um ponteiro ou uma tabela temporária que vai guardar todos os resultados que retornaram do banco de dados após uma consulta (query).

> O método `moveToNext()` serve para mover esse ponteiro para a próxima linha da tabela de resultados.

> Ele é muito usado dentro de um laço `while`, pois ele retorna `true` se conseguir pular para a próxima linha (se tiver aluno ali), e `false` quando acabarem os dados.

---

## 8. Sobre o componente ListView: o que é um Adapter e por que ele é necessário para exibir a lista de alunos?

> Um `Adapter` (adaptador) serve como uma "ponte" entre os nossos dados (a lista de alunos que veio do banco) e o componente visual `ListView` da tela.

> Ele é necessário porque o ListView sozinho não sabe como pegar um objeto Java (como "Aluno") e transformar em texto/visual para exibir.

> O Adapter pega cada aluno da nossa lista e "monta" a linha pra aparecer direitinho na tela.

---

## 9. Na classe Conexao (que estende SQLiteOpenHelper), para que servem os métodos onCreate e onUpgrade?

> **onCreate:**
>
> É chamado apenas uma única vez, quando o banco de dados é criado no celular do usuário.
>
> É aqui que colocamos os comandos SQL de `CREATE TABLE` para construir as tabelas estruturais.

<br>

> **onUpgrade:**
>
> É chamado quando nós alteramos a versão do banco de dados (porque atualizamos o app e colocamos uma coluna nova, por exemplo).
>
> Geralmente usamos ele para dar `DROP TABLE` e apagar as tabelas velhas antes de criar as novas.

---

## 10. No arquivo AlunoDao.java, para que serve o método getWritableDatabase() e em qual momento ele é chamado?

> Esse método serve para abrir a conexão com o banco de dados com permissão de escrita e leitura.

> Ele é chamado sempre que precisamos fazer uma operação que modifica o banco, como comandos de `INSERT` (inserir aluno), `UPDATE` (atualizar dados) ou `DELETE` (excluir).

---

## 11. Na classe Aluno.java, por que implementamos a interface Serializable?

> Nós implementamos a interface `Serializable` para que o objeto da classe `Aluno` possa ser transformado em uma sequência de bytes.

> Isso é necessário para conseguirmos "empacotar" e enviar um objeto aluno inteiro de uma tela para outra através de uma `Intent` (usando o método `putExtra()`).

> Muito útil quando clicamos num aluno da lista pra editar os dados dele em outra Activity.

---

## 12. No método obterTodos(), os dados são extraídos do Cursor usando índices (0, 1, 2...). Esses índices referem-se a quê e o que acontece se mudarmos a ordem das colunas no comando SQL query?

> Esses índices referem-se à posição das colunas no resultado que a nossa consulta (select) retornou (ex: 0 pode ser o id_aluno, 1 seria o nome, 2 o cpf).

> Se nós mudarmos a ordem das colunas no comando SQL, a extração vai quebrar ou cruzar dados incorretos (como colocar o CPF dentro da variável Nome do objeto), pois os índices fixos apontariam para a informação errada.

> (Por isso é mais seguro usar `cursor.getColumnIndex("nome_da_coluna")` em vez de números fixos).

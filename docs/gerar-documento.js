const fs = require("fs");
const path = require("path");
const {
  Document, Packer, Paragraph, TextRun, ImageRun,
  AlignmentType, LevelFormat, HeadingLevel, PageBreak
} = require("docx");

const DOCS = __dirname;

function p(text, opts = {}) {
  return new Paragraph({
    spacing: { after: 160, line: 276 },
    alignment: AlignmentType.JUSTIFIED,
    ...opts,
    children: [new TextRun({ text, ...(opts.run || {}) })],
  });
}
function bullet(text) {
  return new Paragraph({
    numbering: { reference: "bul", level: 0 },
    spacing: { after: 80, line: 276 },
    children: [new TextRun(text)],
  });
}
const heading = (text, level) =>
  new Paragraph({ heading: level, children: [new TextRun(text)] });

const imgData = fs.readFileSync(path.join(DOCS, "diagrama-classes.png"));

const doc = new Document({
  creator: "Caroline",
  title: "Trabalho - BiblioTech",
  // Fonte comum de aluno (Times New Roman 12), titulos pretos e simples
  styles: {
    default: { document: { run: { font: "Times New Roman", size: 24 } } },
    paragraphStyles: [
      { id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 28, bold: true, font: "Times New Roman", color: "000000" },
        paragraph: { spacing: { before: 240, after: 120 }, outlineLevel: 0 } },
      { id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { size: 26, bold: true, font: "Times New Roman", color: "000000" },
        paragraph: { spacing: { before: 160, after: 100 }, outlineLevel: 1 } },
    ],
  },
  numbering: {
    config: [
      { reference: "bul", levels: [{ level: 0, format: LevelFormat.BULLET, text: "•",
        alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 720, hanging: 360 } } } }] },
    ],
  },
  sections: [{
    properties: { page: {
      size: { width: 12240, height: 15840 },
      margin: { top: 1440, right: 1440, bottom: 1440, left: 1440 },
    } },
    children: [
      // ---------- CAPA SIMPLES ----------
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 1800, after: 0 },
        children: [new TextRun({ text: "Sistema de Gerenciamento de Biblioteca", bold: true, size: 32 })] }),
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 1600 },
        children: [new TextRun({ text: "(BiblioTech)", size: 28 })] }),
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 80 },
        children: [new TextRun({ text: "Documento explicativo do projeto", size: 26 })] }),
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 1600 },
        children: [new TextRun({ text: "Trabalho de Desenvolvimento Web com Java", size: 24, italics: true })] }),
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 60 },
        children: [new TextRun({ text: "Aluna: Caroline", size: 24 })] }),
      new Paragraph({ alignment: AlignmentType.CENTER,
        children: [new TextRun({ text: "Curso: ____________________   Disciplina: ____________________", size: 22 })] }),
      new Paragraph({ children: [new PageBreak()] }),

      // ---------- INTRODUCAO ----------
      heading("1. Introdução", HeadingLevel.HEADING_1),
      p("Neste trabalho eu desenvolvi um sistema web para gerenciar uma biblioteca, que chamei de BiblioTech. A ideia foi colocar em prática o que a gente viu na disciplina sobre Java para web, usando JSP e Servlets, junto com banco de dados MySQL."),
      p("O sistema permite cadastrar usuários e livros, registrar empréstimos, fazer devolução e renovação, além de ter uma tela de login e um relatório de empréstimos por período. Tentei organizar tudo no padrão MVC, que foi o que aprendemos para separar as partes do código."),

      // ---------- DIAGRAMA ----------
      heading("2. Diagrama de Classes", HeadingLevel.HEADING_1),
      p("Abaixo está o diagrama de classes do projeto. Separei as classes em quatro pacotes: o model (que são as entidades, ou seja, as classes que representam as tabelas), o dao (que faz o acesso ao banco), o util (que tem a conexão) e o controller (que são os Servlets e o filtro de login)."),
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 120, after: 80 },
        children: [new ImageRun({ type: "png", data: imgData,
          transformation: { width: 620, height: 437 },
          altText: { title: "Diagrama de Classes", name: "Diagrama",
            description: "Diagrama de classes do BiblioTech" } })] }),
      new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 200 },
        children: [new TextRun({ text: "Figura 1 - Diagrama de classes do sistema", italics: true, size: 20 })] }),
      p("Resumindo o que cada parte faz:"),
      bullet("model: classes Usuario, Livro, Emprestimo e Bibliotecario. Só guardam os dados (atributos, construtores e os getters e setters)."),
      bullet("dao: classes UsuarioDAO, LivroDAO, EmprestimoDAO e BibliotecarioDAO. São elas que fazem os comandos SQL no banco (inserir, listar, atualizar, etc.)."),
      bullet("util: a classe ConnectionFactory, que abre a conexão com o MySQL."),
      bullet("controller: os Servlets, que recebem o que vem das telas, chamam os DAOs e mandam o resultado de volta para as páginas JSP."),
      new Paragraph({ children: [new PageBreak()] }),

      // ---------- ARQUITETURA MVC ----------
      heading("3. A Arquitetura MVC que eu usei", HeadingLevel.HEADING_1),
      p("MVC quer dizer Model, View e Controller. A ideia é dividir o sistema em três partes para não misturar tudo no mesmo lugar e ficar mais fácil de organizar e dar manutenção. Foi assim que eu fiz no projeto:"),

      heading("3.1. Model", HeadingLevel.HEADING_2),
      p("É a parte dos dados. Aqui ficam as classes de entidade (Usuario, Livro, Emprestimo e Bibliotecario), que são bem simples e só têm os atributos com os getters e setters. Junto delas ficam as classes DAO, que são as que realmente conversam com o banco de dados usando JDBC. Para não repetir código de conexão, criei a classe ConnectionFactory."),

      heading("3.2. View", HeadingLevel.HEADING_2),
      p("É a parte que o usuário vê, ou seja, as páginas JSP. Elas ficam dentro da pasta webapp. Eu procurei deixar as páginas só mostrando os dados, usando as tags do JSTL (como o c:forEach para listar e o c:if para condições), em vez de escrever muito código Java dentro do JSP, que o professor falou que não é uma boa prática. Tenho telas de lista, de formulário, de relatório e de login. Também fiz um cabeçalho separado (_header.jspf) para reaproveitar o menu em todas as páginas."),

      heading("3.3. Controller", HeadingLevel.HEADING_2),
      p("São os Servlets, que ficam no meio do caminho entre a tela e o banco. Quando o usuário envia um formulário, o Servlet pega os dados, faz a validação, chama o DAO certo e depois manda para a página JSP mostrar o resultado. Para não criar um Servlet para cada coisa, usei um parâmetro chamado \"acao\" que diz o que o Servlet tem que fazer (listar, novo, editar, buscar...)."),

      heading("3.4. Como funciona um pedido (passo a passo)", HeadingLevel.HEADING_2),
      p("Mais ou menos o caminho que a informação faz quando alguém usa o sistema:"),
      bullet("1) O usuário clica ou envia um formulário no navegador."),
      bullet("2) O filtro de login (AuthFilter) verifica se a pessoa está logada. Se não estiver, manda para a tela de login."),
      bullet("3) O Servlet recebe o pedido, lê os dados e valida."),
      bullet("4) O Servlet chama o DAO, que acessa o MySQL pela ConnectionFactory."),
      bullet("5) O DAO devolve os objetos (do model) para o Servlet."),
      bullet("6) O Servlet manda esses dados para o JSP, que monta a página HTML."),
      p("Quando é uma gravação (cadastro ou edição), eu uso o redirecionamento depois de salvar para não acontecer de enviar o formulário duas vezes se a pessoa apertar F5."),
      new Paragraph({ children: [new PageBreak()] }),

      // ---------- DESAFIOS ----------
      heading("4. Desafios e Soluções", HeadingLevel.HEADING_1),
      p("Durante o desenvolvimento eu tive algumas dificuldades. Vou comentar as principais e como consegui resolver:"),

      heading("4.1. Empréstimo e quantidade do livro", HeadingLevel.HEADING_2),
      p("Quando registra um empréstimo, eu preciso salvar o empréstimo e também tirar 1 da quantidade do livro. Fiquei com medo de uma operação dar certo e a outra não, deixando o banco errado. Para resolver, usei transação no JDBC (setAutoCommit(false) com commit e rollback). Assim, ou as duas coisas acontecem juntas, ou nenhuma acontece. Também coloquei uma verificação para não deixar emprestar livro que está com quantidade zero."),

      heading("4.2. Segurança no banco (SQL Injection)", HeadingLevel.HEADING_2),
      p("O professor explicou que não pode montar o SQL juntando texto, senão o sistema fica inseguro. Então usei PreparedStatement com \"?\" em todas as consultas e passei os valores pelos métodos set. Também usei o try-with-resources para fechar a conexão sozinho e não esquecer nenhuma aberta."),

      heading("4.3. Empréstimo atrasado", HeadingLevel.HEADING_2),
      p("Eu queria que o empréstimo aparecesse como ATRASADO quando passasse da data, sem eu ter que mudar na mão. Fiz um método que dá um UPDATE comparando a data prevista com a data de hoje (CURDATE()), e chamo ele antes de listar os empréstimos."),

      heading("4.4. Login e senha", HeadingLevel.HEADING_2),
      p("Para a parte de login, usei a sessão (HttpSession) para guardar quem está logado e criei um filtro (AuthFilter) que protege as telas: se não estiver logado, ele manda para a página de login. As senhas eu não guardei direto no banco, guardei o hash (SHA-256), que foi o jeito que achei de deixar um pouco mais seguro."),

      heading("4.5. O problema mais chato: o Tomcat não iniciava", HeadingLevel.HEADING_2),
      p("Esse me deu bastante trabalho. Na hora de rodar no Tomcat, dava um erro estranho \"Unable to establish loopback connection\" e o servidor não subia. Eu achei que era a versão do Java, então testei com três versões diferentes (17, 21 e 25) e em todas dava o mesmo erro."),
      p("Depois de pesquisar bastante, descobri que o problema era o acento no nome do meu usuário do Windows (a pasta é C:\\Users\\USUÁRIO). O Java cria um arquivo temporário interno e o acento no caminho fazia dar erro. A solução foi indicar uma pasta sem acento usando a opção -Djdk.net.unixdomain.tmpdir=C:\\Temp, que eu coloquei no arquivo setenv.bat do Tomcat. Depois disso funcionou e consegui abrir o sistema no navegador."),

      heading("4.6. Datas entre Java e MySQL", HeadingLevel.HEADING_2),
      p("Tive uma confusão para usar as datas, porque no Java eu usei o LocalDate e no banco o tipo é DATE. Resolvi convertendo com Date.valueOf na hora de salvar e com toLocalDate na hora de ler."),

      heading("5. Conclusão", HeadingLevel.HEADING_1),
      p("No final consegui fazer tudo que o trabalho pedia: cadastro e busca de usuários e livros, empréstimos com devolução e renovação, login e o relatório por período. Aprendi bastante, principalmente sobre como separar o código no MVC e sobre a importância de tratar os erros e a segurança. O problema do Tomcat foi o que mais me ensinou, porque tive que ir testando até achar que a causa era uma coisa que eu nunca imaginaria (o acento no nome da pasta)."),
    ],
  }],
});

Packer.toBuffer(doc).then((buffer) => {
  fs.writeFileSync(path.join(DOCS, "BiblioTech-Documento-Explicativo.docx"), buffer);
  console.log("DOCX gerado com sucesso.");
});
